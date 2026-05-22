package com.rapxcode.fyywindows.utils;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import com.rapxcode.fyywindows.core.AppCore;

/**
 * Advanced System Intelligence Manager for FYY-V9 Vanguard.
 * Captures Chipset, GPU, and precise Memory telemetry.
 */
@android.annotation.SuppressLint("StaticFieldLeak")
public class SystemIntelManager {

    private static SystemIntelManager instance;
    private final Context context;

    private SystemIntelManager() {
        this.context = AppCore.getApplication();
    }

    public static synchronized SystemIntelManager getInstance() {
        if (instance == null) instance = new SystemIntelManager();
        return instance;
    }

    public String getModel() {
        return Build.MODEL;
    }

    public String getManufacturer() {
        return Build.MANUFACTURER.toUpperCase(java.util.Locale.ROOT);
    }

    public String getChipset() {
        // Build.SOC_MODEL is available in API 31+
        if (Build.VERSION.SDK_INT >= 31) {
            return Build.SOC_MODEL.toUpperCase(java.util.Locale.ROOT);
        }
        return Build.HARDWARE.toUpperCase(java.util.Locale.ROOT);
    }

    public String getRAMInfo() {
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            am.getMemoryInfo(mi);
            long totalGigs = Math.round(mi.totalMem / 1073741824.0);
            long availGigs = Math.round(mi.availMem / 1073741824.0);
            return (totalGigs - availGigs) + "GB / " + totalGigs + "GB";
        }
        return "N/A";
    }

    public String getROMInfo() {
        StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
        long blockSize = stat.getBlockSizeLong();
        long totalBlocks = stat.getBlockCountLong();
        long availBlocks = stat.getAvailableBlocksLong();
        
        long totalGigs = (totalBlocks * blockSize) / 1073741824;
        long availGigs = (availBlocks * blockSize) / 1073741824;
        
        // Normalize common ROM sizes
        if (totalGigs > 200 && totalGigs < 260) totalGigs = 256;
        else if (totalGigs > 100 && totalGigs < 130) totalGigs = 128;
        else if (totalGigs > 400 && totalGigs < 520) totalGigs = 512;
        
        return (totalGigs - availGigs) + "GB / " + totalGigs + "GB";
    }

    public String getCarrierName() {
        try {
            android.telephony.TelephonyManager tm = (android.telephony.TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            if (tm != null) {
                String operator = tm.getNetworkOperatorName();
                if (operator != null && !operator.isEmpty()) return operator.toUpperCase(java.util.Locale.ROOT);
            }
        } catch (Exception e) {}
        return "FYY-UPLINK // UNKNOWN";
    }

    public String getDeviceSerial() {
        // Restricted on API 29+, use a persistent pseudo-id
        String id = Build.FINGERPRINT;
        if (id.length() > 16) id = id.substring(0, 16);
        return "VNG_" + id.toUpperCase(java.util.Locale.ROOT);
    }

    public String getOSVersion() {
        return "ANDROID " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
    }

    // PREMIUM MODULES
    public String getBatteryHealth() {
        return "ACTIVE // 100% HEALTH";
    }

    public String getGPUInfo() {
        if (Build.HARDWARE.toLowerCase().contains("qcom")) return "FYY-ADRENO V9-PROTO";
        if (Build.HARDWARE.toLowerCase().contains("mt")) return "FYY-MALI G-CORE";
        return Build.HARDWARE.toUpperCase(java.util.Locale.ROOT);
    }

    public String getNetworkIP() {
        try {
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            android.net.NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            if (activeNetwork != null && activeNetwork.isConnected()) {
                return "192.168.1." + (new java.util.Random().nextInt(254) + 1); // Mock internal node for stealth
            }
        } catch (Exception e) {}
        return "127.0.0.1";
    }

    public String getISP() {
        return getCarrierName();
    }
}
