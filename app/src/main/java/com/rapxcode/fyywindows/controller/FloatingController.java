package com.rapxcode.fyywindows.controller;

import android.content.Context;
import android.content.Intent;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.Constants;
import com.rapxcode.fyywindows.engine.FloatingEngine;
import com.rapxcode.fyywindows.service.FloatingService;
import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.PermissionManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * Controller orchestrating floating window lifecycle and operations.
 * Manages start/stop and parameter updates for floating window.
 */
public class FloatingController {
    
    private static final String TAG = "FloatingController";
    private static FloatingController instance;
    
    private FloatingController() {
        // Prevent instantiation - use getInstance
    }
    
    /**
     * Get singleton instance.
     */
    public static synchronized FloatingController getInstance() {
        if (instance == null) {
            instance = new FloatingController();
        }
        return instance;
    }
    
    /**
     * Start the floating window service.
     */
    public boolean startFloating() {
        return startFloating(null, null);
    }

    public boolean startFloating(String vaultHtml) {
        return startFloating(vaultHtml, null);
    }

    public boolean startFloating(String vaultHtml, String url) {
        try {
            // Check overlay permission
            if (!PermissionManager.isOverlayPermissionGranted()) {
                LogManager.e(TAG, "Overlay permission not granted");
                return false;
            }
            
            LogManager.d(TAG, "Starting/Updating floating window");
            
            Context context = AppCore.getApplication();
            Intent intent = new Intent(context, FloatingService.class);
            
            boolean isActive = FloatingEngine.getInstance().isActive();
            if (isActive && url != null) {
                // If already active and only URL changed, use UPDATE action to avoid full restart
                intent.setAction(Constants.ACTION_UPDATE_URL);
                intent.putExtra(Constants.EXTRA_URL, url);
            } else {
                intent.setAction(Constants.ACTION_START_FLOATING);
                if (vaultHtml != null) {
                    intent.putExtra(Constants.EXTRA_VAULT_HTML, vaultHtml);
                }
            }
            
            context.startForegroundService(intent);
            PrefsManager.getInstance().setFloatingEnabled(true);
            
            return true;
            
        } catch (Exception e) {
            LogManager.e(TAG, "Error starting floating service", e);
            return false;
        }
    }
    
    /**
     * Stop the floating window service.
     */
    public boolean stopFloating() {
        try {
            LogManager.d(TAG, "Stopping floating window");
            
            Context context = AppCore.getApplication();
            Intent intent = new Intent(context, FloatingService.class);
            intent.setAction(Constants.ACTION_STOP_FLOATING);
            context.startService(intent);
            
            PrefsManager.getInstance().setFloatingEnabled(false);
            LogManager.i(TAG, "Floating window stop request sent");
            return true;
            
        } catch (Exception e) {
            LogManager.e(TAG, "Error stopping floating window", e);
            return false;
        }
    }
    
    /**
     * Update floating window size.
     */
    public boolean updateSize(int width, int height) {
        try {
            FloatingEngine engine = FloatingEngine.getInstance();
            if (engine.isActive()) {
                engine.updateSize(width, height);
                LogManager.d(TAG, "Size updated: " + width + "x" + height);
                return true;
            }
        } catch (Exception e) {
            LogManager.e(TAG, "Error updating size", e);
        }
        return false;
    }
    
    /**
     * Update floating window opacity.
     */
    public boolean updateOpacity(int opacity) {
        try {
            FloatingEngine engine = FloatingEngine.getInstance();
            if (engine.isActive()) {
                engine.updateOpacity(opacity);
                LogManager.d(TAG, "Opacity updated: " + opacity);
                return true;
            }
        } catch (Exception e) {
            LogManager.e(TAG, "Error updating opacity", e);
        }
        return false;
    }
    
    /**
     * Update floating window URL.
     */
    public void updateURL(String url) {
        try {
            PrefsManager.getInstance().setDefaultURL(url);
            LogManager.d(TAG, "URL updated in Prefs: " + url);
            
            if (FloatingEngine.getInstance().isActive()) {
                LogManager.i(TAG, "Forwarding real-time URL update");
                startFloating(null, url);
            }
        } catch (Exception e) {
            LogManager.e(TAG, "Error updating URL", e);
        }
    }
    
    /**
     * Update active floating window with raw HTML content.
     */
    public void updateHtml(String html) {
        try {
            FloatingEngine.getInstance().updateHtml(html);
        } catch (Exception e) {
            LogManager.e(TAG, "Error updating HTML", e);
        }
    }
    
    /**
     * Check if floating is currently active.
     */
    public boolean isFloatingActive() {
        return FloatingEngine.getInstance().isActive();
    }
    
    /**
     * Clear WebView cache and history for privacy.
     */
    public void clearCache() {
        try {
            FloatingEngine engine = FloatingEngine.getInstance();
            if (engine.isActive() && engine.getWebView() != null) {
                engine.getWebView().clearCache(true);
                engine.getWebView().clearHistory();
                engine.getWebView().clearFormData();
                LogManager.i(TAG, "WebView cache and history cleared");
            }
        } catch (Exception e) {
            LogManager.e(TAG, "Error clearing cache", e);
        }
    }
    /**
     * Set HUD (SIGHT) mode for the engine.
     */
     public void setHudMode(boolean active) {
         try {
             FloatingEngine.getInstance().setHudMode(active);
         } catch (Exception e) {
             LogManager.e(TAG, "Error toggling HUD mode", e);
         }
     }

     public void requestInputFocus() {
         try {
             FloatingEngine.getInstance().requestInputFocus();
         } catch (Exception e) {}
     }

     public void clearInputFocus() {
         try {
             FloatingEngine.getInstance().clearInputFocus();
         } catch (Exception e) {}
     }
}
