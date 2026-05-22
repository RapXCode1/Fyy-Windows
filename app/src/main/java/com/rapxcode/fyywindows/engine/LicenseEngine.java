package com.rapxcode.fyywindows.engine;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import com.rapxcode.fyywindows.core.Constants;
import com.rapxcode.fyywindows.core.Exceptions;
import com.rapxcode.fyywindows.utils.LogManager;
import com.rapxcode.fyywindows.utils.PrefsManager;

/**
 * License validation engine using SHA-256 hashing.
 * Handles license key validation and license level management.
 */
public class LicenseEngine {
    
    private static final String TAG = "LicenseEngine";
    private static LicenseEngine instance;
    
    private LicenseEngine() {
        // Prevent instantiation - use getInstance
    }
    
    /**
     * Get singleton instance.
     */
    public static synchronized LicenseEngine getInstance() {
        if (instance == null) {
            instance = new LicenseEngine();
        }
        return instance;
    }
    
    /**
     * Validate license key and set license level.
     * 
     * @param inputKey The license key to validate
     * @return true if validation succeeds, false otherwise
     * @throws Exceptions.LicenseException if validation fails
     */
    public boolean validateLicense(String inputKey) throws Exceptions.LicenseException {
        if (inputKey == null || inputKey.trim().isEmpty()) {
            LogManager.w(TAG, "License validation failed: empty key");
            throw new Exceptions.LicenseException("License key cannot be empty");
        }
        
        try {
            String keyHash = sha256(inputKey);
            String licenseLevel = getLicenseLevelFromHash(keyHash);
            
            if (licenseLevel == null) {
                LogManager.w(TAG, "License validation failed: unknown key");
                throw new Exceptions.LicenseException("Invalid license key");
            }
            
            // Store the validated license level
            PrefsManager.getInstance().setLicenseLevel(licenseLevel);
            LogManager.i(TAG, "License validated: " + licenseLevel);
            
            return true;
            
        } catch (NoSuchAlgorithmException e) {
            LogManager.e(TAG, "SHA-256 algorithm not available", e);
            throw new Exceptions.LicenseException("License validation error", e);
        }
    }
    
    /**
     * Get license level from key without storing it.
     * Used for preview/checking without committing.
     */
    public String previewLicenseLevel(String inputKey) throws Exceptions.LicenseException {
        if (inputKey == null || inputKey.trim().isEmpty()) {
            return null;
        }
        
        try {
            String keyHash = sha256(inputKey);
            return getLicenseLevelFromHash(keyHash);
        } catch (NoSuchAlgorithmException e) {
            LogManager.e(TAG, "SHA-256 algorithm not available", e);
            throw new Exceptions.LicenseException("License validation error", e);
        }
    }
    
    /**
     * Get current license level (previously validated).
     */
    public String getCurrentLicenseLevel() {
        return PrefsManager.getInstance().getLicenseLevel();
    }
    
    /**
     * Check if current license is premium or above.
     */
    public boolean isPremiumOrAbove() {
        String level = getCurrentLicenseLevel();
        return Constants.LICENSE_PREMIUM.equals(level) || Constants.LICENSE_ADMIN.equals(level);
    }
    
    /**
     * Check if current license is admin.
     */
    public boolean isAdmin() {
        return Constants.LICENSE_ADMIN.equals(getCurrentLicenseLevel());
    }
    
    /**
     * Check if license is free (default).
     */
    public boolean isFree() {
        return Constants.LICENSE_FREE.equals(getCurrentLicenseLevel());
    }
    
    /**
     * Reset license to free.
     */
    public void resetToFree() {
        PrefsManager.getInstance().setLicenseLevel(Constants.LICENSE_FREE);
        LogManager.i(TAG, "License reset to FREE");
    }
    
    // ==================== Private Helper Methods ====================
    
    /**
     * Compute SHA-256 hash of input string.
     */
    private String sha256(String input) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] encodedhash = digest.digest(input.getBytes());
        return bytesToHex(encodedhash);
    }
    
    /**
     * Convert bytes to hex string.
     */
    private String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
    
    /**
     * Get license level based on hash.
     */
    private String getLicenseLevelFromHash(String hash) {
        // Compare against stored hashes
        if (Constants.FREE_KEY_HASH.equals(hash)) {
            return Constants.LICENSE_FREE;
        }
        if (Constants.PREMIUM_KEY_HASH.equals(hash)) {
            return Constants.LICENSE_PREMIUM;
        }
        if (Constants.ADMIN_KEY_HASH.equals(hash)) {
            return Constants.LICENSE_ADMIN;
        }
        
        // In production, only use the hashes from Constants.java
        
        return null;
    }
    
    /**
     * Generate test license key hashes (for development only).
     * In production, these should be pre-computed and stored securely.
     */
    public static String generateTestKeyHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(input.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }
}
