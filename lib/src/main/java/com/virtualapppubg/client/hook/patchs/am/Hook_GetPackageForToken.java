package com.virtualapppubg.client.hook.patchs.am;

import android.os.IBinder;
import android.os.RemoteException;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.g;
import com.virtualapppubg.internal.u2.c;
import java.lang.reflect.Method;

public class Hook_GetPackageForToken extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getPackageForToken";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        IBinder iBinder = (IBinder) objArr[0];
        c cVar = c.c;
        cVar.getClass();
        try {
            String packageForToken = cVar.h().getPackageForToken(iBinder);
            return packageForToken != null ? packageForToken : super.onHook(obj, method, objArr);
        } catch (RemoteException e) {
            g.a(e);
            throw null;
        }
    }
}
