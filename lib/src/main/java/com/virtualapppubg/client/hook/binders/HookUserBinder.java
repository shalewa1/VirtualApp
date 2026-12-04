package com.virtualapppubg.client.hook.binders;

import android.os.Bundle;
import android.os.IBinder;
import android.os.IUserManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

public class HookUserBinder extends HookBinder<IUserManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        try {
            return super.onInvoke(obj, method, objArr);
        } catch (Throwable th) {
            th = th;
            if ((th instanceof InvocationTargetException) && th.getCause() != null) {
                th = th.getCause();
            }
            if (!(th instanceof SecurityException)) {
                throw th;
            }
            Class<?> returnType = method.getReturnType();
            if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == Integer.TYPE || returnType == Integer.class) {
                return 0;
            }
            if (returnType == Long.TYPE || returnType == Long.class) {
                return 0L;
            }
            if (List.class.isAssignableFrom(returnType)) {
                return Collections.emptyList();
            }
            if (Bundle.class.isAssignableFrom(returnType)) {
                return new Bundle();
            }
            return null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        try {
            return ServiceManager.getService("user");
        } catch (Throwable unused) {
            return null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IUserManager mo0createInterface(IBinder iBinder) {
        return IUserManager.Stub.asInterface(iBinder);
    }
}
