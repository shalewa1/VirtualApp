package com.virtualapppubg.client.hook.patchs.pm;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_IsPackageAvailable extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "isPackageAvailable";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        String str = (String) objArr[0];
        if (isAppPkg(str)) {
            return Boolean.TRUE;
        }
        if (isAppProcess()) {
            return ("android".equals(str) || getHostPkg().equals(str)) ? Boolean.TRUE : Boolean.FALSE;
        }
        return method.invoke(obj, objArr);
    }
}
