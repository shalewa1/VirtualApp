package com.virtualapppubg.client.hook.providers;

import com.virtualapppubg.client.core.VirtualCore;
import java.lang.reflect.Method;

public class DownloadProviderHook extends ProviderHook {
    public DownloadProviderHook(Object obj) {
        super(obj);
    }

    @Override // com.virtualapppubg.client.hook.providers.ProviderHook
    public void processArgs(Method method, Object... objArr) {
        if (objArr == null || objArr.length <= 0) {
            return;
        }
        Object obj = objArr[0];
        if (obj instanceof String) {
            if (VirtualCore.getCore().isAppInstalled((String) obj)) {
                objArr[0] = VirtualCore.getCore().getHostPkg();
            }
        }
    }
}
