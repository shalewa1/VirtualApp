package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.ServiceManager;
import com.android.internal.telephony.ISub;
import com.virtualapppubg.client.hook.base.HookBinder;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

public class HookSubBinder extends HookBinder<ISub> {
    public static final String SERVICE_NAME = "isub";

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        try {
            Object objOnInvoke = super.onInvoke(obj, method, objArr);
            if (objOnInvoke != null) {
                return objOnInvoke;
            }
        } catch (Throwable unused) {
        }
        String lowerCase = method.getName().toLowerCase();
        Class<?> returnType = method.getReturnType();
        if (returnType == Integer.TYPE || returnType == Integer.class) {
            return lowerCase.contains("slotindex") ? 0 : 1;
        }
        if (returnType == int[].class) {
            return new int[]{1};
        }
        if (returnType == Boolean.TYPE || returnType == Boolean.class) {
            return Boolean.TRUE;
        }
        if (returnType == Long.TYPE || returnType == Long.class) {
            return 1L;
        }
        if (returnType == String.class) {
            return "";
        }
        if (returnType == List.class) {
            return Collections.emptyList();
        }
        return null;
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService(SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public ISub mo0createInterface(IBinder iBinder) {
        return ISub.Stub.asInterface(iBinder);
    }
}
