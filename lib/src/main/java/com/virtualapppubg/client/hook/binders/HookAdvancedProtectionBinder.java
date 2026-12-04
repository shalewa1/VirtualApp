package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.Log;
import com.virtualapppubg.client.hook.base.HookBinder;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class HookAdvancedProtectionBinder extends HookBinder<IInterface> {
    public static final String SERVICE_NAME = "advanced_protection";
    private IInterface mProxy;

    public static class AdvancedProtectionHandler implements InvocationHandler {
        private final IInterface mBase;

        public AdvancedProtectionHandler(IInterface iInterface) {
            this.mBase = iInterface;
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
            String name = method.getName();
            Log.e("VIRTUALAPPPUBG_ACC", "HookAdvancedProtectionBinder.invoke: " + name);
            if ("isAdvancedProtectionEnabled".equals(name) || name.contains("ProtectionEnabled")) {
                return Boolean.FALSE;
            }
            try {
                return method.invoke(this.mBase, objArr);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (!(cause instanceof SecurityException)) {
                    if (cause != null) {
                        throw cause;
                    }
                    throw e;
                }
                Class<?> returnType = method.getReturnType();
                if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                    return Boolean.FALSE;
                }
                return (returnType == Integer.TYPE || returnType == Integer.class) ? 0 : null;
            } catch (Throwable th) {
                if (!(th instanceof SecurityException)) {
                    throw th;
                }
                Class<?> returnType2 = method.getReturnType();
                if (returnType2 == Boolean.TYPE || returnType2 == Boolean.class) {
                    return Boolean.FALSE;
                }
                return null;
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IInterface mo0createInterface(IBinder iBinder) {
        if (iBinder == null) {
            return null;
        }
        try {
            IInterface iInterface = (IInterface) Class.forName("android.security.advancedprotection.IAdvancedProtectionService$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinder);
            if (iInterface != null) {
                this.mProxy = (IInterface) Proxy.newProxyInstance(iInterface.getClass().getClassLoader(), iInterface.getClass().getInterfaces(), new AdvancedProtectionHandler(iInterface));
            }
            return iInterface;
        } catch (Throwable unused) {
            return null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder, com.virtualapppubg.internal.t2.a
    public IInterface getProxyObject() {
        IInterface iInterface = this.mProxy;
        return iInterface != null ? iInterface : super.getProxyObject();
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService(SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder, android.os.IBinder
    public boolean transact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
        if (i == 1) {
            if (parcel2 != null) {
                parcel2.writeNoException();
                parcel2.writeInt(0);
            }
            return true;
        }
        try {
            return super.transact(i, parcel, parcel2, i2);
        } catch (RemoteException e) {
            throw e;
        } catch (Throwable th) {
            if (!(th instanceof SecurityException)) {
                throw new RemoteException(th.getMessage());
            }
            if (parcel2 != null) {
                parcel2.writeNoException();
                parcel2.writeInt(0);
            }
            return true;
        }
    }
}
