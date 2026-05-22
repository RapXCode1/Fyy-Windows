package com.rapxcode.fyywindows.utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.content.ContextCompat;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.Exceptions;

/**
 * Manager for checking and requesting runtime permissions.
 */
public final class PermissionManager {
    
    private PermissionManager() {
        throw new AssertionError("Cannot instantiate PermissionManager");
    }
    
    /**
     * Check if specific permission is granted.
     */
    public static boolean isPermissionGranted(String permission) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true; // All permissions granted on API 22 and below
        }
        
        Context context = AppCore.getApplication();
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
    }
    
    /**
     * Check if overlay (SYSTEM_ALERT_WINDOW) permission is granted.
     */
    public static boolean isOverlayPermissionGranted() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }
        
        Context context = AppCore.getApplication();
        return android.provider.Settings.canDrawOverlays(context);
    }
    
    /**
     * Check if foreground service permission is granted.
     */
    public static boolean isForegroundServicePermissionGranted() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return true; // Not required before Android 12
        }
        
        return isPermissionGranted("android.permission.FOREGROUND_SERVICE");
    }
    
    /**
     * Check if internet permission is granted.
     */
    public static boolean isInternetPermissionGranted() {
        return isPermissionGranted("android.permission.INTERNET");
    }
    
    /**
     * Check if multiple permissions are granted.
     */
    public static boolean arePermissionsGranted(String... permissions) {
        for (String permission : permissions) {
            if (!isPermissionGranted(permission)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Request permission if not granted. Throws exception if not granted on API 22 and below.
     */
    public static void requirePermission(String permission) throws Exceptions.PermissionDeniedException {
        if (!isPermissionGranted(permission)) {
            throw new Exceptions.PermissionDeniedException(permission);
        }
    }
    
    /**
     * Require overlay permission specifically.
     */
    public static void requireOverlayPermission() throws Exceptions.PermissionDeniedException {
        if (!isOverlayPermissionGranted()) {
            throw new Exceptions.PermissionDeniedException("android.permission.SYSTEM_ALERT_WINDOW");
        }
    }
    
    /**
     * Require multiple permissions.
     */
    public static void requirePermissions(String... permissions) throws Exceptions.PermissionDeniedException {
        for (String permission : permissions) {
            if (!isPermissionGranted(permission)) {
                throw new Exceptions.PermissionDeniedException(permission);
            }
        }
    }
}
