package com.virtualapppubg.internal.w2;

import android.app.ActivityManagerNative;
import android.app.IActivityManager;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

/**
 * Finishes an activity by token through whichever framework entry point exists (tries
 * ActivityClient, ActivityTaskManager, IActivityManager int/boolean overloads,
 * then a 3-argument reflective call).
 * <p>Real name: FinishActivityCompat.
 */

public abstract class a {
    public static void a(IBinder iBinder) {
        if (iBinder == null) {
            return;
        }
        Integer zero = 0;
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                Class<?> cls = Class.forName("android.app.ActivityClient");
                Object activityClient = cls.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                ((Boolean) cls.getMethod("finishActivity", IBinder.class, Integer.TYPE, Intent.class, Integer.TYPE).invoke(activityClient, iBinder, -1, null, zero)).booleanValue();
                return;
            } catch (Throwable unused) {
            }
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                Object service = Class.forName("android.app.ActivityTaskManager").getMethod("getService", new Class[0]).invoke(null, new Object[0]);
                ((Boolean) service.getClass().getMethod("finishActivity", IBinder.class, Integer.TYPE, Intent.class, Integer.TYPE).invoke(service, iBinder, -1, null, zero)).booleanValue();
                return;
            } catch (Throwable unused2) {
            }
        }
        try {
            IActivityManager iActivityManager = ActivityManagerNative.getDefault();
            ((Boolean) iActivityManager.getClass().getMethod("finishActivity", IBinder.class, Integer.TYPE, Intent.class, Integer.TYPE).invoke(iActivityManager, iBinder, -1, null, zero)).booleanValue();
            return;
        } catch (Throwable unused3) {
        }
        try {
            IActivityManager iActivityManager2 = ActivityManagerNative.getDefault();
            ((Boolean) iActivityManager2.getClass().getMethod("finishActivity", IBinder.class, Integer.TYPE, Intent.class, Boolean.TYPE).invoke(iActivityManager2, iBinder, -1, null, Boolean.FALSE)).booleanValue();
            return;
        } catch (Throwable unused4) {
        }
        try {
            ((Boolean) com.virtualapppubg.internal.z2.b.i(ActivityManagerNative.getDefault()).b("finishActivity", iBinder, -1, null).e()).booleanValue();
        } catch (Throwable unused5) {
        }
    }
}
