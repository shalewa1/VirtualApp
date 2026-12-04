package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class HookBiometricBinder extends HookBinder<IInterface> {
    private static final int BIOMETRIC_ERROR_HW_UNAVAILABLE = 1;
    private static final String TAG = "HookBiometricBinder";
    private IInterface mProxy;
    private final String mServiceName;
    private final String mStubClassName;

    public static class BiometricHandler implements InvocationHandler {
        private final IInterface mBase;

        public BiometricHandler(IInterface iInterface) {
            this.mBase = iInterface;
        }

        private void notifyReceiverError(Object obj, int i) {
            if (obj == null) {
                return;
            }
            try {
                Method[] methods = obj.getClass().getMethods();
                int length = methods.length;
                for (int i2 = 0; i2 < length; i2 += HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE) {
                    Method method = methods[i2];
                    if (method.getName().toLowerCase().contains("error")) {
                        Class<?>[] parameterTypes = method.getParameterTypes();
                        Object[] objArr = new Object[parameterTypes.length];
                        for (int i3 = 0; i3 < parameterTypes.length; i3 += HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE) {
                            Class<?> cls = parameterTypes[i3];
                            if (cls == Integer.TYPE || cls == Integer.class) {
                                objArr[i3] = Integer.valueOf(i);
                            } else if (cls == CharSequence.class || cls == String.class) {
                                objArr[i3] = "Biometric unavailable";
                            } else {
                                objArr[i3] = null;
                            }
                        }
                        method.invoke(obj, objArr);
                        return;
                    }
                }
            } catch (Throwable unused) {
            }
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
            String name = method.getName();
            if (objArr != null) {
                String hostPkg = VirtualCore.getCore().getHostPkg();
                for (int i = 0; i < objArr.length; i += HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE) {
                    Object obj2 = objArr[i];
                    if (obj2 instanceof String) {
                        String str = (String) obj2;
                        if ("com.google.android.gms".equals(str) || "com.android.vending".equals(str) || (VirtualCore.getCore().isAppInstalled(str) && !hostPkg.equals(str))) {
                            objArr[i] = hostPkg;
                        }
                    }
                }
                a.J(objArr);
            }
            if ("canAuthenticate".equals(name) || name.contains("canAuthenticate")) {
                return Integer.valueOf(HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE);
            }
            if ("hasEnrolledBiometrics".equals(name) || "hasEnrolledFingerprints".equals(name) || "isHardwareDetected".equals(name) || name.contains("hasEnrolled") || name.contains("isHardwareDetected")) {
                return Boolean.FALSE;
            }
            if ("authenticate".equals(name) || name.startsWith("authenticate")) {
                if (objArr != null) {
                    int length = objArr.length;
                    for (int i2 = 0; i2 < length; i2 += HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE) {
                        Object obj3 = objArr[i2];
                        if (obj3 != null && (obj3.getClass().getName().contains("Receiver") || obj3.getClass().getName().contains("Callback"))) {
                            notifyReceiverError(obj3, HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE);
                        }
                    }
                }
                Class<?> returnType = method.getReturnType();
                if (returnType == Long.TYPE || returnType == Long.class) {
                    return 0L;
                }
                if (returnType == Integer.TYPE || returnType == Integer.class) {
                    return Integer.valueOf(HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE);
                }
                return null;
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
                Class<?> returnType2 = method.getReturnType();
                if (returnType2 == Boolean.TYPE || returnType2 == Boolean.class) {
                    return Boolean.FALSE;
                }
                if (returnType2 == Integer.TYPE || returnType2 == Integer.class) {
                    return Integer.valueOf(HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE);
                }
                return (returnType2 == Long.TYPE || returnType2 == Long.class) ? 0L : null;
            } catch (Throwable th) {
                if (!(th instanceof SecurityException)) {
                    throw th;
                }
                Class<?> returnType3 = method.getReturnType();
                if (returnType3 == Boolean.TYPE || returnType3 == Boolean.class) {
                    return Boolean.FALSE;
                }
                if (returnType3 == Integer.TYPE || returnType3 == Integer.class) {
                    return Integer.valueOf(HookBiometricBinder.BIOMETRIC_ERROR_HW_UNAVAILABLE);
                }
                return (returnType3 == Long.TYPE || returnType3 == Long.class) ? 0L : null;
            }
        }
    }

    public HookBiometricBinder(String str, String str2) {
        this.mServiceName = str;
        this.mStubClassName = str2;
        bind();
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IInterface mo0createInterface(IBinder iBinder) {
        String str;
        if (iBinder != null && (str = this.mStubClassName) != null) {
            try {
                IInterface iInterface = (IInterface) Class.forName(str).getMethod("asInterface", IBinder.class).invoke(null, iBinder);
                if (iInterface != null) {
                    this.mProxy = (IInterface) Proxy.newProxyInstance(iInterface.getClass().getClassLoader(), iInterface.getClass().getInterfaces(), new BiometricHandler(iInterface));
                }
                return iInterface;
            } catch (Throwable unused) {
            }
        }
        return null;
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder, com.virtualapppubg.internal.t2.a
    public IInterface getProxyObject() {
        IInterface iInterface = this.mProxy;
        return iInterface != null ? iInterface : super.getProxyObject();
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        String str = this.mServiceName;
        if (str == null) {
            return null;
        }
        return ServiceManager.getService(str);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder, android.os.IBinder
    public boolean transact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
        int iDataPosition;
        try {
            boolean zTransact = super.transact(i, parcel, parcel2, i2);
            if (parcel2 != null && (iDataPosition = parcel2.dataPosition()) >= 4) {
                parcel2.setDataPosition(0);
                if (parcel2.readInt() < 0) {
                    parcel2.setDataPosition(0);
                    parcel2.writeNoException();
                    parcel2.writeInt(BIOMETRIC_ERROR_HW_UNAVAILABLE);
                } else {
                    parcel2.setDataPosition(iDataPosition);
                }
            }
            return zTransact;
        } catch (RemoteException e) {
            throw e;
        } catch (Throwable th) {
            if (!(th instanceof SecurityException)) {
                throw new RemoteException(th.getMessage());
            }
            if (parcel2 != null) {
                try {
                    parcel2.setDataPosition(0);
                    parcel2.writeNoException();
                    parcel2.writeInt(BIOMETRIC_ERROR_HW_UNAVAILABLE);
                } catch (Throwable unused) {
                }
            }
            return true;
        }
    }
}
