package com.virtualapppubg.client.hook.patchs.pm;

import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.v2.b;
import com.virtualapppubg.internal.w2.j;
import com.virtualapppubg.service.IPackageManager;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Hook_QueryIntentServices extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "queryIntentServices";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        List<ResolveInfo> listEmptyList;
        e eVar = e.d;
        int i = 0;
        Intent intent = (Intent) objArr[0];
        String str = (String) objArr[1];
        Object obj2 = objArr[2];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        eVar.getClass();
        while (true) {
            if (i >= 2) {
                listEmptyList = Collections.emptyList();
                break;
            }
            try {
                IPackageManager iPackageManagerB = eVar.b();
                if (iPackageManagerB != null) {
                    listEmptyList = iPackageManagerB.queryIntentServices(intent, str, iIntValue);
                    break;
                }
                continue;
            } catch (RemoteException unused) {
                eVar.a = null;
                b.a();
            }
            i++;
        }
        if (isServiceProcess()) {
            if (!j.d(method)) {
                return listEmptyList;
            }
            if (listEmptyList == null) {
                listEmptyList = Collections.emptyList();
            }
            return j.a(method, listEmptyList);
        }
        List listC = j.c(method.invoke(obj, objArr));
        if (listC == null) {
            listC = new ArrayList();
        }
        if (!listC.isEmpty()) {
            return j.d(method) ? j.a(method, listC) : listC;
        }
        if (listEmptyList == null || listEmptyList.isEmpty()) {
            return j.d(method) ? j.a(method, listC) : listC;
        }
        return j.d(method) ? j.a(method, listEmptyList) : listEmptyList;
    }
}
