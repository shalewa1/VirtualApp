package com.virtualapppubg.client.hook.patchs.am;

import android.app.Application;
import android.app.IApplicationThread;
import android.app.IServiceConnection;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.IBinder;
import android.util.Log;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.env.HackServiceConnection;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_BindService extends Hook {
    private static void logGoogleBind(Intent intent, String str, Object obj) {
        if (intent == null) {
            return;
        }
        try {
            String strFlattenToShortString = intent.getComponent() != null ? intent.getComponent().flattenToShortString() : null;
            String str2 = intent.getPackage();
            String action = intent.getAction();
            String str3 = String.valueOf(strFlattenToShortString) + " " + str2 + " " + action;
            if (str3.contains("google") || str3.contains("vending") || str3.contains("gms")) {
                Log.e("VIRTUALAPPPUBG_GMS", "bindService: path=" + str + " cmp=" + strFlattenToShortString + " pkg=" + str2 + " act=" + action + " res=" + obj);
            }
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "bindService";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess() || isServiceProcess();
    }

    private static Object failureValue(Method method) {
        return method.getReturnType() == Boolean.TYPE ? Boolean.FALSE : (Object) 0;
    }

    /**
     * Binds virtual services through the virtual activity manager; everything else goes to the
     * are guarded by try/catch).
     */
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr == null || objArr.length < 6) {
            try {
                return method.invoke(obj, objArr);
            } catch (Throwable unused) {
                return failureValue(method);
            }
        }
        IApplicationThread caller = (IApplicationThread) objArr[0];
        IBinder token = (IBinder) objArr[1];
        Intent intent = (Intent) objArr[2];
        String resolvedType = (String) objArr[3];
        IServiceConnection connection = (IServiceConnection) objArr[4];
        Object flagsArg = objArr[5];
        int flags;
        if (flagsArg instanceof Integer) {
            flags = ((Integer) flagsArg).intValue();
        } else if (flagsArg instanceof Long) {
            flags = ((Long) flagsArg).intValue();
        } else {
            flags = 0;
        }
        ServiceInfo serviceInfo = intent != null ? VirtualCore.getCore().resolveServiceInfo(intent) : null;
        if (serviceInfo != null) {
            String packageName = serviceInfo.packageName;
            intent.setComponent(new ComponentName(serviceInfo.packageName, serviceInfo.name));
            if (isAppPkg(packageName)) {
                int result = c.g().b(caller.asBinder(), token, intent, resolvedType, HackServiceConnection.getDelegate(VClientImpl.getClient().getCurrentApplication(), connection), flags);
                logGoogleBind(intent, "virtual", Integer.valueOf(result));
                if (method.getReturnType() == Boolean.TYPE || method.getReturnType() == Boolean.class) {
                    return Boolean.valueOf(result != 0);
                }
                return Integer.valueOf(result);
            }
        }
        if (intent != null && intent.getComponent() != null && isAppPkg(intent.getComponent().getPackageName())) {
            return failureValue(method);
        }
        if (intent != null && intent.getPackage() != null && isAppPkg(intent.getPackage())) {
            return failureValue(method);
        }
        if (connection != null) {
            Application currentApplication = VClientImpl.getClient().getCurrentApplication();
            if (currentApplication != null) {
                objArr[4] = HackServiceConnection.getDelegate(currentApplication, connection);
            }
        }
        for (int i = 6; i < objArr.length; i++) {
            Object arg = objArr[i];
            if ((arg instanceof String) && isAppPkg((String) arg)) {
                objArr[i] = getHostPkg();
            }
        }
        try {
            Object result2 = method.invoke(obj, objArr);
            logGoogleBind(intent, "system", result2);
            return result2;
        } catch (Throwable th) {
            logGoogleBind(intent, "system-EXCEPTION " + th, null);
            return failureValue(method);
        }
    }
}
