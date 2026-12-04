package com.virtualapppubg.client.hook.patchs.pm;

import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.w2.j;
import java.lang.reflect.Method;
import java.util.List;

class Hook_GetInstalledApplications extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getInstalledApplications";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Object obj2 = objArr[0];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        e eVar = e.d;
        eVar.getClass();
        try {
            List list = eVar.b().getInstalledApplications(iIntValue).getList();
            if (isMainProcess()) {
                list.addAll(getUnhookPM().getInstalledApplications(iIntValue));
            }
            return j.d(method) ? j.a(method, list) : list;
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
