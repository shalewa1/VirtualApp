package com.virtualapppubg.client.hook.patchs.am;

import android.content.Intent;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

class Hook_PeekService extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "peekService";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        HookUtils.replaceLastAppPkg(objArr);
        Intent intent = (Intent) objArr[0];
        String str = (String) objArr[1];
        c cVar = c.c;
        cVar.getClass();
        try {
            return cVar.h().peekService(intent, str);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
