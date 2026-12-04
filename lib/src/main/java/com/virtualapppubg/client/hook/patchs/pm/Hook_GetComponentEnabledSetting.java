package com.virtualapppubg.client.hook.patchs.pm;

import android.content.ComponentName;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_GetComponentEnabledSetting extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getComponentEnabledSetting";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ComponentName componentName = (ComponentName) objArr[0];
        if (componentName == null || !isAppPkg(componentName.getPackageName())) {
            return method.invoke(obj, objArr);
        }
        return 1;
    }
}
