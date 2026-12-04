package com.virtualapppubg.client.hook.patchs.pm;

import android.app.ActivityThread;
import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.internal.t2.b;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class PermissionManagerPatch implements b {
    private static final String TAG = "PermissionManagerPatch";
    private static PermissionManagerPatch sInstance;
    private Object mProxy;

    public static PermissionManagerPatch getDefault() {
        if (sInstance == null) {
            synchronized (PermissionManagerPatch.class) {
                try {
                    if (sInstance == null) {
                        sInstance = new PermissionManagerPatch();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return sInstance;
    }

    public static boolean isForceGranted(String str) {
        if (str == null) {
            return false;
        }
        return "android.permission.INTERNET".equals(str) || "android.permission.READ_PHONE_STATE".equals(str) || "android.permission.READ_EXTERNAL_STORAGE".equals(str) || "android.permission.WRITE_EXTERNAL_STORAGE".equals(str) || "android.permission.MANAGE_EXTERNAL_STORAGE".equals(str) || "android.permission.READ_MEDIA_IMAGES".equals(str) || "android.permission.READ_MEDIA_VIDEO".equals(str) || "android.permission.READ_MEDIA_AUDIO".equals(str) || "android.permission.READ_MEDIA_VISUAL_USER_SELECTED".equals(str) || "android.permission.POST_NOTIFICATIONS".equals(str) || "android.permission.RECORD_AUDIO".equals(str) || "android.permission.CAMERA".equals(str) || "android.permission.ACCESS_FINE_LOCATION".equals(str) || "android.permission.ACCESS_COARSE_LOCATION".equals(str) || "android.permission.BLUETOOTH_CONNECT".equals(str) || "android.permission.BLUETOOTH_SCAN".equals(str) || "android.permission.BLUETOOTH_ADVERTISE".equals(str) || "android.permission.ACCESS_MEDIA_LOCATION".equals(str) || "android.permission.READ_PRIVILEGED_PHONE_STATE".equals(str) || "android.permission.ACCOUNT_MANAGER".equals(str) || "android.permission.AUTHENTICATE_ACCOUNTS".equals(str) || "android.permission.MANAGE_ACCOUNTS".equals(str) || "android.permission.GET_ACCOUNTS".equals(str) || "android.permission.GET_ACCOUNTS_PRIVILEGED".equals(str) || "android.permission.USE_CREDENTIALS".equals(str) || "android.permission.READ_GSERVICES".equals(str) || "com.google.android.providers.gsf.permission.READ_GSERVICES".equals(str) || "com.google.android.providers.gsf.permission.WRITE_GSERVICES".equals(str) || "android.permission.QUERY_ADVANCED_PROTECTION_MODE".equals(str) || "android.permission.PACKAGE_VERIFICATION_AGENT".equals(str) || "android.permission.MANAGE_HARMFUL_APP_WARNINGS".equals(str) || "miui.permission.ACCESS_ALARM_PROVIDER".equals(str) || "com.android.deskclock.permission.ACCESS_ALARM_PROVIDER".equals(str) || str.contains("ACCESS_ALARM") || str.contains("ALARM_PROVIDER");
    }

    @Override // com.virtualapppubg.internal.t2.b
    public void inject() {
        final Object objInvoke;
        if (Build.VERSION.SDK_INT < 30) {
            return;
        }
        try {
            IBinder service = ServiceManager.getService("permissionmgr");
            if (service == null || (objInvoke = Class.forName("android.permission.IPermissionManager$Stub").getMethod("asInterface", IBinder.class).invoke(null, service)) == null) {
                return;
            }
            Class<?> cls = Class.forName("android.permission.IPermissionManager");
            final Object objNewProxyInstance = Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, new InvocationHandler() { // from class: com.virtualapppubg.client.hook.patchs.pm.PermissionManagerPatch.1
                @Override // java.lang.reflect.InvocationHandler
                public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                    String name = method.getName();
                    if ("checkPermission".equals(name)) {
                        if (objArr != null && objArr.length >= 2) {
                            Object obj2 = objArr[0];
                            if (obj2 instanceof String) {
                                String str = (String) obj2;
                                Object obj3 = objArr[1];
                                String str2 = obj3 instanceof String ? (String) obj3 : null;
                                if ("android.permission.INTERACT_ACROSS_USERS".equals(str) || "android.permission.INTERACT_ACROSS_USERS_FULL".equals(str)) {
                                    return -1;
                                }
                                if ((str2 != null && (str2.equals("com.android.vending") || str2.startsWith("com.google.android.gms") || str2.startsWith("com.google.android.gsf") || (VirtualCore.getCore() != null && VirtualCore.getCore().isAppInstalled(str2)))) || PermissionManagerPatch.isForceGranted(str)) {
                                    return 0;
                                }
                            }
                        }
                    } else {
                        if (!"checkUidPermission".equals(name)) {
                            if ("getPermissionFlags".equals(name)) {
                                return 32;
                            }
                            if (!"shouldShowRequestPermissionRationale".equals(name) && !"isPermissionRevokedByPolicy".equals(name)) {
                                if ("addOnPermissionsChangeListener".equals(name) || "removeOnPermissionsChangeListener".equals(name)) {
                                    return null;
                                }
                            }
                            return Boolean.FALSE;
                        }
                        if (objArr != null && objArr.length > 0) {
                            Object obj4 = objArr[0];
                            if (obj4 instanceof String) {
                                String str3 = (String) obj4;
                                if ("android.permission.INTERACT_ACROSS_USERS".equals(str3) || "android.permission.INTERACT_ACROSS_USERS_FULL".equals(str3)) {
                                    return -1;
                                }
                                if (PermissionManagerPatch.isForceGranted(str3) || !str3.startsWith("android.permission.INTERACT")) {
                                    return 0;
                                }
                            }
                        }
                    }
                    if (Build.VERSION.SDK_INT >= 31 && objArr != null) {
                        a.J(objArr);
                    }
                    try {
                        return method.invoke(objInvoke, objArr);
                    } catch (InvocationTargetException e) {
                        throw e.getTargetException();
                    }
                }
            });
            this.mProxy = objNewProxyInstance;
            try {
                new HookBinder<IInterface>() { // from class: com.virtualapppubg.client.hook.patchs.pm.PermissionManagerPatch.2
                    @Override // com.virtualapppubg.client.hook.base.HookBinder
                    
                    public IInterface mo0createInterface(IBinder iBinder) {
                        return (IInterface) objNewProxyInstance;
                    }

                    @Override // com.virtualapppubg.client.hook.base.HookBinder
                    public IBinder queryBaseBinder() {
                        return ServiceManager.getService("permissionmgr");
                    }
                }.injectService("permissionmgr");
            } catch (Throwable unused) {
            }
            Field declaredField = ActivityThread.class.getDeclaredField("sPermissionManager");
            declaredField.setAccessible(true);
            declaredField.set(null, objNewProxyInstance);
        } catch (Throwable unused2) {
        }
    }

    @Override // com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        if (Build.VERSION.SDK_INT < 30) {
            return false;
        }
        try {
            Field declaredField = ActivityThread.class.getDeclaredField("sPermissionManager");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(null);
            return (obj == null || Proxy.isProxyClass(obj.getClass())) ? false : true;
        } catch (Throwable unused) {
            return false;
        }
    }
}
