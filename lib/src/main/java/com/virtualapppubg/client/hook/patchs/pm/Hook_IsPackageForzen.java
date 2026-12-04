package com.virtualapppubg.client.hook.patchs.pm;

import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_IsPackageForzen extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "sPackageForzen";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return isAppPkg((String) objArr[0]) ? Boolean.FALSE : method.invoke(obj, objArr);
    }
}
