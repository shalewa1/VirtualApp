package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.internal.z2.b;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class HookDevicePolicyBinder extends HookBinder<IInterface> {
    public static final String SERVICE_NAME = "device_policy";
    private static final String TAG = "HookDevicePolicyBinder";
    private IInterface mProxy;

    public static class DevicePolicyHandler implements InvocationHandler {
        private final IInterface mBase;

        public DevicePolicyHandler(IInterface iInterface) {
            this.mBase = iInterface;
        }

        private Object getDefaultReturnValue(Class<?> cls) {
            if (cls == Void.TYPE) {
                return null;
            }
            if (cls == Boolean.TYPE || cls == Boolean.class) {
                return Boolean.FALSE;
            }
            if (cls == Integer.TYPE || cls == Integer.class) {
                return 0;
            }
            if (cls == Long.TYPE || cls == Long.class) {
                return 0L;
            }
            if (cls == Double.TYPE || cls == Double.class) {
                return Double.valueOf(0.0d);
            }
            if (cls == Float.TYPE || cls == Float.class) {
                return Float.valueOf(0.0f);
            }
            return null;
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
            String name = method.getName();
            if ("getDeviceOwnerComponent".equals(name) || "getDeviceOwnerComponentOnAnyUser".equals(name) || "getDeviceOwnerName".equals(name) || "getProfileOwnerName".equals(name) || "getProfileOwnerNameAsUser".equals(name)) {
                return null;
            }
            if ("notifyPendingSystemUpdate".equals(name)) {
                return 0;
            }
            if ("setPasswordQuality".equals(name) || "getFactoryResetProtectionPolicy".equals(name)) {
                return null;
            }
            if ("isDeviceProvisioned".equals(name)) {
                return Boolean.TRUE;
            }
            if ("getStorageEncryptionStatus".equals(name) && objArr != null && objArr.length > 0 && (objArr[0] instanceof String)) {
                objArr[0] = VirtualCore.getCore().getHostPkg();
            }
            if (objArr != null) {
                for (int i = 0; i < objArr.length; i++) {
                    Object obj2 = objArr[i];
                    if (obj2 instanceof String) {
                        if (VirtualCore.getCore().isAppInstalled((String) obj2)) {
                            objArr[i] = VirtualCore.getCore().getHostPkg();
                        }
                    }
                }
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
                return getDefaultReturnValue(method.getReturnType());
            } catch (Throwable th) {
                if (!(th instanceof SecurityException)) {
                    throw th;
                }
                return getDefaultReturnValue(method.getReturnType());
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IInterface mo0createInterface(IBinder iBinder) {
        if (iBinder == null) {
            return null;
        }
        try {
            IInterface iInterface = (IInterface) new b((Class) Class.forName("android.app.admin.IDevicePolicyManager$Stub")).b("asInterface", iBinder).a;
            if (iInterface != null) {
                this.mProxy = (IInterface) Proxy.newProxyInstance(iInterface.getClass().getClassLoader(), iInterface.getClass().getInterfaces(), new DevicePolicyHandler(iInterface));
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
}
