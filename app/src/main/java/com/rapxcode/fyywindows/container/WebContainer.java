package com.rapxcode.fyywindows.container;

import android.content.Context;
import android.webkit.WebViewClient;
import android.webkit.WebView;

import com.rapxcode.fyywindows.core.AppCore;

/**
 * WebView container for loading and displaying web content in floating window.
 * Manages WebView lifecycle and network operations.
 */
public class WebContainer {
    
    private static final String TAG = "WebContainer";
    private WebView webView;
    private static final String DESKTOP_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36";
    private String mobileUserAgent;
    private boolean isDesktopMode = false;
    private boolean isSilentMode = false;
    private int savedVolume = -1;
    
    /**
     * Create WebView container.
     */
    public WebContainer(Context context) {
        webView = new WebView(context);
        mobileUserAgent = webView.getSettings().getUserAgentString();
        setupWebView();
    }
    
    /**
     * Setup WebView configuration.
     */
    private void setupWebView() {
        // Enable JavaScript
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowContentAccess(true);
        
        // Improve layout for mobile
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        
        // Ensure focus and input capability for Floating Window
        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);
        webView.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                if (!v.hasFocus()) {
                    v.requestFocus();
                    com.rapxcode.fyywindows.controller.FloatingController.getInstance().requestInputFocus();
                }
            }
            return false;
        });
        
        // Set custom WebView client
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
            }
            
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
            }
            
            @Override
            public void onReceivedError(WebView view, android.webkit.WebResourceRequest request, android.webkit.WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    com.rapxcode.fyywindows.utils.LogManager.w(TAG, "WebView error: " + error.getDescription());
                } else {
                    com.rapxcode.fyywindows.utils.LogManager.w(TAG, "WebView error: Error Code " + error.getErrorCode());
                }
            }
        });
    }
    
    /**
     * Toggle between Desktop and Mobile mode.
     */
    public void toggleDesktopMode() {
        isDesktopMode = !isDesktopMode;
        if (isDesktopMode) {
            webView.getSettings().setUserAgentString(DESKTOP_USER_AGENT);
            webView.getSettings().setUseWideViewPort(true);
        } else {
            webView.getSettings().setUserAgentString(mobileUserAgent);
            webView.getSettings().setUseWideViewPort(false);
        }
        webView.reload();
    }
    
    public boolean isDesktopMode() {
        return isDesktopMode;
    }

    /**
     * Toggle Silent Mode (Mute system music stream).
     */
    public void toggleSilentMode() {
        isSilentMode = !isSilentMode;
        android.media.AudioManager am = (android.media.AudioManager) webView.getContext().getSystemService(Context.AUDIO_SERVICE);
        if (am != null) {
            if (isSilentMode) {
                savedVolume = am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC);
                am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, 0, 0);
            } else if (savedVolume != -1) {
                am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, savedVolume, 0);
            }
        }
    }
    
    public boolean isSilentMode() {
        return isSilentMode;
    }

    /**
     * Navigate to default URL.
     */
    public void goHome() {
        String url = com.rapxcode.fyywindows.utils.PrefsManager.getInstance().getDefaultURL();
        loadUrl(url);
    }
    
    public void loadUrl(String url) {
        if (url != null && !url.isEmpty()) {
            if (!url.startsWith("http") && !url.startsWith("data:")) {
                url = "https://" + url;
            }
            webView.loadUrl(url);
        }
    }

    /**
     * Load raw HTML content into WebView.
     */
    public void loadHtml(String html) {
        if (webView != null && html != null) {
            webView.loadDataWithBaseURL("https://fyy-vault.internal", html, "text/html", "UTF-8", null);
        }
    }
    
    /**
     * Reload current page.
     */
    public void reload() {
        webView.reload();
    }
    
    /**
     * Get WebView instance.
     */
    public WebView getWebView() {
        return webView;
    }
    
    /**
     * Destroy WebView and cleanup resources.
     */
    public void destroy() {
        // Ensure unmuted if we were in silent mode
        if (isSilentMode) {
            toggleSilentMode();
        }
        
        if (webView != null) {
            webView.stopLoading();
            webView.clearHistory();
            webView.destroyDrawingCache();
            webView.destroy();
            webView = null;
        }
    }
}
