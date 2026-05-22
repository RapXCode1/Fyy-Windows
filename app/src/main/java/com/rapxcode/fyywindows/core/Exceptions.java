package com.rapxcode.fyywindows.core;

/**
 * Custom exception hierarchy for FyyWindows.
 */
public final class Exceptions {
    
    private Exceptions() {
        throw new AssertionError("Cannot instantiate Exceptions");
    }
    
    /**
     * Exception thrown when required permission is not granted.
     */
    public static class PermissionDeniedException extends RuntimeException {
        public PermissionDeniedException(String permission) {
            super("Permission denied: " + permission);
        }
        
        public PermissionDeniedException(String permission, Throwable cause) {
            super("Permission denied: " + permission, cause);
        }
    }
    
    /**
     * Exception thrown when license validation fails.
     */
    public static class LicenseException extends RuntimeException {
        public LicenseException(String message) {
            super(message);
        }
        
        public LicenseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * Exception thrown when floating service operation fails.
     */
    public static class ServiceException extends RuntimeException {
        public ServiceException(String message) {
            super(message);
        }
        
        public ServiceException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * Exception thrown when window creation or manipulation fails.
     */
    public static class WindowException extends RuntimeException {
        public WindowException(String message) {
            super(message);
        }
        
        public WindowException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * Exception thrown when sensor operation fails.
     */
    public static class SensorException extends RuntimeException {
        public SensorException(String message) {
            super(message);
        }
        
        public SensorException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
