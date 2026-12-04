package com.virtualapppubg.client.hook.patchs.pm;

import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.w2.j;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

class Hook_QueryContentProviders extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "queryContentProviders";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        String str = (String) objArr[0];
        Object obj2 = objArr[2];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        e eVar = e.d;
        eVar.getClass();
        try {
            List list = eVar.b().queryContentProviders(str, iIntValue).getList();
            if (!j.d(method)) {
                return list;
            }
            if (list == null) {
                list = Collections.emptyList();
            }
            return j.a(method, list);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
