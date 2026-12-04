package com.virtualapppubg.client.hook.patchs.notification;

import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_CancelNotificationWithTag extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "cancelNotificationWithTag";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (!VirtualCore.getCore().isHostPackageName((String) objArr[0])) {
            objArr[0] = getHostPkg();
        }
        return method.invoke(obj, objArr);
    }
}
