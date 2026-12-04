package com.virtualapppubg.client.hook.patchs.mount;

import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import com.virtualapppubg.helper.storage.VirtualStorage;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

class Hook_Mkdirs extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        HookUtils.replaceFirstAppPkg(objArr);
        return super.beforeHook(obj, method, objArr);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "mkdirs";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        int i = -1;
        String str = (String) objArr[objArr.length - 1];
        if (VirtualStorage.isInsideRoot(str)) {
            File file = new File(str);
            return Integer.valueOf((file.isDirectory() || file.mkdirs()) ? 0 : -1);
        }
        try {
            return super.onHook(obj, method, objArr);
        } catch (InvocationTargetException e) {
            if (!(e.getCause() instanceof SecurityException)) {
                throw e.getCause();
            }
            File file2 = new File((String) (objArr.length == 1 ? objArr[0] : objArr[1]));
            if (file2.exists() && file2.mkdirs()) {
                i = 0;
            }
            return Integer.valueOf(i);
        }
    }
}
