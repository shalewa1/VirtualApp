package com.virtualapppubg.client.hook.patchs.pm;

import android.os.Build;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

class Hook_GetInstallSourceInfo extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getInstallSourceInfo";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess() && Build.VERSION.SDK_INT >= 30;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr != null && objArr.length > 0) {
            Object obj2 = objArr[0];
            if ((obj2 instanceof String) && isAppPkg((String) obj2) && Build.VERSION.SDK_INT >= 30) {
                try {
                    Constructor<?> declaredConstructor = Class.forName("android.content.pm.InstallSourceInfo").getDeclaredConstructor(String.class, Class.forName("android.content.pm.SigningInfo"), String.class, String.class);
                    declaredConstructor.setAccessible(true);
                    return declaredConstructor.newInstance("com.android.vending", null, "com.android.vending", "com.android.vending");
                } catch (Throwable unused) {
                }
            }
        }
        return method.invoke(obj, objArr);
    }
}
