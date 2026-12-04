package com.virtualapppubg.internal.q2;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.TypedArray;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import com.android.internal.R;

public abstract class a {
    public static void a(Activity activity) {
        Context baseContext = activity.getBaseContext();
        try {
            com.virtualapppubg.internal.z2.b bVarH = com.virtualapppubg.internal.z2.b.h(R.styleable.class);
            TypedArray typedArrayObtainStyledAttributes = activity.obtainStyledAttributes((int[]) bVarH.f("Window"));
            if (typedArrayObtainStyledAttributes != null) {
                if (typedArrayObtainStyledAttributes.getBoolean(((Integer) bVarH.f("Window_windowShowWallpaper")).intValue(), false)) {
                    activity.getWindow().setBackgroundDrawable(WallpaperManager.getInstance(activity).getDrawable());
                }
                typedArrayObtainStyledAttributes.recycle();
            }
        } catch (Throwable unused) {
        }
        try {
            Intent intent = activity.getIntent();
            ApplicationInfo applicationInfo = baseContext.getApplicationInfo();
            PackageManager packageManager = activity.getPackageManager();
            if (intent == null || !activity.isTaskRoot()) {
                return;
            }
            String str = "" + ((Object) applicationInfo.loadLabel(packageManager));
            Drawable drawableLoadIcon = applicationInfo.loadIcon(packageManager);
            activity.setTaskDescription(new ActivityManager.TaskDescription(str, drawableLoadIcon instanceof BitmapDrawable ? ((BitmapDrawable) drawableLoadIcon).getBitmap() : null));
        } catch (Throwable unused2) {
        }
    }
}
