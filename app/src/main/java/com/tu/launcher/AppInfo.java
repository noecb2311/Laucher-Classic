package com.tu.launcher;

import android.content.Intent;
import android.graphics.drawable.Drawable;

public class AppInfo {
    public final String packageName;
    public final String label;
    public final Drawable icon;
    public final Intent launchIntent;

    public AppInfo(String packageName, String label, Drawable icon, Intent launchIntent) {
        this.packageName = packageName;
        this.label = label;
        this.icon = icon;
        this.launchIntent = launchIntent;
    }
}
