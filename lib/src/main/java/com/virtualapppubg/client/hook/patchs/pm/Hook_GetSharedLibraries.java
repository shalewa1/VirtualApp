package com.virtualapppubg.client.hook.patchs.pm;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;

class Hook_GetSharedLibraries extends Hook {
    private static final int MATCH_ANY_USER = 4194304;

    private static Object emptyList(Method method) {
        Class<?> returnType = method.getReturnType();
        if (returnType == Void.TYPE) {
            return null;
        }
        try {
            Class<?> cls = Class.forName("android.content.pm.ParceledListSlice");
            if (returnType.isAssignableFrom(cls)) {
                return cls.getMethod("emptyList", new Class[0]).invoke(null, new Object[0]);
            }
        } catch (Throwable unused) {
        }
        if (returnType.isAssignableFrom(ArrayList.class)) {
            return new ArrayList();
        }
        return null;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getSharedLibraries";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        try {
            HookUtils.replaceFirstAppPkg(objArr);
        } catch (Throwable unused) {
        }
        if (objArr != null) {
            for (int i = 0; i < objArr.length; i++) {
                Object obj2 = objArr[i];
                if (obj2 instanceof Integer) {
                    objArr[i] = Integer.valueOf(((Integer) obj2).intValue() & (-4194305));
                    break;
                }
            }
        }
        try {
            return method.invoke(obj, objArr);
        } catch (InvocationTargetException unused2) {
            return emptyList(method);
        } catch (Throwable unused3) {
            return emptyList(method);
        }
    }
}
