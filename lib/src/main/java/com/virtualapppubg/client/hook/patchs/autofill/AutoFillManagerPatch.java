package com.virtualapppubg.client.hook.patchs.autofill;

import android.content.ComponentName;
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

public class AutoFillManagerPatch implements b {
    private static final String TAG = "AutoFillManagerPatch";
    private static AutoFillManagerPatch sInstance;

    public static AutoFillManagerPatch getDefault() {
        if (sInstance == null) {
            synchronized (AutoFillManagerPatch.class) {
                try {
                    if (sInstance == null) {
                        sInstance = new AutoFillManagerPatch();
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
        if (Build.VERSION.SDK_INT < 26) {
            return;
        }
        try {
            final IBinder service = ServiceManager.getService("autofill");
            if (service == null || (objInvoke = Class.forName("android.view.autofill.IAutoFillManager$Stub").getMethod("asInterface", IBinder.class).invoke(null, service)) == null) {
                return;
            }
            Class<?> cls = Class.forName("android.view.autofill.IAutoFillManager");
            final Object objNewProxyInstance = Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls, IInterface.class}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.autofill.AutoFillManagerPatch.1
                @Override // java.lang.reflect.InvocationHandler
                public Object invoke(Object obj, Method method, Object[] objArr) {
                    if ("startSession".equals(method.getName()) && objArr != null) {
                        for (int i = 0; i < objArr.length; i++) {
                            if (objArr[i] instanceof ComponentName) {
                                objArr[i] = new ComponentName(VirtualCore.getCore().getHostPkg(), "com.virtualapppubg.client.stub.StubActivity$C0");
                            }
                        }
                    }
                    try {
                        return method.invoke(objInvoke, objArr);
                    } catch (Throwable th) {
                        if ((th instanceof InvocationTargetException) && th.getCause() != null) {
                            th.getCause();
                        }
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
            });
            IBinder iBinder = (IBinder) Proxy.newProxyInstance(service.getClass().getClassLoader(), new Class[]{IBinder.class}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.autofill.AutoFillManagerPatch.2
                @Override // java.lang.reflect.InvocationHandler
                public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                    return "queryLocalInterface".equals(method.getName()) ? objNewProxyInstance : method.invoke(service, objArr);
                }
            });
            Field declaredField = ServiceManager.class.getDeclaredField("sCache");
            declaredField.setAccessible(true);
            Map map = (Map) declaredField.get(null);
            if (map != null) {
                map.put("autofill", iBinder);
            }
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return false;
    }
}
