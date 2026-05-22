package com.rapxcode.fyywindows.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Debug;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.Constants;

/**
 * Device utility methods for checking device capabilities and information.
 */
public final class DeviceUtils {
    
    private DeviceUtils() {
        throw new AssertionError("Cannot instantiate DeviceUtils");
    }
    
    /**
     * Get device model.
     */
    public static String getDeviceModel() {
        return Build.MODEL;
    }
    
    /**
     * Get manufacturer.
     */
    public static String getManufacturer() {
        return Build.MANUFACTURER;
    }
    
    /**
     * Get Android API level.
     */
    public static int getApiLevel() {
        return Build.VERSION.SDK_INT;
    }
    
    /**
     * Check if device has accelerometer sensor.
     */
    public static boolean hasAccelerometer() {
        Context context = AppCore.getApplication();
        SensorManager sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager == null) {
            return false;
        }
        Sensor accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        return accelerometer != null;
    }
    
    /**
     * Get available RAM in MB.
     */
    public static long getAvailableMemoryMB() {
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory() / (1024 * 1024);
        long totalMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory = runtime.freeMemory() / (1024 * 1024);
        return freeMemory + (maxMemory - totalMemory);
    }
    
    /**
     * Get total RAM in MB.
     */
    public static long getTotalMemoryMB() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.maxMemory() / (1024 * 1024);
    }
    
    /**
     * Get used native memory in MB.
     */
    public static long getNativeMemoryMB() {
        return Debug.getNativeHeapAllocatedSize() / (1024 * 1024);
    }
    
    /**
     * Check if memory usage exceeds limit.
     */
    public static boolean isMemoryExceeded(long limitMB) {
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        return usedMemory > limitMB;
    }
    
    /**
     * Get app memory info.
     */
    public static ActivityManager.MemoryInfo getMemoryInfo() {
        Context context = AppCore.getApplication();
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        if (activityManager != null) {
            activityManager.getMemoryInfo(memoryInfo);
        }
        return memoryInfo;
    }
    
    /**
     * Check if device is in low memory state.
     */
    public static boolean isLowMemory() {
        ActivityManager.MemoryInfo memoryInfo = getMemoryInfo();
        return memoryInfo.lowMemory;
    }
    
    /**
     * Get screen density.
     */
    public static float getScreenDensity() {
        return AppCore.getApplication().getResources().getDisplayMetrics().density;
    }
    
    /**
     * Get screen width in pixels.
     */
    public static int getScreenWidth() {
        return AppCore.getApplication().getResources().getDisplayMetrics().widthPixels;
    }
    
    /**
     * Get screen height in pixels.
     */
    public static int getScreenHeight() {
        return AppCore.getApplication().getResources().getDisplayMetrics().heightPixels;
    }
}
