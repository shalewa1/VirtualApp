package com.virtualapppubg.client.hook.patchs.pm;

import android.os.Process;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import com.virtualapppubg.internal.w2.h;
import java.lang.reflect.Method;

class Hook_GetPackageUid extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getPackageUid";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr != null && objArr.length > 0) {
            Object obj2 = objArr[0];
            if (obj2 instanceof String) {
                String str = (String) obj2;
                if (isAppProcess()) {
                    VClientImpl client = VClientImpl.getClient();
                    if (str.equals(client != null ? client.getCurrentPackage() : null) || VirtualCore.getCore().isAppInstalled(str) || h.t(str)) {
                        return Integer.valueOf(Process.myUid());
                    }
                }
            }
        }
        HookUtils.replaceFirstAppPkg(objArr);
        return method.invoke(obj, objArr);
    }
}
