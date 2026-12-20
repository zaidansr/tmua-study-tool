package io.github.zaidansr.tmua;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.webkit.WebViewAssetLoader;

public final class MainActivity extends Activity {
    private static final String HOST = WebViewAssetLoader.DEFAULT_DOMAIN;
    private static final String ASSET_PATH = "/study/";
    private static final int CHOOSE_PDFS = 1;

    private WebView webView;
    private ValueCallback<Uri[]> fileSelection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        OfficialPaperDownloads downloads = new OfficialPaperDownloads(getAssets());
        WebViewAssetLoader.AssetsPathHandler files = new WebViewAssetLoader.AssetsPathHandler(this);
        WebViewAssetLoader assets = new WebViewAssetLoader.Builder()
            .addPathHandler(ASSET_PATH, path -> {
                WebResourceResponse response = files.handle(path);
                if (path.endsWith(".mjs")) response.setMimeType("text/javascript");
                if (path.endsWith(".wasm")) response.setMimeType("application/wasm");
                return response;
            })
            .build();

        webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(false);
        webView.getSettings().setBlockNetworkLoads(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                String path = url.getPath();
                if ("GET".equals(request.getMethod()) && !request.isForMainFrame()
                        && "https".equals(url.getScheme()) && HOST.equals(url.getHost())
                        && url.getPort() == -1 && path != null && path.startsWith(OfficialPaperDownloads.PATH)) {
                    return downloads.download(path.substring(OfficialPaperDownloads.PATH.length()));
                }
                return assets.shouldInterceptRequest(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                if ("https".equals(url.getScheme()) && HOST.equals(url.getHost())
                        && url.getPath() != null && url.getPath().startsWith(ASSET_PATH)) {
                    return false;
                }
                if (request.isForMainFrame() && request.hasGesture() && "https".equals(url.getScheme())) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, url));
                    } catch (ActivityNotFoundException error) {
                        Toast.makeText(MainActivity.this, "Install a browser to open this link.", Toast.LENGTH_SHORT).show();
                    }
                }
                return true;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileSelection != null) fileSelection.onReceiveValue(null);
                fileSelection = callback;
                Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/pdf")
                    .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                try {
                    startActivityForResult(picker, CHOOSE_PDFS);
                } catch (ActivityNotFoundException error) {
                    fileSelection = null;
                    callback.onReceiveValue(null);
                    Toast.makeText(MainActivity.this, "No file picker is available.", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });

        FrameLayout content = new FrameLayout(this);
        content.addView(webView);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            content.setBackgroundColor(0xffffffff);
            content.setOnApplyWindowInsetsListener((View view, WindowInsets insets) -> {
                WindowInsetsController controller = view.getWindowInsetsController();
                if (controller != null) {
                    int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(lightBars, lightBars);
                }
                Insets padding = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(padding.left, padding.top, padding.right, padding.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        setContentView(content);
        if (savedInstanceState == null || webView.restoreState(savedInstanceState) == null) {
            webView.loadUrl("https://" + HOST + ASSET_PATH + "index.html");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        webView.saveState(state);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CHOOSE_PDFS || fileSelection == null) return;
        ValueCallback<Uri[]> callback = fileSelection;
        fileSelection = null;
        if (resultCode != RESULT_OK || data == null) {
            callback.onReceiveValue(null);
            return;
        }
        ClipData selected = data.getClipData();
        if (selected == null) {
            Uri uri = data.getData();
            callback.onReceiveValue(uri == null ? null : new Uri[] { uri });
            return;
        }
        Uri[] uris = new Uri[selected.getItemCount()];
        for (int index = 0; index < uris.length; index++) {
            uris[index] = selected.getItemAt(index).getUri();
        }
        callback.onReceiveValue(uris);
    }

    @Override
    protected void onDestroy() {
        if (fileSelection != null) fileSelection.onReceiveValue(null);
        if (webView.getParent() instanceof FrameLayout) {
            ((FrameLayout) webView.getParent()).removeView(webView);
        }
        webView.destroy();
        super.onDestroy();
    }
}
