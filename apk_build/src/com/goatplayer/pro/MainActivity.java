package com.goatplayer.pro;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private WebView mWebView;
    private FrameLayout mCustomViewContainer;
    private View mCustomView;
    private WebChromeClient.CustomViewCallback mCustomViewCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // Allow package installer URI sharing across Android 7 to 14+
        try {
            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            StrictMode.setVmPolicy(builder.build());
        } catch (Exception ignored) {}

        // Override display density so WebView reports true screen pixel dimensions
        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(metrics);
        Configuration config = getResources().getConfiguration();
        config.densityDpi = DisplayMetrics.DENSITY_MEDIUM; // 160dpi baseline
        getResources().updateConfiguration(config, metrics);

        setContentView(R.layout.activity_main);

        mWebView = findViewById(R.id.webview);
        mCustomViewContainer = findViewById(R.id.custom_view_container);

        setupImmersiveMode();
        setupWebView();

        mWebView.loadUrl("file:///android_asset/index.html");
    }

    private void setupImmersiveMode() {
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        decorView.setSystemUiVisibility(uiOptions);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) setupImmersiveMode();
    }

    private void setupWebView() {
        WebSettings settings = mWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        settings.setTextZoom(100);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        mWebView.setInitialScale(0);

        settings.setUserAgentString(settings.getUserAgentString() + " GoatPlayerPRO/2.5 (Android TV; Firestick)");

        mWebView.setFocusable(true);
        mWebView.setFocusableInTouchMode(true);
        mWebView.requestFocus();

        NativePlayerBridge bridge = new NativePlayerBridge();
        mWebView.addJavascriptInterface(bridge, "GoatPlayerPROBridge");
        mWebView.addJavascriptInterface(bridge, "LeePrimeBridge");

        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("file:///android_asset/") || url.startsWith("http://") || url.startsWith("https://")) {
                    return false;
                }
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
        });

        mWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (mCustomView != null) { callback.onCustomViewHidden(); return; }
                mCustomView = view;
                mCustomViewCallback = callback;
                mWebView.setVisibility(View.GONE);
                mCustomViewContainer.setVisibility(View.VISIBLE);
                mCustomViewContainer.addView(view, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }

            @Override
            public void onHideCustomView() {
                if (mCustomView == null) return;
                mWebView.setVisibility(View.VISIBLE);
                mCustomViewContainer.setVisibility(View.GONE);
                mCustomViewContainer.removeView(mCustomView);
                if (mCustomViewCallback != null) mCustomViewCallback.onCustomViewHidden();
                mCustomView = null;
                mCustomViewCallback = null;
            }

            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                return super.onConsoleMessage(consoleMessage);
            }
        });
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                mWebView.loadUrl("javascript:handleBackAction();");
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    public void notifyJs(final String js) {
        mWebView.post(new Runnable() {
            @Override
            public void run() {
                mWebView.evaluateJavascript(js, null);
            }
        });
    }

    // ─── Native Bridge ────────────────────────────────────────────────────────
    public class NativePlayerBridge {

        @JavascriptInterface
        public boolean isNativeWrapper() { return true; }

        @JavascriptInterface
        public boolean isTV() { return true; }

        @JavascriptInterface
        public String getPlatformName() { return "FireTV / Android TV"; }

        @JavascriptInterface
        public void showToast(final String msg) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void exitApp() {
            runOnUiThread(new Runnable() {
                @Override public void run() { finish(); }
            });
        }

        // ── Direct Java Background Downloader (Handles Dropbox Redirects, Zero Permission Issues) ──
        @JavascriptInterface
        public void downloadAndInstallUpdate(final String updateUrl) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    notifyJs("if(typeof onUpdateDownloadStarted==='function') onUpdateDownloadStarted();");
                    HttpURLConnection conn = null;
                    InputStream in = null;
                    FileOutputStream out = null;
                    try {
                        String currentUrl = updateUrl;
                        boolean redirect = true;
                        int redirectCount = 0;

                        // Follow HTTP 301/302/303/307 redirects (Dropbox direct link dl=1)
                        while (redirect && redirectCount < 8) {
                            URL url = new URL(currentUrl);
                            conn = (HttpURLConnection) url.openConnection();
                            conn.setConnectTimeout(15000);
                            conn.setReadTimeout(30000);
                            conn.setInstanceFollowRedirects(true);
                            conn.setRequestProperty("User-Agent", "GoatPlayerPRO/2.5");
                            conn.connect();

                            int status = conn.getResponseCode();
                            if (status == HttpURLConnection.HTTP_MOVED_TEMP
                                    || status == HttpURLConnection.HTTP_MOVED_PERM
                                    || status == HttpURLConnection.HTTP_SEE_OTHER
                                    || status == 307 || status == 308) {
                                String newUrl = conn.getHeaderField("Location");
                                conn.disconnect();
                                currentUrl = newUrl;
                                redirectCount++;
                            } else {
                                redirect = false;
                            }
                        }

                        int contentLength = conn.getContentLength();
                        in = conn.getInputStream();

                        // App private sandbox folder — NEVER requires WRITE_EXTERNAL_STORAGE permission
                        File updateDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                        if (updateDir == null) updateDir = getCacheDir();
                        if (!updateDir.exists()) updateDir.mkdirs();

                        final File apkFile = new File(updateDir, "GoatPlayerPRO_update.apk");
                        if (apkFile.exists()) apkFile.delete();

                        out = new FileOutputStream(apkFile);
                        byte[] buffer = new byte[16384];
                        long total = 0;
                        int count;
                        long lastProgressTime = 0;

                        while ((count = in.read(buffer)) != -1) {
                            out.write(buffer, 0, count);
                            total += count;
                            long now = System.currentTimeMillis();
                            if (contentLength > 0 && (now - lastProgressTime > 200)) {
                                lastProgressTime = now;
                                final int percent = (int) ((total * 100) / contentLength);
                                notifyJs("if(typeof onUpdateProgress==='function') onUpdateProgress(" + percent + ");");
                            }
                        }

                        out.flush();
                        out.close();
                        out = null;
                        in.close();
                        in = null;
                        conn.disconnect();
                        conn = null;

                        apkFile.setReadable(true, false);

                        notifyJs("if(typeof onUpdateDownloaded==='function') onUpdateDownloaded();");

                        // Launch package installer
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Intent install = new Intent(Intent.ACTION_VIEW);
                                    install.setDataAndType(Uri.fromFile(apkFile), "application/vnd.android.package-archive");
                                    install.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    startActivity(install);
                                } catch (Exception err) {
                                    notifyJs("if(typeof onUpdateFailed==='function') onUpdateFailed('Installer error: " + err.getMessage().replace("'", "\\'") + "');");
                                }
                            }
                        });

                    } catch (final Exception e) {
                        final String err = e.getMessage() != null ? e.getMessage().replace("'", "\\'") : "Download error";
                        notifyJs("if(typeof onUpdateFailed==='function') onUpdateFailed('" + err + "');");
                    } finally {
                        try { if (out != null) out.close(); } catch (Exception ignored) {}
                        try { if (in != null) in.close(); } catch (Exception ignored) {}
                        try { if (conn != null) conn.disconnect(); } catch (Exception ignored) {}
                    }
                }
            }).start();
        }

        @JavascriptInterface
        public void launchVLC(String streamUrl, String title) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setPackage("org.videolan.vlc");
                intent.setDataAndType(Uri.parse(streamUrl), "video/*");
                intent.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                startActivity(intent);
            } catch (Exception e) { launchGeneric(streamUrl, title); }
        }

        @JavascriptInterface
        public void launchMXPlayer(String streamUrl, String title) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setPackage("com.mxtech.videoplayer.ad");
                intent.setDataAndType(Uri.parse(streamUrl), "video/*");
                intent.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                startActivity(intent);
            } catch (Exception e) {
                try {
                    Intent p = new Intent(Intent.ACTION_VIEW);
                    p.setPackage("com.mxtech.videoplayer.pro");
                    p.setDataAndType(Uri.parse(streamUrl), "video/*");
                    p.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                    startActivity(p);
                } catch (Exception e2) { launchGeneric(streamUrl, title); }
            }
        }

        @JavascriptInterface
        public void launchJustPlayer(String streamUrl, String title) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setPackage("com.brouken.player");
                intent.setDataAndType(Uri.parse(streamUrl), "video/*");
                intent.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                startActivity(intent);
            } catch (Exception e) { launchGeneric(streamUrl, title); }
        }

        @JavascriptInterface
        public void launchExternalPlayer(String streamUrl, String title) { launchGeneric(streamUrl, title); }

        private void launchGeneric(String streamUrl, String title) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(streamUrl), "video/*");
                intent.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                startActivity(Intent.createChooser(intent, "Play Stream With:"));
            } catch (Exception err) {
                showToast("No external video player installed. Using built-in player.");
            }
        }
    }
}
