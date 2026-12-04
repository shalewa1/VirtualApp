package com.virtualapppubg.client.hook.patchs.pm;

import android.content.ComponentName;
import android.content.Intent;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.e;
import java.lang.reflect.Method;

public class Hook_ActivitySupportsIntent extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "activitySupportsIntent";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ComponentName componentName = (ComponentName) objArr[0];
        Intent intent = (Intent) objArr[1];
        String str = (String) objArr[2];
        e eVar = e.d;
        eVar.getClass();
        try {
            return Boolean.valueOf(eVar.b().activitySupportsIntent(componentName, intent, str));
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
