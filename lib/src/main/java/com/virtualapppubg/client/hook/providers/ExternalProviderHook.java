package com.virtualapppubg.client.hook.providers;

import android.os.Build;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Method;

public class ExternalProviderHook extends ProviderHook {
    public ExternalProviderHook(Object obj) {
        super(obj);
    }

    @Override // com.virtualapppubg.client.hook.providers.ProviderHook
    public void processArgs(Method method, Object... objArr) {
        super.processArgs(method, objArr);
        if (objArr == null || objArr.length <= 0) {
            return;
        }
        String hostPkg = VirtualCore.getCore().getHostPkg();
        if (hostPkg != null) {
            Object obj = objArr[0];
            if (obj instanceof String) {
                String str = (String) obj;
                if (!hostPkg.equals(str) && (str.contains(".") || VirtualCore.getCore().isAppInstalled(str))) {
                    objArr[0] = hostPkg;
                }
            }
        }
        if (Build.VERSION.SDK_INT >= 31) {
            a.J(objArr);
        }
    }
}
