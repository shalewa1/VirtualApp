package com.virtualapppubg.client.hook.patchs.notification;

import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_EnqueueNotification extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "enqueueNotification";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr != null && objArr.length > 0) {
            Object obj2 = objArr[0];
            if (obj2 instanceof String) {
                if (!VirtualCore.getCore().isHostPackageName((String) obj2)) {
                    objArr[0] = getHostPkg();
                }
            }
        }
        return method.invoke(obj, objArr);
    }
}
