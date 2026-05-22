package com.rapxcode.fyywindows.utils;

import android.app.ActivityManager;
import android.content.Context;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.core.Constants;

/**
 * Memory management and monitoring utility.
 * Tracks memory usage and triggers cleanup when needed.
 */
public final class MemoryManager {
    
    private MemoryManager() {
        throw new AssertionError("Cannot instantiate MemoryManager");
    }
    
    /**
     * Get current memory usage in MB.
     */
    public static long getCurrentMemoryUsageMB() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
    }
    
    /**
     * Check if memory usage exceeds limit.
     */
    public static boolean isMemoryExceeded() {
        return getCurrentMemoryUsageMB() > Constants.MEMORY_USAGE_LIMIT_MB;
    }
    
    /**
     * Get memory usage percentage.
     */
    public static int getMemoryUsagePercent() {
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        return (int) ((usedMemory * 100) / maxMemory);
    }
    
    /**
     * Check if system is low on memory.
     */
    public static boolean isSystemLowMemory() {
        Context context = AppCore.getApplication();
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        
        if (activityManager == null) {
            return false;
        }
        
        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        activityManager.getMemoryInfo(memoryInfo);
        return memoryInfo.lowMemory;
    }
    
    /**
     * Force garbage collection (use sparingly).
     */
    public static void triggerGarbageCollection() {
        System.gc();
        LogManager.d("MemoryManager", "Garbage collection triggered");
    }
    
    /**
     * Get available memory in MB.
     */
    public static long getAvailableMemoryMB() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.freeMemory() / (1024 * 1024);
    }
    
    /**
     * Get total memory allocated to app in MB.
     */
    public static long getTotalAllocatedMemoryMB() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() / (1024 * 1024);
    }
}
