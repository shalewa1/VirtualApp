package com.virtualapppubg.client.hook.patchs.pm;

import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.v2.b;
import com.virtualapppubg.service.IPackageManager;
import java.lang.reflect.Method;

class Hook_ResolveIntent extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "resolveIntent";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ResolveInfo resolveInfoResolveIntent;
        int i = 0;
        Intent intent = (Intent) objArr[0];
        String str = (String) objArr[1];
        Object obj2 = objArr[2];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        e eVar = e.d;
        eVar.getClass();
        while (true) {
            resolveInfoResolveIntent = null;
            if (i >= 2) {
                break;
            }
            try {
                IPackageManager iPackageManagerB = eVar.b();
                if (iPackageManagerB != null) {
                    resolveInfoResolveIntent = iPackageManagerB.resolveIntent(intent, str, iIntValue);
                    break;
                }
                continue;
            } catch (RemoteException unused) {
                eVar.a = null;
                b.a();
            }
            i++;
        }
        return resolveInfoResolveIntent == null ? (ResolveInfo) method.invoke(obj, objArr) : resolveInfoResolveIntent;
    }
}
