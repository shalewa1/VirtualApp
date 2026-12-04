package com.virtualapppubg.internal.w2;

import android.app.ActivityThread;
import android.app.IActivityManager;
import android.content.Context;
import android.content.IContentProvider;
import android.content.pm.ProviderInfo;
import android.os.Build;
import android.os.IBinder;
import com.virtualapppubg.client.core.VirtualCore;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Real name: ActivityThreadCompat (installProvider). */

public abstract class b {
    public static final Method a;

    /**
     * ActivityThread.installProvider(Context, ContentProviderHolder, ProviderInfo, boolean, boolean,
     * boolean); the holder class moved to android.app.ContentProviderHolder in API 26.
     */
    static {
        Method method = null;
        try {
            Class<?> holderClass = null;
            if (Build.VERSION.SDK_INT >= 26) {
                try {
                    holderClass = Class.forName("android.app.ContentProviderHolder");
                } catch (Throwable unused) {
                }
            }
            if (holderClass == null) {
                holderClass = IActivityManager.ContentProviderHolder.class;
            }
            method = ActivityThread.class.getDeclaredMethod("installProvider", Context.class, holderClass, ProviderInfo.class, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE);
        } catch (Throwable unused2) {
        }
        a = method;
    }

    public static Object a(ActivityThread activityThread) {
        return new com.virtualapppubg.internal.z2.b(activityThread).f("mBoundApplication");
    }

    public static IActivityManager.ContentProviderHolder b(Context context, ProviderInfo providerInfo) {
        Method method = a;
        if (method == null) {
            return null;
        }
        if (!method.isAccessible()) {
            method.setAccessible(true);
        }
        ActivityThread activityThreadMainThread = VirtualCore.mainThread();
        try {
            Boolean bool = Boolean.TRUE;
            Object objInvoke = method.invoke(activityThreadMainThread, context, null, providerInfo, Boolean.FALSE, bool, bool);
            if (objInvoke == null) {
                return null;
            }
            if (objInvoke instanceof IActivityManager.ContentProviderHolder) {
                return (IActivityManager.ContentProviderHolder) objInvoke;
            }
            IActivityManager.ContentProviderHolder contentProviderHolder = new IActivityManager.ContentProviderHolder(providerInfo);
            try {
                Field declaredField = objInvoke.getClass().getDeclaredField("provider");
                declaredField.setAccessible(true);
                contentProviderHolder.provider = (IContentProvider) declaredField.get(objInvoke);
            } catch (Throwable unused) {
                contentProviderHolder.provider = (IContentProvider) com.virtualapppubg.internal.z2.b.i(objInvoke).f("provider");
            }
            try {
                Field declaredField2 = objInvoke.getClass().getDeclaredField("connection");
                declaredField2.setAccessible(true);
                contentProviderHolder.connection = (IBinder) declaredField2.get(objInvoke);
            } catch (Throwable unused2) {
            }
            contentProviderHolder.noReleaseNeeded = true;
            return contentProviderHolder;
        } catch (Throwable unused3) {
            return null;
        }
    }
}
