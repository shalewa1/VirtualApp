package com.virtualapppubg.client.hook.patchs.pm;

import android.content.pm.PackageInfo;
import android.os.RemoteException;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.w2.j;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

class Hook_GetInstalledPackages extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getInstalledPackages";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Object obj2 = objArr[0];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        List<PackageInfo> arrayList = isAppProcess() ? new ArrayList<>(VirtualCore.getCore().getAppCount()) : VirtualCore.getCore().getUnHookPackageManager().getInstalledPackages(iIntValue);
        e eVar = e.d;
        eVar.getClass();
        try {
            arrayList.addAll(eVar.b().getInstalledPackages(iIntValue).getList());
            return j.d(method) ? j.a(method, arrayList) : arrayList;
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
