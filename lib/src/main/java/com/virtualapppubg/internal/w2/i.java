package com.virtualapppubg.internal.w2;

import android.app.ActivityThread;
import android.app.IApplicationThread;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.res.CompatibilityInfo;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import com.virtualapppubg.client.core.VirtualCore;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Real name: IApplicationThreadCompat. */

public abstract class i {
    public static IApplicationThread a(IBinder iBinder) {
        if (iBinder == null) {
            return null;
        }
        try {
            try {
                return (IApplicationThread) Class.forName("android.app.IApplicationThread$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinder);
            } catch (Throwable unused) {
                return (IApplicationThread) Class.forName("android.app.ApplicationThreadNative").getMethod("asInterface", IBinder.class).invoke(null, iBinder);
            }
        } catch (Throwable unused2) {
            return null;
        }
    }

    /** Argument for a scheduleBindService/scheduleCreateService parameter of type {@code cls}. */
    private static Object scheduleArg(Class<?> cls, IBinder token, Object primary, boolean rebind) {
        if (IBinder.class.isAssignableFrom(cls)) {
            return token;
        }
        if (primary != null && cls.isInstance(primary)) {
            return primary;
        }
        if (CompatibilityInfo.class.isAssignableFrom(cls)) {
            return CompatibilityInfo.DEFAULT_COMPATIBILITY_INFO;
        }
        if (Boolean.TYPE == cls || Boolean.class == cls) {
            return Boolean.valueOf(rebind);
        }
        if (Integer.TYPE == cls || Integer.class == cls) {
            return 0;
        }
        if (Long.TYPE == cls || Long.class == cls) {
            return 0L;
        }
        return null;
    }

    /**
     * Invokes every method called {@code name} (public first, then declared) with arguments built
     * by {@link #scheduleArg} until one succeeds.
     */
    private static boolean invokeByName(IApplicationThread thread, Method[] methods, String name, IBinder token, Object primary, boolean rebind, String tag, String via) {
        for (Method method : methods) {
            if (!name.equals(method.getName())) {
                continue;
            }
            Class<?>[] parameterTypes = method.getParameterTypes();
            method.setAccessible(true);
            Object[] args = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                args[i] = scheduleArg(parameterTypes[i], token, primary, rebind);
            }
            try {
                method.invoke(thread, args);
                Log.e("VIRTUALAPPPUBG_ACC", tag + ": SUCCESS via " + via + " " + method);
                return true;
            } catch (Throwable th) {
                Log.e("VIRTUALAPPPUBG_ACC", tag + ": invoke failed for " + via + " " + method, th);
            }
        }
        return false;
    }

    /** scheduleBindService on a (possibly OEM-modified) IApplicationThread. */
    public static void b(IApplicationThread iApplicationThread, IBinder iBinder, Intent intent, boolean z) {
        if (iApplicationThread == null) {
            Log.e("VIRTUALAPPPUBG_ACC", "IApplicationThreadCompat.scheduleBindService: appThread is null!");
            return;
        }
        Log.e("VIRTUALAPPPUBG_ACC", "IApplicationThreadCompat.scheduleBindService: token=" + iBinder + " intent=" + intent + " appThread=" + iApplicationThread.getClass().getName());
        try {
            Field declaredField = ActivityThread.class.getDeclaredField("mServices");
            declaredField.setAccessible(true);
            Map<?, ?> map = (Map<?, ?>) declaredField.get(VirtualCore.mainThread());
            Log.e("VIRTUALAPPPUBG_ACC", "IApplicationThreadCompat: mServices size=" + (map != null ? Integer.valueOf(map.size()) : "null"));
            if (map != null) {
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    Log.e("VIRTUALAPPPUBG_ACC", "mServices entry: key=" + entry.getKey() + " (equals token? " + entry.getKey().equals(iBinder) + ") service=" + (entry.getValue() != null ? entry.getValue().getClass().getName() : "null"));
                }
            }
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_ACC", "failed to read mServices", th);
        }
        try {
            if (invokeByName(iApplicationThread, iApplicationThread.getClass().getMethods(), "scheduleBindService", iBinder, intent, z, "IApplicationThreadCompat.scheduleBindService", "public method")) {
                return;
            }
            if (invokeByName(iApplicationThread, iApplicationThread.getClass().getDeclaredMethods(), "scheduleBindService", iBinder, intent, z, "IApplicationThreadCompat.scheduleBindService", "declared method")) {
                return;
            }
            try {
                iApplicationThread.scheduleBindService(iBinder, intent, z, 0);
                Log.e("VIRTUALAPPPUBG_ACC", "IApplicationThreadCompat.scheduleBindService: SUCCESS via direct call");
            } catch (Throwable th2) {
                Log.e("VIRTUALAPPPUBG_ACC", "IApplicationThreadCompat.scheduleBindService: direct call failed", th2);
            }
        } catch (Throwable th3) {
            Log.e("VIRTUALAPPPUBG_ACC", "IApplicationThreadCompat.scheduleBindService: general failure", th3);
        }
    }

    /** scheduleCreateService on a (possibly OEM-modified) IApplicationThread. */
    public static void c(IApplicationThread iApplicationThread, IBinder iBinder, ServiceInfo serviceInfo) {
        if (iApplicationThread == null) {
            Log.e("VIRTUALAPPPUBG_ACC", "scheduleCreateService: appThread is null!");
            return;
        }
        Log.e("VIRTUALAPPPUBG_ACC", "scheduleCreateService: token=" + iBinder + " info=" + (serviceInfo != null ? serviceInfo.name : "null"));
        try {
            if (invokeByName(iApplicationThread, iApplicationThread.getClass().getMethods(), "scheduleCreateService", iBinder, serviceInfo, false, "scheduleCreateService", "")) {
                return;
            }
            if (invokeByName(iApplicationThread, iApplicationThread.getClass().getDeclaredMethods(), "scheduleCreateService", iBinder, serviceInfo, false, "scheduleCreateService", "declared")) {
                return;
            }
            try {
                iApplicationThread.scheduleCreateService(iBinder, serviceInfo, CompatibilityInfo.DEFAULT_COMPATIBILITY_INFO, 0);
                Log.e("VIRTUALAPPPUBG_ACC", "scheduleCreateService: SUCCESS via direct call");
            } catch (Throwable th) {
                Log.e("VIRTUALAPPPUBG_ACC", "scheduleCreateService: direct call failed", th);
            }
        } catch (Throwable th2) {
            Log.e("VIRTUALAPPPUBG_ACC", "scheduleCreateService: general error", th2);
        }
    }

    /**
     * then (API 28+) a ClientTransaction carrying a NewIntentItem, then
     * ActivityThread.handleNewIntent/deliverNewIntents on the activity record.
     */
    public static void d(IApplicationThread iApplicationThread, List list, IBinder iBinder) {
        if (iApplicationThread == null) {
            return;
        }
        try {
            for (Method method : iApplicationThread.getClass().getMethods()) {
                if (!"scheduleNewIntent".equals(method.getName())) {
                    continue;
                }
                Class<?>[] parameterTypes = method.getParameterTypes();
                method.setAccessible(true);
                if (parameterTypes.length == 2) {
                    if (parameterTypes[0] == List.class && parameterTypes[1] == IBinder.class) {
                        method.invoke(iApplicationThread, list, iBinder);
                        return;
                    }
                    if (parameterTypes[0] == IBinder.class && parameterTypes[1] == List.class) {
                        method.invoke(iApplicationThread, iBinder, list);
                        return;
                    }
                } else if (parameterTypes.length == 3) {
                    method.invoke(iApplicationThread, list, iBinder, Boolean.FALSE);
                    return;
                }
            }
        } catch (Throwable unused) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                Class<?> transactionClass = Class.forName("android.app.servertransaction.ClientTransaction");
                Class<?> itemClass = Class.forName("android.app.servertransaction.NewIntentItem");
                Object item = null;
                for (Method method2 : itemClass.getDeclaredMethods()) {
                    if (!"obtain".equals(method2.getName())) {
                        continue;
                    }
                    method2.setAccessible(true);
                    Class<?>[] parameterTypes2 = method2.getParameterTypes();
                    if (parameterTypes2.length == 2 && parameterTypes2[0] == List.class && parameterTypes2[1] == Boolean.TYPE) {
                        item = method2.invoke(null, list, Boolean.TRUE);
                        break;
                    }
                    if (parameterTypes2.length == 1 && parameterTypes2[0] == List.class) {
                        item = method2.invoke(null, list);
                        break;
                    }
                }
                if (item == null) {
                    for (Constructor<?> constructor : itemClass.getDeclaredConstructors()) {
                        constructor.setAccessible(true);
                        if (constructor.getParameterTypes().length == 0) {
                            item = constructor.newInstance(new Object[0]);
                            break;
                        }
                    }
                }
                if (item != null) {
                    Object transaction = null;
                    for (Method method3 : transactionClass.getDeclaredMethods()) {
                        if (!"obtain".equals(method3.getName())) {
                            continue;
                        }
                        method3.setAccessible(true);
                        Class<?>[] parameterTypes3 = method3.getParameterTypes();
                        if (parameterTypes3.length == 2 && parameterTypes3[0] == IApplicationThread.class && parameterTypes3[1] == IBinder.class) {
                            transaction = method3.invoke(null, iApplicationThread, iBinder);
                            break;
                        }
                    }
                    if (transaction != null) {
                        Method addCallback = transactionClass.getMethod("addCallback", Class.forName("android.app.servertransaction.ClientTransactionItem"));
                        addCallback.setAccessible(true);
                        addCallback.invoke(transaction, item);
                        try {
                            Method scheduleTransaction = iApplicationThread.getClass().getMethod("scheduleTransaction", transactionClass);
                            scheduleTransaction.setAccessible(true);
                            scheduleTransaction.invoke(iApplicationThread, transaction);
                            return;
                        } catch (Throwable unused2) {
                        }
                    }
                }
            } catch (Throwable unused3) {
            }
        }
        try {
            ActivityThread activityThread = VirtualCore.mainThread();
            if (activityThread == null) {
                return;
            }
            for (Method method4 : activityThread.getClass().getDeclaredMethods()) {
                if (!"handleNewIntent".equals(method4.getName()) && !"deliverNewIntents".equals(method4.getName())) {
                    continue;
                }
                method4.setAccessible(true);
                Class<?>[] parameterTypes4 = method4.getParameterTypes();
                if (parameterTypes4.length != 2 || parameterTypes4[1] != List.class) {
                    continue;
                }
                Field activitiesField = activityThread.getClass().getDeclaredField("mActivities");
                activitiesField.setAccessible(true);
                Object activities = activitiesField.get(activityThread);
                if (activities instanceof Map) {
                    Object record = ((Map<?, ?>) activities).get(iBinder);
                    if (record != null) {
                        method4.invoke(activityThread, record, list);
                        return;
                    }
                }
            }
        } catch (Throwable unused4) {
        }
    }

    public static void e(IApplicationThread iApplicationThread, IBinder iBinder, boolean z, int i, int i2, Intent intent) {
        if (iApplicationThread == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                Class<?> cls = Class.forName("android.app.ServiceStartArgs");
                Class<?> cls2 = Integer.TYPE;
                Constructor<?> constructor = cls.getConstructor(Boolean.TYPE, cls2, cls2, Intent.class);
                constructor.setAccessible(true);
                Object objB = j.b(Collections.singletonList(constructor.newInstance(Boolean.valueOf(z), Integer.valueOf(i), Integer.valueOf(i2), intent)));
                Method method = null;
                for (Class<?> superclass = iApplicationThread.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
                    for (Method method2 : superclass.getDeclaredMethods()) {
                        if ("scheduleServiceArgs".equals(method2.getName()) && method2.getParameterTypes().length == 2) {
                            method = method2;
                            break;
                        }
                    }
                    if (method != null) {
                        break;
                    }
                }
                if (method != null) {
                    method.setAccessible(true);
                    method.invoke(iApplicationThread, iBinder, objB);
                    return;
                }
            } catch (Throwable unused) {
            }
        }
        try {
            for (Method method3 : iApplicationThread.getClass().getMethods()) {
                if ("scheduleServiceArgs".equals(method3.getName()) && method3.getParameterTypes().length == 5) {
                    method3.setAccessible(true);
                    method3.invoke(iApplicationThread, iBinder, Boolean.valueOf(z), Integer.valueOf(i), Integer.valueOf(i2), intent);
                    return;
                } else {
                    if ("scheduleServiceArgs".equals(method3.getName()) && method3.getParameterTypes().length == 4) {
                        method3.setAccessible(true);
                        method3.invoke(iApplicationThread, iBinder, Integer.valueOf(i), Integer.valueOf(i2), intent);
                        return;
                    }
                }
            }
        } catch (Throwable unused2) {
        }
    }

    public static void f(IApplicationThread iApplicationThread, IBinder iBinder) {
        if (iApplicationThread == null) {
            return;
        }
        try {
            for (Method method : iApplicationThread.getClass().getMethods()) {
                if ("scheduleStopService".equals(method.getName())) {
                    method.setAccessible(true);
                    method.invoke(iApplicationThread, iBinder);
                    return;
                }
            }
            iApplicationThread.scheduleStopService(iBinder);
        } catch (Throwable unused) {
        }
    }

    public static void g(IApplicationThread iApplicationThread, IBinder iBinder, Intent intent) {
        if (iApplicationThread == null) {
            return;
        }
        try {
            for (Method method : iApplicationThread.getClass().getMethods()) {
                if ("scheduleUnbindService".equals(method.getName())) {
                    Class<?>[] parameterTypes = method.getParameterTypes();
                    method.setAccessible(true);
                    if (parameterTypes.length == 3) {
                        method.invoke(iApplicationThread, iBinder, null, intent);
                        return;
                    } else if (parameterTypes.length == 2) {
                        method.invoke(iApplicationThread, iBinder, intent);
                        return;
                    }
                }
            }
            for (Method method2 : iApplicationThread.getClass().getDeclaredMethods()) {
                if ("scheduleUnbindService".equals(method2.getName())) {
                    Class<?>[] parameterTypes2 = method2.getParameterTypes();
                    method2.setAccessible(true);
                    if (parameterTypes2.length == 3) {
                        method2.invoke(iApplicationThread, iBinder, null, intent);
                        return;
                    } else if (parameterTypes2.length == 2) {
                        method2.invoke(iApplicationThread, iBinder, intent);
                        return;
                    }
                }
            }
            iApplicationThread.scheduleUnbindService(iBinder, intent);
        } catch (Throwable unused) {
        }
    }
}
