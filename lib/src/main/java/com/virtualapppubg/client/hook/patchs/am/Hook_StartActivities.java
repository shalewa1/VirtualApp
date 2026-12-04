package com.virtualapppubg.client.hook.patchs.am;

import android.content.Intent;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Method;

class Hook_StartActivities extends Hook_BaseStartActivity {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "startActivities";
    }

    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_BaseStartActivity, com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        super.onHook(obj, method, objArr);
        int iM0 = a.m0(Intent[].class, objArr);
        if (iM0 != -1) {
            Intent[] intentArr = (Intent[]) objArr[iM0];
            for (int i = 0; i < intentArr.length; i++) {
                ActivityUtils.replaceIntent(null, intentArr, i);
            }
        }
        for (int i2 = 0; i2 < objArr.length; i2++) {
            Object obj2 = objArr[i2];
            if (obj2 instanceof String) {
                if (VirtualCore.getCore().isAppInstalled((String) obj2)) {
                    objArr[i2] = VirtualCore.getCore().getHostPkg();
                    break;
                }
            }
        }
        return method.invoke(obj, objArr);
    }
}
