package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.ServiceManager;
import com.android.internal.telephony.ITelephonyRegistry;
import com.virtualapppubg.client.hook.base.HookBinder;
import java.lang.reflect.Method;

public class HookITelephonyRegistryBinder extends HookBinder<ITelephonyRegistry> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        try {
            return super.onInvoke(obj, method, objArr);
        } catch (Throwable unused) {
            Class<?> returnType = method.getReturnType();
            if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == Integer.TYPE || returnType == Integer.class) {
                return 0;
            }
            return (returnType == Long.TYPE || returnType == Long.class) ? 0L : null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("telephony.registry");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public ITelephonyRegistry mo0createInterface(IBinder iBinder) {
        return ITelephonyRegistry.Stub.asInterface(iBinder);
    }
}
