package com.virtualapppubg.client.hook.patchs.am;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.patchs.pm.PermissionManagerPatch;
import java.lang.reflect.Method;

public class Hook_CheckPermission extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "checkPermission";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess() || isServiceProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        String str = (String) objArr[0];
        if (str == null) {
            return method.invoke(obj, objArr);
        }
        if ("android.permission.INTERACT_ACROSS_USERS".equals(str) || "android.permission.INTERACT_ACROSS_USERS_FULL".equals(str)) {
            return -1;
        }
        if (PermissionManagerPatch.isForceGranted(str) || str.endsWith(".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION") || "android.permission.BACKUP".equals(str) || "android.permission.ACCOUNT_MANAGER".equals(str) || "com.google.android.providers.settings.permission.WRITE_GSETTINGS".equals(str)) {
            return 0;
        }
        return method.invoke(obj, objArr);
    }
}
