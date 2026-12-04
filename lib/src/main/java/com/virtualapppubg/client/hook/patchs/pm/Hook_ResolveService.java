package com.virtualapppubg.client.hook.patchs.pm;

import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.e;
import java.lang.reflect.Method;

class Hook_ResolveService extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "resolveService";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Intent intent = (Intent) objArr[0];
        String str = (String) objArr[1];
        Object obj2 = objArr[2];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        e eVar = e.d;
        eVar.getClass();
        try {
            ResolveInfo resolveInfoResolveService = eVar.b().resolveService(intent, str, iIntValue);
            return resolveInfoResolveService == null ? (ResolveInfo) method.invoke(obj, objArr) : resolveInfoResolveService;
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
