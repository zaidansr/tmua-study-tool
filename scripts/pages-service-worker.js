// The Pages build supplies APP_VERSION and APP_FILES before this script.
const scope = new URL(self.registration.scope);
const index = new URL('index.html', scope).href;
const cachePrefix = `tmua-study-tool:${scope.pathname}:`;
const cacheName = cachePrefix + APP_VERSION;
const assets = new Set(APP_FILES.map((path) => new URL(path, scope).href));

self.addEventListener('install', (event) => {
  event.waitUntil((async () => {
    const cache = await caches.open(cacheName);
    await cache.addAll([...assets].map((url) => new Request(url, { cache: 'reload' })));
  })());
});

self.addEventListener('activate', (event) => {
  event.waitUntil((async () => {
    const names = await caches.keys();
    await Promise.all(names.filter((name) => name.startsWith(cachePrefix) && name !== cacheName)
      .map((name) => caches.delete(name)));
    await self.clients.claim();
  })());
});

self.addEventListener('fetch', (event) => {
  const request = event.request;
  const url = new URL(request.url);
  if (request.method !== 'GET' || url.origin !== scope.origin) return;

  const isAppNavigation = request.mode === 'navigate'
    && (url.pathname === scope.pathname || url.pathname === new URL(index).pathname);
  const key = isAppNavigation ? index : request.url;
  if (!assets.has(key) || request.headers.has('Range')) return;

  event.respondWith((async () => {
    const cache = await caches.open(cacheName);
    return (await cache.match(key)) || fetch(request);
  })());
});
