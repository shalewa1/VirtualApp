package com.virtualapppubg.client.hook.patchs.crossprofile;

import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.internal.t2.b;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Map;

public class CrossProfileAppsPatch implements b {
    private static final String SERVICE = "crossprofileapps";
    private static final String TAG = "CrossProfileAppsPatch";
    private static CrossProfileAppsPatch sInstance;

    
    public static Object fallback(Method method) {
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
        if (returnType != Void.TYPE && returnType.isAssignableFrom(ArrayList.class)) {
            return new ArrayList();
        }
        return null;
    }

    public static CrossProfileAppsPatch getDefault() {
        if (sInstance == null) {
            synchronized (CrossProfileAppsPatch.class) {
                try {
                    if (sInstance == null) {
                        sInstance = new CrossProfileAppsPatch();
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
        if (Build.VERSION.SDK_INT < 28) {
            return;
        }
        try {
            final IBinder service = ServiceManager.getService(SERVICE);
            if (service == null || (objInvoke = Class.forName("android.content.pm.ICrossProfileApps$Stub").getMethod("asInterface", IBinder.class).invoke(null, service)) == null) {
                return;
            }
            Class<?> cls = Class.forName("android.content.pm.ICrossProfileApps");
            final Object objNewProxyInstance = Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls, IInterface.class}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.crossprofile.CrossProfileAppsPatch.1
                @Override // java.lang.reflect.InvocationHandler
                public Object invoke(Object obj, Method method, Object[] objArr) {
                    String name = method.getName();
                    if ("asBinder".equals(name)) {
                        return service;
                    }
                    if ("getTargetUserProfiles".equals(name) || "canInteractAcrossProfiles".equals(name) || "canRequestInteractAcrossProfiles".equals(name) || "canConfigureInteractAcrossProfiles".equals(name) || "isProfile".equals(name)) {
                        return CrossProfileAppsPatch.fallback(method);
                    }
                    try {
                        return method.invoke(objInvoke, objArr);
                    } catch (InvocationTargetException e) {
                        if (e.getCause() != null) {
                            e.getCause();
                        }
                        return CrossProfileAppsPatch.fallback(method);
                    } catch (Throwable unused) {
                        return CrossProfileAppsPatch.fallback(method);
                    }
                }
            });
            IBinder iBinder = (IBinder) Proxy.newProxyInstance(service.getClass().getClassLoader(), new Class[]{IBinder.class}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.crossprofile.CrossProfileAppsPatch.2
                @Override // java.lang.reflect.InvocationHandler
                public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                    if ("queryLocalInterface".equals(method.getName())) {
                        return objNewProxyInstance;
                    }
                    try {
                        return method.invoke(service, objArr);
                    } catch (InvocationTargetException e) {
                        if (e.getCause() != null) {
                            throw e.getCause();
                        }
                        throw e;
                    }
                }
            });
            Field declaredField = ServiceManager.class.getDeclaredField("sCache");
            declaredField.setAccessible(true);
            Map map = (Map) declaredField.get(null);
            if (map != null) {
                map.put(SERVICE, iBinder);
            }
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return false;
    }
}
