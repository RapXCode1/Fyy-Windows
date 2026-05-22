package com.rapxcode.fyywindows.utils;

import android.util.Log;

/**
 * Centralized logging manager with FyyWindows tag prefix.
 * All logs are tagged with Constants.LOG_TAG for easy filtering.
 */
public final class LogManager {
    
    private LogManager() {
        throw new AssertionError("Cannot instantiate LogManager");
    }
    
    /**
     * Log debug message.
     */
    public static void d(String tag, String message) {
        Log.d(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message);
    }
    
    /**
     * Log debug message with exception.
     */
    public static void d(String tag, String message, Throwable throwable) {
        Log.d(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message, throwable);
    }
    
    /**
     * Log info message.
     */
    public static void i(String tag, String message) {
        Log.i(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message);
    }
    
    /**
     * Log info message with exception.
     */
    public static void i(String tag, String message, Throwable throwable) {
        Log.i(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message, throwable);
    }
    
    /**
     * Log warning message.
     */
    public static void w(String tag, String message) {
        Log.w(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message);
    }
    
    /**
     * Log warning message with exception.
     */
    public static void w(String tag, String message, Throwable throwable) {
        Log.w(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message, throwable);
    }
    
    /**
     * Log error message.
     */
    public static void e(String tag, String message) {
        Log.e(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message);
    }
    
    /**
     * Log error message with exception.
     */
    public static void e(String tag, String message, Throwable throwable) {
        Log.e(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message, throwable);
    }
    
    /**
     * Log verbose message.
     */
    public static void v(String tag, String message) {
        Log.v(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message);
    }
    
    /**
     * Log WTF (What a Terrible Failure) message.
     */
    public static void wtf(String tag, String message) {
        Log.wtf(com.rapxcode.fyywindows.core.Constants.LOG_TAG + "/" + tag, message);
    }
}
