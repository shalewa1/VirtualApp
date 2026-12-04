package com.virtualapppubg.client.hook.patchs.am;

import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

public class Hook_GetServices extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getServices";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Object obj2 = objArr[0];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        Object obj3 = objArr[1];
        int iIntValue2 = obj3 instanceof Number ? ((Number) obj3).intValue() : 0;
        c cVar = c.c;
        cVar.getClass();
        try {
            return cVar.h().getServices(iIntValue, iIntValue2).getList();
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
