package com.virtualapppubg.client.hook.base;

import android.content.Context;
import android.content.pm.PackageManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.AppInfo;
import java.lang.reflect.Method;

/** One hooked binder/interface method (dynamic-proxy hook framework). */
public abstract class Hook {
    private boolean enable = true;

    public Object afterHook(Object obj, Method method, Object[] objArr, Object obj2) throws Throwable {
        return obj2;
    }

    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        return true;
    }

    public final AppInfo findAppInfo(String str) {
        return VirtualCore.getCore().findApp(str);
    }

    public final Context getHostContext() {
        return VirtualCore.getCore().getContext();
    }

    public final String getHostPkg() {
        return VirtualCore.getCore().getHostPkg();
    }

    public abstract String getName();

    public final PackageManager getPM() {
        return VirtualCore.getPM();
    }

    public final PackageManager getUnhookPM() {
        return VirtualCore.getCore().getUnHookPackageManager();
    }

    public final boolean isAppPkg(String str) {
        if (str == null || str.equals(getHostPkg())) {
            return false;
        }
        return VirtualCore.getCore().isAppInstalled(str);
    }

    public final boolean isAppProcess() {
        return VirtualCore.getCore().isVAppProcess();
    }

    public boolean isEnable() {
        return this.enable;
    }

    public final boolean isMainProcess() {
        return VirtualCore.getCore().isMainProcess();
    }

    public final boolean isServiceProcess() {
        return VirtualCore.getCore().isServiceProcess();
    }

    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return method.invoke(obj, objArr);
    }

    public void setEnable(boolean z) {
        this.enable = z;
    }

    public String toString() {
        return "Hook${ " + getName() + " }";
    }
}
