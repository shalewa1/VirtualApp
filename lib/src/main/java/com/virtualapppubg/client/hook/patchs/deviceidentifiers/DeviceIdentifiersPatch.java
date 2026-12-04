package com.virtualapppubg.client.hook.patchs.deviceidentifiers;

import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.t2.b;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;

public class DeviceIdentifiersPatch implements b {
    private static final String SERVICE_NAME = "device_identifiers";
    private static final String TAG = "DeviceIdentifiersPatch";
    private static DeviceIdentifiersPatch sInstance;

    public static DeviceIdentifiersPatch getDefault() {
        if (sInstance == null) {
            synchronized (DeviceIdentifiersPatch.class) {
                try {
                    if (sInstance == null) {
                        sInstance = new DeviceIdentifiersPatch();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return sInstance;
    }

    @Override // com.virtualapppubg.internal.t2.b
    public void inject() {
        final Object objInvoke;
        if (Build.VERSION.SDK_INT < 29) {
            return;
        }
        try {
            final IBinder service = ServiceManager.getService(SERVICE_NAME);
            if (service == null || (objInvoke = Class.forName("android.os.IDeviceIdentifiersPolicyService$Stub").getMethod("asInterface", IBinder.class).invoke(null, service)) == null) {
                return;
            }
            Class<?> cls = Class.forName("android.os.IDeviceIdentifiersPolicyService");
            final Object objNewProxyInstance = Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls, IInterface.class}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.deviceidentifiers.DeviceIdentifiersPatch.1
                @Override // java.lang.reflect.InvocationHandler
                public Object invoke(Object obj, Method method, Object[] objArr) {
                    String name = method.getName();
                    if ("getSerialForPackage".equals(name) || "getSerial".equals(name)) {
                        return "unknown";
                    }
                    if (objArr != null) {
                        String hostPkg = VirtualCore.getCore().getHostPkg();
                        for (int i = 0; i < objArr.length; i++) {
                            Object obj2 = objArr[i];
                            if (obj2 instanceof String) {
                                String str = (String) obj2;
                                if (VirtualCore.getCore().isAppInstalled(str) && !hostPkg.equals(str)) {
                                    objArr[i] = hostPkg;
                                }
                            }
                        }
                    }
                    try {
                        return method.invoke(objInvoke, objArr);
                    } catch (Throwable th) {
                        if (!(th instanceof InvocationTargetException)) {
                            return null;
                        }
                        th.getCause();
                        return null;
                    }
                }
            });
            Field declaredField = ServiceManager.class.getDeclaredField("sCache");
            declaredField.setAccessible(true);
            Map map = (Map) declaredField.get(null);
            IBinder iBinder = (IBinder) Proxy.newProxyInstance(IBinder.class.getClassLoader(), new Class[]{IBinder.class}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.deviceidentifiers.DeviceIdentifiersPatch.2
                @Override // java.lang.reflect.InvocationHandler
                public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                    return "queryLocalInterface".equals(method.getName()) ? objNewProxyInstance : method.invoke(service, objArr);
                }
            });
            if (map != null) {
                map.put(SERVICE_NAME, iBinder);
            }
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return false;
    }
}
