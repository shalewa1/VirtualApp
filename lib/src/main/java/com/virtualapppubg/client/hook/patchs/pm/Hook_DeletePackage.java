package com.virtualapppubg.client.hook.patchs.pm;

import android.content.pm.IPackageDeleteObserver2;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_DeletePackage extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "deletePackage";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        String str = (String) objArr[0];
        if (!isAppPkg(str)) {
            return method.invoke(obj, objArr);
        }
        try {
            VirtualCore.getCore().uninstallApp(str);
            IPackageDeleteObserver2 iPackageDeleteObserver2 = (IPackageDeleteObserver2) objArr[1];
            if (iPackageDeleteObserver2 != null) {
                iPackageDeleteObserver2.onPackageDeleted(str, 0, "Delete success.");
            }
        } catch (Throwable unused) {
        }
        return 0;
    }
}
