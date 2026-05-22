package com.rapxcode.fyywindows.engine;

import android.content.ComponentName;
import android.content.pm.PackageManager;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.ui.LoginActivity;
import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * Visibility engine for managing app icon visibility.
 * Can hide/restore app launcher icon while keeping app functional.
 */
public class VisibilityEngine {
    
    private static final String TAG = "VisibilityEngine";
    private static VisibilityEngine instance;
    
    private VisibilityEngine() {
        // Prevent instantiation - use getInstance
    }
    
    /**
     * Get singleton instance.
     */
    public static synchronized VisibilityEngine getInstance() {
        if (instance == null) {
            instance = new VisibilityEngine();
        }
        return instance;
    }
    
    /**
     * Hide app launcher icon.
     */
    public void hideIcon() {
        try {
            PackageManager pm = AppCore.getApplication().getPackageManager();
            ComponentName componentName = new ComponentName(
                    AppCore.getApplication(),
                    LoginActivity.class
            );
            
            pm.setComponentEnabledSetting(
                    componentName,
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
            );
            
            PrefsManager.getInstance().setIconHidden(true);
            LogManager.i(TAG, "App icon hidden");
            
        } catch (Exception e) {
            LogManager.e(TAG, "Failed to hide icon", e);
        }
    }
    
    /**
     * Restore app launcher icon.
     */
    public void restoreIcon() {
        try {
            PackageManager pm = AppCore.getApplication().getPackageManager();
            ComponentName componentName = new ComponentName(
                    AppCore.getApplication(),
                    LoginActivity.class
            );
            
            pm.setComponentEnabledSetting(
                    componentName,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
            );
            
            PrefsManager.getInstance().setIconHidden(false);
            LogManager.i(TAG, "App icon restored");
            
        } catch (Exception e) {
            LogManager.e(TAG, "Failed to restore icon", e);
        }
    }
    
    /**
     * Check if icon is currently hidden.
     */
    public boolean isIconHidden() {
        return PrefsManager.getInstance().isIconHidden();
    }
    
    /**
     * Toggle icon visibility.
     */
    public void toggleIcon() {
        if (isIconHidden()) {
            restoreIcon();
        } else {
            hideIcon();
        }
    }
}
