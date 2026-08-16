package com.goatplayer.pro;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.util.DisplayMetrics;
import android.util.Log;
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
    private static final int REQUEST_EXTERNAL_PLAYER = 1001;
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
        mWebView.addJavascriptInterface(bridge, "bridge");

        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("file:///android_asset/") || url.startsWith("http://") || url.startsWith("https://")) {
                    return false;
                }
                try {
                    Intent intent;
                    if (url.startsWith("intent:")) {
                        intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                    } else {
                        intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    }
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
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
                Log.d("GoatPlayerPRO_JS", "[" + consoleMessage.messageLevel() + "] " + consoleMessage.message() + " (" + consoleMessage.sourceId() + ":" + consoleMessage.lineNumber() + ")");
                return true;
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EXTERNAL_PLAYER && data != null) {
            int position = data.getIntExtra("position", -1);
            int duration = data.getIntExtra("duration", -1);
            if (position > 0 && duration > 0) {
                final int posSec = position / 1000;
                final int durSec = duration / 1000;
                notifyJs("if(typeof onExternalPlayerResult==='function') onExternalPlayerResult(" + posSec + ", " + durSec + ");");
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.hasExtra("eval_js")) {
            final String js = intent.getStringExtra("eval_js");
            if (js != null) {
                mWebView.post(new Runnable() {
                    @Override
                    public void run() {
                        mWebView.evaluateJavascript(js, null);
                    }
                });
            }
        }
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
        public boolean isAvailable() { return true; }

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

        // ─── External Video Players (VLC, MX Player, Just Player, Generic) ───

        @JavascriptInterface
        public void playInVLC(final String streamUrl, final String title, final long positionMs) {
            launchVLCInternal(streamUrl, title, positionMs);
        }

        @JavascriptInterface
        public void playInVLC(final String streamUrl, final String title) {
            launchVLCInternal(streamUrl, title, 0);
        }

        @JavascriptInterface
        public void launchVLC(final String streamUrl, final String title) {
            launchVLCInternal(streamUrl, title, 0);
        }

        private void launchVLCInternal(final String streamUrl, final String title, final long positionMs) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Log.d("GoatPlayerPRO_Native", "Launching VLC with URL: " + streamUrl + ", title: " + title);
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        Uri videoUri = Uri.parse(streamUrl);
                        String mimeType = "video/*";
                        if (streamUrl != null && streamUrl.contains(".m3u8")) {
                            mimeType = "application/x-mpegURL";
                        } else if (streamUrl != null && streamUrl.contains(".mpd")) {
                            mimeType = "application/dash+xml";
                        }
                        intent.setDataAndType(videoUri, mimeType);
                        intent.setPackage("org.videolan.vlc");
                        intent.setComponent(new ComponentName("org.videolan.vlc", "org.videolan.vlc.gui.video.VideoPlayerActivity"));
                        intent.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                        intent.putExtra("from_start", positionMs <= 0);
                        if (positionMs > 0) {
                            intent.putExtra("position", (int) positionMs);
                            intent.putExtra("extra_position", positionMs);
                        }
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(intent);
                    } catch (Exception e) {
                        try {
                            // Fallback: Launch without explicit component
                            Intent intent2 = new Intent(Intent.ACTION_VIEW);
                            intent2.setDataAndType(Uri.parse(streamUrl), "video/*");
                            intent2.setPackage("org.videolan.vlc");
                            intent2.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                            intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            startActivity(intent2);
                        } catch (Exception ex) {
                            launchGeneric(streamUrl, title, positionMs);
                        }
                    }
                }
            });
        }

        @JavascriptInterface
        public void playInMXPlayer(final String streamUrl, final String title, final long positionMs) {
            launchMXInternal(streamUrl, title, positionMs);
        }

        @JavascriptInterface
        public void playInMXPlayer(final String streamUrl, final String title) {
            launchMXInternal(streamUrl, title, 0);
        }

        @JavascriptInterface
        public void launchMXPlayer(final String streamUrl, final String title) {
            launchMXInternal(streamUrl, title, 0);
        }

        private void launchMXInternal(final String streamUrl, final String title, final long positionMs) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    boolean launched = false;
                    String[] packages = {"com.mxtech.videoplayer.pro", "com.mxtech.videoplayer.ad"};
                    for (String pkg : packages) {
                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setPackage(pkg);
                            intent.setDataAndType(Uri.parse(streamUrl), "video/*");
                            intent.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                            intent.putExtra("return_result", true);
                            if (positionMs > 0) {
                                intent.putExtra("position", (int) positionMs);
                            }
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            startActivity(intent);
                            launched = true;
                            break;
                        } catch (Exception ignored) {}
                    }
                    if (!launched) {
                        launchGeneric(streamUrl, title, positionMs);
                    }
                }
            });
        }

        @JavascriptInterface
        public void playInJustPlayer(final String streamUrl, final String title, final long positionMs) {
            launchJustPlayerInternal(streamUrl, title, positionMs);
        }

        @JavascriptInterface
        public void playInJustPlayer(final String streamUrl, final String title) {
            launchJustPlayerInternal(streamUrl, title, 0);
        }

        @JavascriptInterface
        public void launchJustPlayer(final String streamUrl, final String title) {
            launchJustPlayerInternal(streamUrl, title, 0);
        }

        private void launchJustPlayerInternal(final String streamUrl, final String title, final long positionMs) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setPackage("com.brouken.player");
                        intent.setDataAndType(Uri.parse(streamUrl), "video/*");
                        intent.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                        if (positionMs > 0) {
                            intent.putExtra("position", (int) positionMs);
                        }
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(intent);
                    } catch (Exception e) {
                        launchGeneric(streamUrl, title, positionMs);
                    }
                }
            });
        }

        @JavascriptInterface
        public void playInDefaultPlayer(final String streamUrl, final String title, final long positionMs) {
            launchGeneric(streamUrl, title, positionMs);
        }

        @JavascriptInterface
        public void playInDefaultPlayer(final String streamUrl, final String title) {
            launchGeneric(streamUrl, title, 0);
        }

        @JavascriptInterface
        public void launchExternalPlayer(final String streamUrl, final String title) {
            launchGeneric(streamUrl, title, 0);
        }

        private void launchGeneric(final String streamUrl, final String title, final long positionMs) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.parse(streamUrl), "video/*");
                        intent.putExtra("title", title != null ? title : "GoatPlayer PRO Stream");
                        if (positionMs > 0) {
                            intent.putExtra("position", (int) positionMs);
                        }
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(Intent.createChooser(intent, "Play Stream With:"));
                    } catch (Exception err) {
                        Toast.makeText(MainActivity.this, "No external video player installed.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        @JavascriptInterface
        public void openExternalUrl(final String url) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Could not open URL", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        @JavascriptInterface
        public void openYoutubeTrailer(final String videoId) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Intent appIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + videoId));
                        appIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(appIntent);
                    } catch (Exception ex) {
                        try {
                            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=" + videoId));
                            webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(webIntent);
                        } catch (Exception ignored) {}
                    }
                }
            });
        }

        // ── Direct Java Background Downloader (Handles Dropbox Redirects, Zero Permission Issues) ──
        @JavascriptInterface
        public void downloadAndInstallUpdate(final String updateUrl) {
            downloadAndInstallAPK(updateUrl);
        }

        @JavascriptInterface
        public void downloadAndInstallAPK(final String updateUrl) {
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
    }
}
