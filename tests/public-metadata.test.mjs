import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {test} from 'node:test';
import {regionGeometry,regionScale} from '../web/pdf-geometry.mjs';

const root = path.dirname(path.dirname(fileURLToPath(import.meta.url)));
const web = path.join(root,'web');
const data = JSON.parse(fs.readFileSync(path.join(web,'data/questions.json'),'utf8'));
const manifest = JSON.parse(fs.readFileSync(path.join(web,'data/sources.json'),'utf8'));
const pdfUrl = (item) => 'https://papers.tmua.local/'+path.posix.basename(item.path);

test('all question and solution canvases fit the mobile rendering budget without changing their crops',() => {
  const regions = data.questions.flatMap(q => [...q.images,...q.solutionImages]);
  for (const region of regions) {
    const scale = regionScale(region), geometry = regionGeometry(region,scale);
    assert.ok(scale > 0 && scale <= 2.3);
    assert.ok(geometry.width <= 4001 && geometry.height <= 4001);
    assert.ok(geometry.width*geometry.height < 3_510_000);
    assert.equal(geometry.transform[4],-region.rect[0]*scale);
    assert.equal(geometry.transform[5],-region.rect[1]*scale);
  }
  const oversized = {page:1,pageWidth:4000,pageHeight:6000,rect:[0,0,4000,6000]};
  assert.ok(regionScale(oversized) < 1);
  assert.throws(() => regionScale({...oversized,rect:[0,0,-1,2]}));
});

test('metadata has all 360 question slots and references only hashed original official PDFs',() => {
  assert.equal(data.questions.length,360); assert.equal(data.papers.length,18); assert.equal(manifest.sources.length,45);
  const sources = new Map(manifest.sources.map((item) => [pdfUrl(item),item]));
  assert.equal(sources.size,45);
  for (const item of manifest.sources) {
    assert.match(item.url,/^https:\/\/uat-wp\.s3\.eu-west-2\.amazonaws\.com\//);
    assert.match(item.path,/^papers\/[A-Za-z0-9._-]+\.pdf$/); assert.match(item.sha256,/^[0-9a-f]{64}$/);
    assert.ok(Number.isSafeInteger(item.bytes) && item.bytes > 1000);
  }
  const ids = new Set();
  for (const paper of data.papers) {
    const questions = data.questions.filter((question) => question.paperId === paper.id).sort((a,b) => a.number-b.number);
    assert.deepEqual(questions.map((question) => question.number),Array.from({length:20},(_,i) => i+1));
    for (const key of ['questionPdf','solutionPdf','answerKeyPdf']) assert.ok(sources.has(paper[key]),`${paper.id} ${key}`);
    for (const question of questions) {
      assert.ok(!ids.has(question.id)); ids.add(question.id);
      assert.ok(question.options.includes(question.answer));
      assert.equal('text' in question,false); assert.equal('searchText' in question,false);
      for (const [key,pages,pdf] of [['images','sourcePages','questionPdf'],['solutionImages','solutionPages','solutionPdf']]) {
        assert.deepEqual(question[key].map((region) => region.page),question[pages]);
        for (const region of question[key]) assert.equal(region.pdf,paper[pdf]);
      }
    }
  }
  const script = fs.readFileSync(path.join(web,'data/questions.js'),'utf8');
  assert.deepEqual(JSON.parse(script.trim().replace(/^window\.TMUA_DATA=/,'').replace(/;$/,'')),data);
});

test('all 749 source regions fit unchanged PDF page bounds and convert to clipped canvas geometry',() => {
  let count = 0;
  for (const question of data.questions) for (const region of [...question.images,...question.solutionImages]) {
    const geometry = regionGeometry(region);
    assert.ok(geometry.width > 0 && geometry.width < 2000); assert.ok(geometry.height > 0 && geometry.height < 2100);
    assert.equal(geometry.transform[4],-region.rect[0]*2.3); assert.equal(geometry.transform[5],-region.rect[1]*2.3);
    assert.ok(geometry.width/2.3 >= region.rect[2]-region.rect[0]); assert.ok(geometry.height/2.3 >= region.rect[3]-region.rect[1]);
    count++;
  }
  assert.equal(count,749);
  const fixed = data.questions.find((question) => question.id === '2021-p1-q17').images[0];
  assert.equal(fixed.page,19); assert.equal(fixed.rect[3],795);
  assert.throws(() => regionGeometry({...fixed,rect:[38,20,900,795]}),/outside/);
  assert.throws(() => regionGeometry({...fixed,rect:[38,20,50,NaN]}),/Invalid/);
  assert.throws(() => regionGeometry({...fixed,pageWidth:NaN}),/dimensions/);
  assert.throws(() => regionGeometry({...fixed,pageHeight:undefined}),/dimensions/);
  assert.throws(() => regionGeometry(fixed,-1),/scale/);
});

test('distributed web tree contains no official PDF files or pre-rendered question/solution images',() => {
  const paths = fs.readdirSync(web,{recursive:true,withFileTypes:true}).filter((item) => item.isFile()).map((item) => path.join(item.parentPath || item.path,item.name));
  const appIcons = new Set([180,192,512].map((size) => path.join(web,'assets','icons',`tmua-${size}.png`)));
  assert.equal(paths.some((file) => /\.pdf$/i.test(file)),false);
  assert.equal(paths.some((file) => /assets[\\/](questions|solutions)[\\/]/i.test(file)),false);
  assert.equal(paths.some((file) => /\.(webp|png|jpe?g)$/i.test(file) && !appIcons.has(file)),false);
});

test('the phone app launches within project Pages and declares valid installation icons',() => {
  const projectUrl = new URL('https://zaidansr.github.io/tmua-study-tool/');
  const manifestUrl = new URL('app.webmanifest',projectUrl);
  const manifest = JSON.parse(fs.readFileSync(path.join(web,'app.webmanifest'),'utf8'));
  assert.equal(manifest.display,'standalone');
  for (const target of [manifest.id,manifest.scope,manifest.start_url]) {
    assert.equal(new URL(target,manifestUrl).href,projectUrl.href);
  }
  assert.deepEqual(manifest.icons.map((icon) => icon.sizes),['192x192','512x512']);
  for (const {src,sizes} of [...manifest.icons,{src:'assets/icons/tmua-180.png',sizes:'180x180'}]) {
    assert.ok(new URL(src,manifestUrl).href.startsWith(projectUrl.href));
    const png = fs.readFileSync(path.join(web,src));
    assert.equal(png.toString('hex',0,8),'89504e470d0a1a0a');
    assert.equal(`${png.readUInt32BE(16)}x${png.readUInt32BE(20)}`,sizes);
  }
});
