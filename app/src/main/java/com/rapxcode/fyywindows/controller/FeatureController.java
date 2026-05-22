package com.rapxcode.fyywindows.controller;

import com.rapxcode.fyywindows.core.Constants;
import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.PermissionManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * Controller for feature availability and license gating.
 * Checks permissions and license levels for features.
 */
public class FeatureController {
    
    private static final String TAG = "FeatureController";
    private static FeatureController instance;
    
    /**
     * Feature names.
     */
    public static final String FEATURE_OVERLAY = "overlay";
    public static final String FEATURE_RESIZE = "resize";
    public static final String FEATURE_OPACITY_CONTROL = "opacity_control";
    public static final String FEATURE_APP_LAUNCHER = "app_launcher";
    public static final String FEATURE_GESTURE_CONTROL = "gesture_control";
    public static final String FEATURE_ANTI_DETECTION = "anti_detection";
    public static final String FEATURE_ADMIN_CONTROLS = "admin_controls";
    
    private FeatureController() {
        // Prevent instantiation - use getInstance
    }
    
    /**
     * Get singleton instance.
     */
    public static synchronized FeatureController getInstance() {
        if (instance == null) {
            instance = new FeatureController();
        }
        return instance;
    }
    
    /**
     * Check if feature is available (permission and license check).
     */
    public boolean isFeatureAvailable(String feature) {
        // Check overlayin permission-gated features
        if (FEATURE_OVERLAY.equals(feature)) {
            boolean available = PermissionManager.isOverlayPermissionGranted();
            LogManager.d(TAG, "Feature '" + feature + "' available: " + available);
            return available;
        }
        
        // Check license-gated features
        String licenseLevel = PrefsManager.getInstance().getLicenseLevel();
        
        // Free tier - basic features only
        if (Constants.LICENSE_FREE.equals(licenseLevel)) {
            boolean available = FEATURE_OVERLAY.equals(feature);
            LogManager.d(TAG, "Feature '" + feature + "' available for FREE: " + available);
            return available;
        }
        
        // Premium tier - upgrade features
        if (Constants.LICENSE_PREMIUM.equals(licenseLevel)) {
            boolean available = !FEATURE_ADMIN_CONTROLS.equals(feature);
            LogManager.d(TAG, "Feature '" + feature + "' available for PREMIUM: " + available);
            return available;
        }
        
        // Admin tier - all features
        if (Constants.LICENSE_ADMIN.equals(licenseLevel)) {
            LogManager.d(TAG, "Feature '" + feature + "' available for ADMIN: true");
            return true;
        }
        
        return false;
    }
    
    /**
     * Check if overlay permission is granted.
     */
    public boolean canActivateOverlay() {
        return PermissionManager.isOverlayPermissionGranted();
    }
    
    /**
     * Check if premium features are available.
     */
    public boolean isPremiumAvailable() {
        String level = PrefsManager.getInstance().getLicenseLevel();
        return Constants.LICENSE_PREMIUM.equals(level) || Constants.LICENSE_ADMIN.equals(level);
    }
    
    /**
     * Check if admin features are available.
     */
    public boolean isAdminAvailable() {
        String level = PrefsManager.getInstance().getLicenseLevel();
        return Constants.LICENSE_ADMIN.equals(level);
    }
    
    /**
     * Log feature access attempt.
     */
    public void logFeatureAccess(String feature) {
        LogManager.d(TAG, "Feature accessed: " + feature);
    }
}
