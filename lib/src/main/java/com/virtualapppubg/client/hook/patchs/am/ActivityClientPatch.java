package com.virtualapppubg.client.hook.patchs.am;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;
import android.util.Log;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.env.HackServiceConnection;
import com.virtualapppubg.internal.t2.b;
import com.virtualapppubg.internal.u2.a;
import com.virtualapppubg.internal.u2.c;
import com.virtualapppubg.internal.w2.h;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Map;

public class ActivityClientPatch implements b {
    private static final String TAG = "ActivityClientPatch";
    private static ActivityClientPatch sInstance;
    private IBinder mOriginalBinder;
    private Object mOriginalController;
    private Object mProxy;

    /** Replaces every IActivityClientController reference held by android.app.ActivityClient (API 31+). */
    private void applyToActivityClient(Object obj) {
        try {
            Class<?> activityClient = Class.forName("android.app.ActivityClient");
            Method getInstance = activityClient.getDeclaredMethod("getInstance");
            getInstance.setAccessible(true);
            Object instance = getInstance.invoke(null);
            if (instance == null) {
                return;
            }
            Class<?> controllerClass = Class.forName("android.app.IActivityClientController");
            Class<?> singletonClass = Class.forName("android.util.Singleton");
            Field singletonInstance = singletonClass.getDeclaredField("mInstance");
            singletonInstance.setAccessible(true);
            for (Field field : activityClient.getDeclaredFields()) {
                field.setAccessible(true);
                try {
                    String name = field.getName();
                    if ("fgInstance".equals(name) || "sInstance".equals(name)) {
                        continue;
                    }
                    Object owner = Modifier.isStatic(field.getModifiers()) ? null : instance;
                    Object value = field.get(owner);
                    Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: field " + name + " val=" + value);
                    if (value == null) {
                        continue;
                    }
                    if (singletonClass.isInstance(value)) {
                        try {
                            try {
                                Method get = value.getClass().getMethod("get");
                                get.setAccessible(true);
                                get.invoke(value);
                            } catch (Throwable unused) {
                            }
                            singletonInstance.set(value, obj);
                            try {
                                Field knownInstance = value.getClass().getDeclaredField("mKnownInstance");
                                knownInstance.setAccessible(true);
                                knownInstance.set(value, obj);
                            } catch (Throwable unused2) {
                            }
                            Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: replaced Singleton in field " + name);
                        } catch (Throwable th) {
                            Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: error on field " + field.getName(), th);
                        }
                    } else if (controllerClass.isInstance(value)) {
                        field.set(owner, obj);
                        Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: replaced controller field " + name);
                    }
                } catch (Throwable unused3) {
                }
            }
            try {
                Method setController = activityClient.getDeclaredMethod("setActivityClientController", controllerClass);
                setController.setAccessible(true);
                setController.invoke(null, obj);
            } catch (Throwable unused4) {
            }
            try {
                Method setController2 = activityClient.getDeclaredMethod("setActivityClientController", controllerClass);
                setController2.setAccessible(true);
                setController2.invoke(instance, obj);
            } catch (Throwable unused5) {
            }
        } catch (Throwable th4) {
            Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch.applyToActivityClient EXCEPTION", th4);
        }
    }

    public static ActivityClientPatch getDefault() {
        if (sInstance == null) {
            synchronized (ActivityClientPatch.class) {
                try {
                    if (sInstance == null) {
                        sInstance = new ActivityClientPatch();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return sInstance;
    }

    public Object getProxy() {
        return this.mProxy;
    }

    /** True when the caller lookup must fall back (no info, or it names the host/system). */
    private static boolean needsCallerFallback(ActivityInfo activityInfo) {
        return activityInfo == null || (activityInfo.packageName != null && h.t(activityInfo.packageName));
    }

    private static boolean isGuestPackage(String str) {
        return str != null && !h.t(str);
    }

    /** Calling-activity info of {@code token}: the stack record, then its V.Extra.Caller extra, then the top caller. */
    private static ActivityInfo resolveCaller(c vam, IBinder token) {
        ActivityInfo info = vam.e(token);
        if (needsCallerFallback(info)) {
            a record = vam.d(token);
            if (record != null && record.b != null) {
                info = (ActivityInfo) record.b.getParcelableExtra("V.Extra.Caller");
            }
        }
        if (needsCallerFallback(info)) {
            try {
                info = vam.e(null);
            } catch (Throwable unused) {
            }
        }
        return info;
    }

    /** Activity info of {@code token} (own record first, then the stack record). */
    private static ActivityInfo resolveTokenActivity(c vam, IBinder token) {
        ActivityInfo info = vam.c(token);
        if (info == null) {
            a record = vam.d(token);
            if (record != null) {
                info = record.a;
            }
        }
        return info;
    }

    private static Object defaultValue(Method method) {
        Class<?> returnType = method.getReturnType();
        if (returnType == Boolean.TYPE) {
            return Boolean.FALSE;
        }
        if (returnType == Integer.TYPE) {
            return 0;
        }
        if (returnType == Long.TYPE) {
            return 0L;
        }
        return null;
    }

    /**
     * bytecode: the original controller is taken from ServiceManager, ActivityClient or its
     * INTERFACE_SINGLETON; the proxy is published through ServiceManager.sCache and every
     * ActivityClient field.
     */
    @Override // com.virtualapppubg.internal.t2.b
    public void inject() {
        Log.e("VIRTUALAPPPUBG_ACC", "=== ActivityClientPatch.inject START sdk=" + Build.VERSION.SDK_INT + " ===");
        if (Build.VERSION.SDK_INT < 31) {
            return;
        }
        if (this.mProxy != null && this.mOriginalController != null) {
            Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: reusing existing proxy and re-applying fields");
            applyToActivityClient(this.mProxy);
            return;
        }
        try {
            Class<?> activityClientClass = Class.forName("android.app.ActivityClient");
            Method getInstance = activityClientClass.getDeclaredMethod("getInstance", new Class[0]);
            getInstance.setAccessible(true);
            Object activityClient = getInstance.invoke(null, new Object[0]);
            Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: activityClient=" + activityClient);
            if (activityClient == null) {
                return;
            }
            Class<?> controllerClass = Class.forName("android.app.IActivityClientController");
            if (this.mOriginalController == null) {
                IBinder serviceBinder = null;
                Object controller = null;
                try {
                    serviceBinder = (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "activity_client");
                    if (serviceBinder == null || Proxy.isProxyClass(serviceBinder.getClass())) {
                        serviceBinder = null;
                    } else {
                        try {
                            controller = Class.forName("android.app.IActivityClientController$Stub").getMethod("asInterface", IBinder.class).invoke(null, serviceBinder);
                        } catch (Throwable unused) {
                            controller = null;
                        }
                    }
                } catch (Throwable unused2) {
                    serviceBinder = null;
                    controller = null;
                }
                if (controller == null) {
                    try {
                        Method getController = activityClientClass.getDeclaredMethod("getActivityClientController", new Class[0]);
                        getController.setAccessible(true);
                        Object candidate = getController.invoke(activityClient, new Object[0]);
                        if (candidate != null && !Proxy.isProxyClass(candidate.getClass())) {
                            controller = candidate;
                        }
                    } catch (Throwable unused3) {
                    }
                }
                if (controller == null) {
                    try {
                        Field singletonField = activityClientClass.getDeclaredField("INTERFACE_SINGLETON");
                        singletonField.setAccessible(true);
                        Object singleton = singletonField.get(null);
                        if (singleton != null) {
                            Method get = singleton.getClass().getMethod("get", new Class[0]);
                            get.setAccessible(true);
                            Object candidate2 = get.invoke(singleton, new Object[0]);
                            if (candidate2 != null && !Proxy.isProxyClass(candidate2.getClass())) {
                                controller = candidate2;
                            }
                        }
                    } catch (Throwable unused4) {
                    }
                }
                if (controller != null && !Proxy.isProxyClass(controller.getClass())) {
                    this.mOriginalController = controller;
                }
                if (serviceBinder != null) {
                    this.mOriginalBinder = serviceBinder;
                } else if (this.mOriginalController instanceof IInterface) {
                    this.mOriginalBinder = ((IInterface) this.mOriginalController).asBinder();
                }
            }
            final Object original = this.mOriginalController;
            final IBinder originalBinder = this.mOriginalBinder;
            final Object proxy = Proxy.newProxyInstance(controllerClass.getClassLoader(), new Class[]{controllerClass}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.am.ActivityClientPatch.1
                @Override // java.lang.reflect.InvocationHandler
                public Object invoke(Object obj, Method method, Object[] objArr) {
                    String name = method.getName();
                    Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch.invoke: " + name);
                    try {
                        boolean hasToken = objArr != null && objArr.length > 0 && (objArr[0] instanceof IBinder);
                        if ("startActivityIntentSender".equals(name)) {
                            try {
                                String current = VClientImpl.getClient().geCurrentPackage();
                                if (isGuestPackage(current)) {
                                    c.c.o(current);
                                    if (objArr != null) {
                                        Class<?>[] parameterTypes = method.getParameterTypes();
                                        int index = -1;
                                        for (int i = 0; i < parameterTypes.length; i++) {
                                            if (parameterTypes[i] == Intent.class) {
                                                index = i;
                                                break;
                                            }
                                        }
                                        if (index != -1 && index < objArr.length) {
                                            Intent fillIn = (Intent) objArr[index];
                                            if (fillIn == null) {
                                                fillIn = new Intent();
                                                objArr[index] = fillIn;
                                            }
                                            fillIn.putExtra("V.Extra.Caller", com.virtualapppubg.internal.z2.a.x(current));
                                            Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: injected caller=" + current + " into fillInIndex=" + index);
                                        }
                                    }
                                }
                            } catch (Throwable unused) {
                            }
                        } else if ("finishActivity".equals(name) && hasToken) {
                            IBinder token = (IBinder) objArr[0];
                            try {
                                c.c.h().onActivityDestroyed(token);
                            } catch (Throwable unused2) {
                            }
                        } else if ("activityResumed".equals(name) && hasToken) {
                            IBinder token2 = (IBinder) objArr[0];
                            try {
                                c.c.h().onActivityResumed(token2);
                            } catch (RemoteException unused3) {
                            }
                        } else if ("activityDestroyed".equals(name) && hasToken) {
                            IBinder token3 = (IBinder) objArr[0];
                            c vam = c.c;
                            vam.b.remove(token3);
                            try {
                                vam.h().onActivityDestroyed(token3);
                            } catch (RemoteException unused4) {
                            }
                        } else if ("getCallingPackage".equals(name) && hasToken) {
                            IBinder token4 = (IBinder) objArr[0];
                            ActivityInfo caller = resolveCaller(c.c, token4);
                            if (caller != null && isGuestPackage(caller.packageName)) {
                                Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch.getCallingPackage: token=" + token4 + " returning pkg=" + caller.packageName);
                                return caller.packageName;
                            }
                            String last = HackServiceConnection.getLastGamePkg();
                            if (isGuestPackage(last)) {
                                Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch.getCallingPackage: fallback to lastPkg=" + last);
                                return last;
                            }
                            String current2 = VClientImpl.getClient().geCurrentPackage();
                            if (isGuestPackage(current2)) {
                                Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch.getCallingPackage: fallback to curPkg=" + current2);
                                return current2;
                            }
                        } else if ("getCallingActivity".equals(name) && hasToken) {
                            IBinder token5 = (IBinder) objArr[0];
                            ActivityInfo caller2 = resolveCaller(c.c, token5);
                            if (caller2 != null && isGuestPackage(caller2.packageName)) {
                                String className = caller2.name;
                                if (className == null || className.isEmpty()) {
                                    try {
                                        Intent launchIntent = VirtualCore.getCore().getLaunchIntent(caller2.packageName);
                                        if (launchIntent != null && launchIntent.getComponent() != null) {
                                            className = launchIntent.getComponent().getClassName();
                                        }
                                    } catch (Throwable unused5) {
                                    }
                                }
                                if (className == null || className.isEmpty()) {
                                    className = caller2.packageName + ".MainActivity";
                                }
                                Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch.getCallingActivity: token=" + token5 + " returning " + caller2.packageName + "/" + className);
                                return new ComponentName(caller2.packageName, className);
                            }
                            String last2 = HackServiceConnection.getLastGamePkg();
                            if (isGuestPackage(last2)) {
                                return new ComponentName(last2, last2.concat(".MainActivity"));
                            }
                            String current3 = VClientImpl.getClient().geCurrentPackage();
                            if (isGuestPackage(current3)) {
                                return new ComponentName(current3, current3.concat(".MainActivity"));
                            }
                        } else if ("getPackageForToken".equals(name) && hasToken) {
                            ActivityInfo info = resolveTokenActivity(c.c, (IBinder) objArr[0]);
                            if (info != null && info.packageName != null) {
                                return info.packageName;
                            }
                        } else if ("getActivityClassForToken".equals(name) && hasToken) {
                            ActivityInfo info2 = resolveTokenActivity(c.c, (IBinder) objArr[0]);
                            if (info2 != null && info2.packageName != null) {
                                return new ComponentName(info2.packageName, info2.name != null ? info2.name : "");
                            }
                        }
                    } catch (Throwable th) {
                        Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch exception handling " + name, th);
                    }
                    try {
                        if (original != null) {
                            return method.invoke(original, objArr);
                        }
                        return defaultValue(method);
                    } catch (Throwable unused6) {
                        return defaultValue(method);
                    }
                }
            });
            this.mProxy = proxy;
            try {
                IBinder binderProxy = (IBinder) Proxy.newProxyInstance(controllerClass.getClassLoader(), new Class[]{IBinder.class}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.am.ActivityClientPatch.2
                    @Override // java.lang.reflect.InvocationHandler
                    public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                        if ("queryLocalInterface".equals(method.getName())) {
                            return proxy;
                        }
                        if (originalBinder == null) {
                            return null;
                        }
                        try {
                            return method.invoke(originalBinder, objArr);
                        } catch (InvocationTargetException e) {
                            if (e.getCause() != null) {
                                throw e.getCause();
                            }
                            throw e;
                        }
                    }
                });
                Field cacheField = Class.forName("android.os.ServiceManager").getDeclaredField("sCache");
                cacheField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, IBinder> cache = (Map<String, IBinder>) cacheField.get(null);
                if (cache != null) {
                    cache.put("activity_client", binderProxy);
                    Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: hooked ServiceManager.sCache for activity_client");
                }
            } catch (Throwable th) {
                Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch: failed hooking sCache", th);
            }
            applyToActivityClient(proxy);
        } catch (Throwable th2) {
            Log.e("VIRTUALAPPPUBG_ACC", "ActivityClientPatch.inject EXCEPTION", th2);
        }
    }

    @Override // com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        if (Build.VERSION.SDK_INT < 31) {
            return false;
        }
        try {
            Class<?> cls = Class.forName("android.app.ActivityClient");
            Method declaredMethod = cls.getDeclaredMethod("getInstance", new Class[0]);
            declaredMethod.setAccessible(true);
            Object objInvoke = declaredMethod.invoke(null, new Object[0]);
            if (objInvoke == null) {
                return false;
            }
            Method declaredMethod2 = cls.getDeclaredMethod("getActivityClientController", new Class[0]);
            declaredMethod2.setAccessible(true);
            Object objInvoke2 = declaredMethod2.invoke(objInvoke, new Object[0]);
            return (objInvoke2 == null || Proxy.isProxyClass(objInvoke2.getClass())) ? false : true;
        } catch (Throwable unused) {
            return false;
        }
    }
}
