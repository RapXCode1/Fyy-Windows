package com.rapxcode.fyywindows.container;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import com.rapxcode.fyywindows.core.AppCore;
import com.rapxcode.fyywindows.utils.LogManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Container for launching external apps.
 * Queries and manages installed application list.
 */
public class AppContainer {
    
    private static final String TAG = "AppContainer";
    
    /**
     * Container for app information.
     */
    public static class AppInfo {
        public String packageName;
        public String appName;
        public Drawable icon;
        
        public AppInfo(String packageName, String appName, Drawable icon) {
            this.packageName = packageName;
            this.appName = appName;
            this.icon = icon;
        }
    }
    
    /**
     * Get list of installed applications.
     */
    public static List<AppInfo> getInstalledApps() {
        List<AppInfo> appList = new ArrayList<>();
        PackageManager pm = AppCore.getApplication().getPackageManager();
        
        try {
            List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);
            
            for (ApplicationInfo appInfo : packages) {
                // Skip system apps
                if ((appInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                    continue;
                }
                
                try {
                    String appName = pm.getApplicationLabel(appInfo).toString();
                    Drawable icon = pm.getApplicationIcon(appInfo);
                    appList.add(new AppInfo(appInfo.packageName, appName, icon));
                } catch (Exception e) {
                    LogManager.w(TAG, "Error loading app info: " + appInfo.packageName);
                }
            }
        } catch (Exception e) {
            LogManager.e(TAG, "Error getting installed apps", e);
        }
        
        return appList;
    }
    
    /**
     * Launch application by package name.
     */
    public static boolean launchApp(String packageName) {
        try {
            Context context = AppCore.getApplication();
            PackageManager pm = context.getPackageManager();
            
            Intent intent = pm.getLaunchIntentForPackage(packageName);
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                LogManager.i(TAG, "Launched app: " + packageName);
                return true;
            } else {
                LogManager.w(TAG, "No launch intent for: " + packageName);
                return false;
            }
        } catch (Exception e) {
            LogManager.e(TAG, "Error launching app: " + packageName, e);
            return false;
        }
    }
}
