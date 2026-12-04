package com.virtualapppubg.client.hook.patchs.pm;

import android.os.Process;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_GetNameForUid extends Hook {
    
    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        int iIntValue;
        if (objArr == null || objArr.length <= 0) {
            iIntValue = 0;
        } else {
            Object obj2 = objArr[0];
            if (obj2 instanceof Number) {
                iIntValue = ((Number) obj2).intValue();
            } else {
                iIntValue = 0;
            }
        }
        return iIntValue == Process.myUid() || iIntValue == 1000 || iIntValue == 0;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getNameForUid";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return true;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        VClientImpl client = VClientImpl.getClient();
        String currentPackage = client != null ? client.getCurrentPackage() : null;
        return currentPackage != null ? currentPackage : getHostPkg();
    }
}
