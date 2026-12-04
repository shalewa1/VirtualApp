package com.virtualapppubg.internal.o2;

import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookBinder;
import java.lang.reflect.Method;

public final class a extends HookBinder {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public final IInterface mo0createInterface(IBinder iBinder) {
        try {
            return (IInterface) Class.forName("android.app.ILocaleManager$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinder);
        } catch (Throwable unused) {
            return null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public final Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        if (objArr != null && objArr.length > 0 && (objArr[0] instanceof String)) {
            objArr[0] = VirtualCore.getCore().getHostPkg();
        }
        return super.onInvoke(obj, method, objArr);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public final IBinder queryBaseBinder() {
        return ServiceManager.getService("locale");
    }
}
