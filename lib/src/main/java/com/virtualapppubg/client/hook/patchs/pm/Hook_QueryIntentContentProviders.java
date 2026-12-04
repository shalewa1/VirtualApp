package com.virtualapppubg.client.hook.patchs.pm;

import android.annotation.TargetApi;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.w2.j;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

@TargetApi(19)
class Hook_QueryIntentContentProviders extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "queryIntentContentProviders";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        e eVar = e.d;
        Intent intent = (Intent) objArr[0];
        String str = (String) objArr[1];
        Object obj2 = objArr[2];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        eVar.getClass();
        try {
            List<ResolveInfo> listQueryIntentContentProviders = eVar.b().queryIntentContentProviders(intent, str, iIntValue);
            if (!j.d(method)) {
                return listQueryIntentContentProviders;
            }
            if (listQueryIntentContentProviders == null) {
                listQueryIntentContentProviders = Collections.emptyList();
            }
            return j.a(method, listQueryIntentContentProviders);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
