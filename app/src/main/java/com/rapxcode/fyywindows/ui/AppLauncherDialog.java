package com.rapxcode.fyywindows.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.widget.ArrayAdapter;

import java.util.ArrayList;
import java.util.List;

public class AppLauncherDialog {
    public static void show(Context context) {
        PackageManager pm = context.getPackageManager();
        List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        
        List<String> appNames = new ArrayList<>();
        List<String> packageNames = new ArrayList<>();
        
        for (ApplicationInfo packageInfo : packages) {
            // Only show launchable apps (excluding system non-launchables)
            if (pm.getLaunchIntentForPackage(packageInfo.packageName) != null) {
                appNames.add(packageInfo.loadLabel(pm).toString() + "\n(" + packageInfo.packageName + ")");
                packageNames.add(packageInfo.packageName);
            }
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_list_item_1, appNames);
        
        new AlertDialog.Builder(context, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Fyy App Engine")
            .setAdapter(adapter, (dialog, which) -> {
                String pkg = packageNames.get(which);
                Intent launchIntent = pm.getLaunchIntentForPackage(pkg);
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(launchIntent);
                }
            })
            .setPositiveButton("Close", null)
            .show();
    }
}
