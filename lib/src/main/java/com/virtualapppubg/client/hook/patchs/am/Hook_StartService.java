package com.virtualapppubg.client.hook.patchs.am;

import android.app.IApplicationThread;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_StartService extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "startService";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess() || isServiceProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        IApplicationThread iApplicationThread = (IApplicationThread) objArr[0];
        Intent intent = (Intent) objArr[1];
        String str = (String) objArr[2];
        if (intent != null && intent.getComponent() != null && getHostPkg().equals(intent.getComponent().getPackageName())) {
            return method.invoke(obj, objArr);
        }
        ServiceInfo serviceInfoResolveServiceInfo = VirtualCore.getCore().resolveServiceInfo(intent);
        if (serviceInfoResolveServiceInfo != null) {
            String str2 = serviceInfoResolveServiceInfo.packageName;
            if (str2.equals(getHostPkg())) {
                return method.invoke(obj, objArr);
            }
            if (isAppPkg(str2)) {
                return c.g().p(iApplicationThread.asBinder(), intent, str);
            }
        }
        if (intent != null && intent.getComponent() != null && isAppPkg(intent.getComponent().getPackageName())) {
            return null;
        }
        if (intent != null && intent.getPackage() != null && isAppPkg(intent.getPackage())) {
            return null;
        }
        for (int i = 3; i < objArr.length; i++) {
            Object obj2 = objArr[i];
            if ((obj2 instanceof String) && isAppPkg((String) obj2)) {
                objArr[i] = getHostPkg();
            }
        }
        try {
            return method.invoke(obj, objArr);
        } catch (Throwable unused) {
            return null;
        }
    }
}
