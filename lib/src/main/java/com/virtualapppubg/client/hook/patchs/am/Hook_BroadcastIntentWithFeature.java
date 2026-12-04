package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class Hook_BroadcastIntentWithFeature extends Hook {
    private static final String TAG = "Hook_BroadcastIntentWithFeature";

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "broadcastIntentWithFeature";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr != null && objArr.length > 8) {
            Class<?> cls = method.getParameterTypes()[8];
            if (cls == String[].class) {
                objArr[8] = new String[]{VirtualCore.getPermissionBroadcast()};
            } else if (cls == String.class) {
                objArr[8] = VirtualCore.getPermissionBroadcast();
            }
        }
        try {
            return method.invoke(obj, objArr);
        } catch (Throwable th) {
            Throwable cause = th instanceof InvocationTargetException ? th.getCause() : th;
            if (cause instanceof SecurityException) {
                return 0;
            }
            if (cause != null) {
                throw cause;
            }
            throw th;
        }
    }
}
