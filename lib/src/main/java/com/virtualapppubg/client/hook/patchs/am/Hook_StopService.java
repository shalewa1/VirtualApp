package com.virtualapppubg.client.hook.patchs.am;

import android.app.IApplicationThread;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_StopService extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "stopService";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess() || isServiceProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ResolveInfo resolveInfoResolveService;
        IApplicationThread iApplicationThread = (IApplicationThread) objArr[0];
        Intent intent = (Intent) objArr[1];
        String str = (String) objArr[2];
        ComponentName component = intent.getComponent();
        PackageManager pm = VirtualCore.getPM();
        if (component == null && (resolveInfoResolveService = pm.resolveService(intent, 0)) != null && resolveInfoResolveService.serviceInfo != null) {
            ServiceInfo serviceInfo = resolveInfoResolveService.serviceInfo;
            component = new ComponentName(serviceInfo.packageName, serviceInfo.name);
        }
        return (component == null || !isAppPkg(component.getPackageName())) ? method.invoke(obj, objArr) : Integer.valueOf(c.g().q(iApplicationThread.asBinder(), intent, str));
    }
}
