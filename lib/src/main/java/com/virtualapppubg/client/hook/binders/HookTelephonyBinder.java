package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.ServiceManager;
import com.android.internal.telephony.ITelephony;
import com.virtualapppubg.client.hook.base.HookBinder;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

public class HookTelephonyBinder extends HookBinder<ITelephony> {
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
        if (lowerCase.contains("networktype")) {
            return 13;
        }
        if (lowerCase.equals("getdatastate")) {
            return 2;
        }
        if (lowerCase.equals("getsimstate") || lowerCase.equals("getsimstateforslotindex")) {
            return 5;
        }
        if (lowerCase.contains("isdata") || lowerCase.contains("enabled")) {
            return Boolean.TRUE;
        }
        if (returnType == Boolean.TYPE || returnType == Boolean.class) {
            return Boolean.TRUE;
        }
        if (returnType == Integer.TYPE || returnType == Integer.class) {
            return 1;
        }
        if (returnType == Long.TYPE || returnType == Long.class) {
            return 1L;
        }
        if (returnType == int[].class) {
            return new int[]{1};
        }
        if (returnType != String.class) {
            if (returnType == List.class) {
                return Collections.emptyList();
            }
            return null;
        }
        if (lowerCase.contains("simoperator") || lowerCase.contains("networkoperator")) {
            return "310260";
        }
        return lowerCase.contains("countryiso") ? "us" : "";
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("phone");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public ITelephony mo0createInterface(IBinder iBinder) {
        return ITelephony.Stub.asInterface(iBinder);
    }
}
