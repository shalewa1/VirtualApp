package com.virtualapppubg.client.hook.providers;

import android.net.Uri;
import android.os.Bundle;
import com.virtualapppubg.internal.w2.c;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class SettingsProviderHook extends ExternalProviderHook {
    private static final String TAG = "SettingsProviderHook";

    public SettingsProviderHook(Object obj) {
        super(obj);
    }

    private static boolean isDevSetting(String str) {
        if (str == null) {
            return false;
        }
        return "adb_enabled".equals(str) || "development_settings_enabled".equals(str) || "adb_wifi_enabled".equals(str);
    }

    private static Bundle disabledValue() {
        Bundle bundle = new Bundle();
        bundle.putString("value", "0");
        return bundle;
    }

    /** Reports developer/adb settings as "0"; a SecurityException (or a known Binder crash) yields "0" too. */
    @Override // com.virtualapppubg.client.hook.providers.ProviderHook
    public Bundle call(Method method, Object[] objArr) throws IllegalAccessException, InvocationTargetException {
        if (objArr != null) {
            for (Object obj : objArr) {
                if ((obj instanceof String) && isDevSetting((String) obj)) {
                    return disabledValue();
                }
            }
        }
        try {
            Bundle bundleCall = super.call(method, objArr);
            if (bundleCall != null && objArr != null) {
                for (Object obj2 : objArr) {
                    if ((obj2 instanceof String) && isDevSetting((String) obj2)) {
                        bundleCall.putString("value", "0");
                        break;
                    }
                }
            }
            return bundleCall;
        } catch (Throwable th) {
            boolean z = th instanceof InvocationTargetException;
            Throwable cause = z ? th.getCause() : th;
            if ((cause instanceof SecurityException) || c.s(cause)) {
                return disabledValue();
            }
            if (z) {
                throw ((InvocationTargetException) th);
            }
            if (th instanceof IllegalAccessException) {
                throw ((IllegalAccessException) th);
            }
            throw new InvocationTargetException(cause != null ? cause : th);
        }
    }

    @Override // com.virtualapppubg.client.hook.providers.ProviderHook
    public Uri insert(Method method, Object[] objArr) throws IllegalAccessException, InvocationTargetException {
        try {
            return super.insert(method, objArr);
        } catch (Throwable th) {
            boolean z = th instanceof InvocationTargetException;
            Throwable cause = z ? th.getCause() : th;
            if ((cause instanceof SecurityException) || c.s(cause)) {
                return null;
            }
            if (z) {
                throw ((InvocationTargetException) th);
            }
            if (th instanceof IllegalAccessException) {
                throw ((IllegalAccessException) th);
            }
            throw new InvocationTargetException(cause != null ? cause : th);
        }
    }

    @Override // com.virtualapppubg.client.hook.providers.ExternalProviderHook, com.virtualapppubg.client.hook.providers.ProviderHook
    public void processArgs(Method method, Object... objArr) {
        super.processArgs(method, objArr);
    }
}
