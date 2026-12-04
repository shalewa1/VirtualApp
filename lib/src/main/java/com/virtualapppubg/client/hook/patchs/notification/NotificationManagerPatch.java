package com.virtualapppubg.client.hook.patchs.notification;

import android.app.INotificationManager;
import android.app.NotificationManager;
import android.os.Build;
import android.widget.Toast;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookObject;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceCallingPkgHook;
import com.virtualapppubg.internal.w2.c;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@Patch({Hook_CancelAllNotifications.class, Hook_EnqueueNotificationWithTag.class, Hook_CancelNotificationWithTag.class, Hook_EnqueueNotificationWithTagPriority.class, Hook_EnqueueNotification.class})
public class NotificationManagerPatch extends PatchObject<INotificationManager, HookObject<INotificationManager>> {
    /** NotificationManager.getService() is a hidden static method (called directly by the APK). */
    public static INotificationManager getNM() {
        try {
            Method method = NotificationManager.class.getDeclaredMethod("getService", new Class[0]);
            method.setAccessible(true);
            return (INotificationManager) method.invoke(null, new Object[0]);
        } catch (Throwable unused) {
            return null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceCallingPkgHook("enqueueToast"));
        addHook(new ReplaceCallingPkgHook("cancelToast"));
        addHook(new ReplaceCallingPkgHook("areNotificationsEnabledForPackage"));
        if ("samsung".equalsIgnoreCase(Build.BRAND)) {
            addHook(new ReplaceCallingPkgHook("removeEdgeNotification"));
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookObject<INotificationManager> initHookObject() {
        return new HookObject<INotificationManager>(getNM()) { // from class: com.virtualapppubg.client.hook.patchs.notification.NotificationManagerPatch.1
            @Override // com.virtualapppubg.client.hook.base.HookObject
            public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
                if (objArr != null) {
                    for (int i = 0; i < objArr.length; i++) {
                        if ((objArr[i] instanceof String) && VirtualCore.getCore().isAppInstalled((String) objArr[i])) {
                            objArr[i] = VirtualCore.getCore().getHostPkg();
                        }
                    }
                }
                try {
                    return super.onInvoke(obj, method, objArr);
                } catch (Throwable th) {
                    Throwable cause = (!(th instanceof InvocationTargetException) || th.getCause() == null) ? th : th.getCause();
                    if (!(cause instanceof SecurityException) && !c.s(cause)) {
                        if (cause != null) {
                            throw cause;
                        }
                        throw th;
                    }
                    Class<?> returnType = method.getReturnType();
                    if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                        return Boolean.FALSE;
                    }
                    return (returnType == Integer.TYPE || returnType == Integer.class) ? 0 : null;
                }
            }
        };
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() throws IllegalAccessException, NoSuchFieldException {
        HookObject<INotificationManager> hookObject = getHookObject();
        Field declaredField = NotificationManager.class.getDeclaredField("sService");
        declaredField.setAccessible(true);
        declaredField.set(null, hookObject.getProxyObject());
        try {
            Field declaredField2 = Toast.class.getDeclaredField("sService");
            declaredField2.setAccessible(true);
            declaredField2.set(null, hookObject.getProxyObject());
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getNM() != getHookObject().getProxyObject();
    }
}
