package com.virtualapppubg.client.hook.patchs.mount;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import com.virtualapppubg.helper.storage.VirtualStorage;
import java.lang.reflect.Method;

class Hook_GetVolumeList extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object afterHook(Object obj, Method method, Object[] objArr, Object obj2) throws Throwable {
        try {
            VirtualStorage.rewriteVolumes(obj2);
        } catch (Throwable unused) {
        }
        return super.afterHook(obj, method, objArr, obj2);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        HookUtils.replaceFirstAppPkg(objArr);
        return super.beforeHook(obj, method, objArr);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getVolumeList";
    }
}
