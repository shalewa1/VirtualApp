package com.virtualapppubg.client.hook.patchs.alerm;

import android.os.WorkSource;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Method;

class Hook_Set extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        int iM0 = a.m0(String.class, objArr);
        if (iM0 >= 0 && objArr[iM0] != null) {
            objArr[iM0] = VirtualCore.getCore().getHostPkg();
        }
        int iM1 = a.m0(WorkSource.class, objArr);
        if (iM1 < 0) {
            return true;
        }
        objArr[iM1] = null;
        return true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "set";
    }
}
