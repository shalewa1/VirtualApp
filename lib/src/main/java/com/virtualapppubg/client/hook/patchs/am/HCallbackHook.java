package com.virtualapppubg.client.hook.patchs.am;

import android.app.ActivityThread;
import android.app.Application;
import android.app.LoadedApk;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.providers.ProviderHook;
import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.internal.t2.b;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

public class HCallbackHook implements Handler.Callback, b {
    public static final int CREATE_SERVICE = 114;
    public static final int EXECUTE_TRANSACTION = 159;
    public static final int LAUNCH_ACTIVITY = 100;
    private static final String TAG = "HCallbackHook";
    private static Field f_h;
    private static Field f_handleCallback;
    private static final HCallbackHook sCallback = new HCallbackHook();
    private static volatile long sLastProviderFixAt;
    private boolean calling = false;
    private int mDeferCount = 0;
    private Handler.Callback otherCallback;

    static {
        try {
            f_h = ActivityThread.class.getDeclaredField("mH");
            f_handleCallback = Handler.class.getDeclaredField("mCallback");
            f_h.setAccessible(true);
            f_handleCallback.setAccessible(true);
        } catch (NoSuchFieldException unused) {
        }
    }

    private HCallbackHook() {
    }

    private static Field findFieldInHierarchy(Class<?> cls, String... strArr) {
        while (cls != null && cls != Object.class) {
            for (String str : strArr) {
                try {
                    Field declaredField = cls.getDeclaredField(str);
                    declaredField.setAccessible(true);
                    return declaredField;
                } catch (NoSuchFieldException unused) {
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private IBinder getActivityToken(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            IBinder iBinder = (IBinder) obj.getClass().getMethod("getActivityToken", new Class[0]).invoke(obj, new Object[0]);
            if (iBinder != null) {
                return iBinder;
            }
        } catch (Throwable unused) {
        }
        try {
            Field fieldFindFieldInHierarchy = findFieldInHierarchy(obj.getClass(), "mActivityToken", "mToken", "activityToken");
            if (fieldFindFieldInHierarchy != null) {
                fieldFindFieldInHierarchy.setAccessible(true);
                return (IBinder) fieldFindFieldInHierarchy.get(obj);
            }
        } catch (Throwable unused2) {
        }
        return null;
    }

    public static HCallbackHook getDefault() {
        return sCallback;
    }

    public static Handler getH() {
        try {
            return (Handler) f_h.get(VirtualCore.mainThread());
        } catch (Throwable unused) {
            throw new RuntimeException("Unable to find field: mH.");
        }
    }

    private static Handler.Callback getHCallback() {
        try {
            return (Handler.Callback) f_handleCallback.get(getH());
        } catch (Throwable unused) {
            return null;
        }
    }

    private Object getLaunchActivityItem(Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            List list = (List) obj.getClass().getMethod("getTransactionItems", new Class[0]).invoke(obj, new Object[0]);
            if (list != null && !list.isEmpty()) {
                for (Object obj2 : list) {
                    if (obj2 != null && obj2.getClass().getName().contains("LaunchActivityItem")) {
                        return obj2;
                    }
                }
            }
        } catch (Throwable unused) {
        }
        try {
            Field fieldFindFieldInHierarchy = findFieldInHierarchy(obj.getClass(), "mTransactionItems");
            if (fieldFindFieldInHierarchy != null) {
                fieldFindFieldInHierarchy.setAccessible(true);
                List list2 = (List) fieldFindFieldInHierarchy.get(obj);
                if (list2 != null && !list2.isEmpty()) {
                    for (Object obj3 : list2) {
                        if (obj3 != null && obj3.getClass().getName().contains("LaunchActivityItem")) {
                            return obj3;
                        }
                    }
                }
            }
        } catch (Throwable unused2) {
        }
        try {
            Field fieldFindFieldInHierarchy2 = findFieldInHierarchy(obj.getClass(), "mActivityCallbacks");
            if (fieldFindFieldInHierarchy2 != null) {
                fieldFindFieldInHierarchy2.setAccessible(true);
                List list3 = (List) fieldFindFieldInHierarchy2.get(obj);
                if (list3 != null && !list3.isEmpty()) {
                    for (Object obj4 : list3) {
                        if (obj4 != null && obj4.getClass().getName().contains("LaunchActivityItem")) {
                            return obj4;
                        }
                    }
                }
            }
        } catch (Throwable unused3) {
        }
        try {
            List list4 = (List) obj.getClass().getMethod("getCallbacks", new Class[0]).invoke(obj, new Object[0]);
            if (list4 != null && !list4.isEmpty()) {
                for (Object obj5 : list4) {
                    if (obj5 != null && obj5.getClass().getName().contains("LaunchActivityItem")) {
                        return obj5;
                    }
                }
            }
        } catch (Throwable unused4) {
        }
        return null;
    }

    private boolean handleCreateService(Message message) {
        Context context = null;
        Application currentApplication;
        ActivityThread activityThreadMainThread;
        LoadedApk loadedApkPeekPackageInfo;
        final Object obj = message.obj;
        if (obj == null) {
            return false;
        }
        ClassLoader contextClassLoader = null;
        try {
            Field declaredField = obj.getClass().getDeclaredField("info");
            declaredField.setAccessible(true);
            ServiceInfo serviceInfo = (ServiceInfo) declaredField.get(obj);
            if (serviceInfo == null || (activityThreadMainThread = VirtualCore.mainThread()) == null || (loadedApkPeekPackageInfo = activityThreadMainThread.peekPackageInfo(serviceInfo.packageName, true)) == null) {
                context = null;
            } else {
                ClassLoader classLoader = loadedApkPeekPackageInfo.getClassLoader();
                try {
                    Field declaredField2 = loadedApkPeekPackageInfo.getClass().getDeclaredField("mApplication");
                    declaredField2.setAccessible(true);
                    context = (Context) declaredField2.get(loadedApkPeekPackageInfo);
                } catch (Throwable unused) {
                    context = null;
                }
                contextClassLoader = classLoader;
            }
        } catch (Throwable unused2) {
        }
        try {
            if (VClientImpl.getClient() != null && (currentApplication = VClientImpl.getClient().getCurrentApplication()) != null) {
                if (contextClassLoader == null) {
                    contextClassLoader = currentApplication.getClassLoader();
                }
                if (context == null) {
                    context = currentApplication;
                }
            }
            if (contextClassLoader == null) {
                contextClassLoader = Thread.currentThread().getContextClassLoader();
            }
            if (context == null && VirtualCore.getCore() != null) {
                context = VirtualCore.getCore().getContext();
            }
            h.n(context, contextClassLoader);
            h.o(context, contextClassLoader);
            h.k(context, contextClassLoader);
        } catch (Throwable unused3) {
        }
        getH().postAtFrontOfQueue(new Runnable() { // from class: com.virtualapppubg.client.hook.patchs.am.HCallbackHook.1
            @Override // java.lang.Runnable
            public void run() {
                Context baseContext;
                Object obj2 = obj;
                if (obj2 == null) {
                    return;
                }
                try {
                    Field fieldG = h.g("token", obj2.getClass());
                    if (fieldG != null) {
                        fieldG.setAccessible(true);
                        Service serviceQ = h.q((IBinder) fieldG.get(obj2));
                        if (serviceQ != null) {
                            try {
                                baseContext = serviceQ.getBaseContext();
                            } catch (Throwable unused4) {
                                baseContext = null;
                            }
                            h.i(serviceQ, baseContext);
                        }
                    }
                } catch (Throwable unused5) {
                }
            }
        });
        return false;
    }

    private boolean handleExecuteTransaction(Message message) {
        Object launchActivityItem;
        Intent intentA0;
        IBinder activityToken;
        Object objInvoke;
        Field fieldFindFieldInHierarchy;
        Object obj = message.obj;
        if (obj == null || (launchActivityItem = getLaunchActivityItem(obj)) == null || (intentA0 = a.a0(launchActivityItem)) == null) {
            return false;
        }
        a.W0(intentA0);
        Intent intent = (Intent) intentA0.getParcelableExtra("V.Extra.TargetIntent");
        if (intent == null) {
            return false;
        }
        a.W0(intent);
        ActivityInfo activityInfo = (ActivityInfo) intentA0.getParcelableExtra("V.Extra.StubActivityInfo");
        ActivityInfo activityInfo2 = (ActivityInfo) intentA0.getParcelableExtra("V.Extra.TargetActivityInfo");
        ActivityInfo activityInfo3 = (ActivityInfo) intentA0.getParcelableExtra("V.Extra.Caller");
        ComponentName component = intent.getComponent();
        if (component == null) {
            if (activityInfo2 == null || activityInfo2.packageName == null || activityInfo2.name == null) {
                return false;
            }
            component = new ComponentName(activityInfo2.packageName, activityInfo2.name);
            intent.setComponent(component);
        }
        String packageName = component.getPackageName();
        AppInfo appInfoFindApp = VirtualCore.getCore().findApp(packageName);
        if (appInfoFindApp == null) {
            return false;
        }
        if (activityInfo3 != null && activityInfo3.applicationInfo == null) {
            ApplicationInfo applicationInfo = new ApplicationInfo();
            activityInfo3.applicationInfo = applicationInfo;
            applicationInfo.packageName = activityInfo3.packageName;
        }
        if (activityInfo == null || activityInfo2 == null) {
            return false;
        }
        com.virtualapppubg.internal.q2.b.c(appInfoFindApp, activityInfo2);
        ApplicationInfo applicationInfo2 = activityInfo2.applicationInfo;
        if (applicationInfo2 != null) {
            applicationInfo2.uid = Process.myUid();
        }
        String str = ((ComponentInfo) activityInfo2).processName;
        if (str == null) {
            str = ((ComponentInfo) activityInfo2).packageName;
            ((ComponentInfo) activityInfo2).processName = str;
        }
        if (!VClientImpl.getClient().isBound()) {
            VClientImpl.getClient().bindApplication(packageName, str);
            if (!VClientImpl.getClient().isBound()) {
                return true;
            }
        }
        String str2 = activityInfo2.targetActivity;
        if (str2 != null) {
            intent.setClassName(activityInfo2.packageName, str2);
        }
        intent.setExtrasClassLoader(appInfoFindApp.getClassLoader());
        try {
            intent.putExtra("V.Extra.StubActivityInfo", activityInfo);
            intent.putExtra("V.Extra.TargetActivityInfo", activityInfo2);
            intent.putExtra("V.Extra.Caller", activityInfo3);
        } catch (Throwable unused) {
        }
        a.V0(launchActivityItem, intent);
        a.S0(launchActivityItem, activityInfo2);
        try {
            ActivityClientPatch.getDefault().inject();
            Object proxy = ActivityClientPatch.getDefault().getProxy();
            if (proxy != null && (fieldFindFieldInHierarchy = findFieldInHierarchy(launchActivityItem.getClass(), "mActivityClientController")) != null) {
                fieldFindFieldInHierarchy.setAccessible(true);
                fieldFindFieldInHierarchy.set(launchActivityItem, proxy);
            }
        } catch (Throwable unused2) {
        }
        if (Build.VERSION.SDK_INT >= 30 && (activityToken = getActivityToken(obj, launchActivityItem)) != null) {
            try {
                objInvoke = VirtualCore.mainThread().getClass().getMethod("getLaunchingActivity", IBinder.class).invoke(VirtualCore.mainThread(), activityToken);
            } catch (Throwable unused3) {
                objInvoke = null;
            }
            if (objInvoke == null) {
                try {
                    objInvoke = VirtualCore.mainThread().getClass().getMethod("getActivityClient", IBinder.class).invoke(VirtualCore.mainThread(), activityToken);
                } catch (Throwable unused4) {
                }
            }
            if (objInvoke == null) {
                try {
                    Field fieldFindFieldInHierarchy2 = findFieldInHierarchy(VirtualCore.mainThread().getClass(), "mActivities");
                    if (fieldFindFieldInHierarchy2 != null) {
                        fieldFindFieldInHierarchy2.setAccessible(true);
                        Object obj2 = fieldFindFieldInHierarchy2.get(VirtualCore.mainThread());
                        if (obj2 instanceof Map) {
                            objInvoke = ((Map) obj2).get(activityToken);
                        }
                    }
                } catch (Throwable unused5) {
                }
            }
            if (objInvoke == null) {
                try {
                    Field fieldFindFieldInHierarchy3 = findFieldInHierarchy(VirtualCore.mainThread().getClass(), "mLaunchingActivities");
                    if (fieldFindFieldInHierarchy3 != null) {
                        fieldFindFieldInHierarchy3.setAccessible(true);
                        Object obj3 = fieldFindFieldInHierarchy3.get(VirtualCore.mainThread());
                        if (obj3 instanceof Map) {
                            objInvoke = ((Map) obj3).get(activityToken);
                        }
                    }
                } catch (Throwable unused6) {
                }
            }
            if (objInvoke != null) {
                try {
                    a.V0(objInvoke, intent);
                    a.S0(objInvoke, activityInfo2);
                    LoadedApk packageInfo = VClientImpl.getClient().getPackageInfo();
                    if (packageInfo != null) {
                        a.Y0(objInvoke, packageInfo);
                    } else {
                        a.Y0(objInvoke, null);
                    }
                } catch (Throwable unused7) {
                }
            }
            try {
                ActivityClientPatch.getDefault().inject();
            } catch (Throwable unused8) {
            }
        }
        return false;
    }

    private boolean handleLaunchActivity(Message message) {
        Intent intentA0;
        Object obj = message.obj;
        if (obj == null || (intentA0 = a.a0(obj)) == null) {
            return false;
        }
        a.W0(intentA0);
        Intent intent = (Intent) intentA0.getParcelableExtra("V.Extra.TargetIntent");
        if (intent == null) {
            return false;
        }
        a.W0(intent);
        ActivityInfo activityInfo = (ActivityInfo) intentA0.getParcelableExtra("V.Extra.StubActivityInfo");
        ActivityInfo activityInfo2 = (ActivityInfo) intentA0.getParcelableExtra("V.Extra.TargetActivityInfo");
        ActivityInfo activityInfo3 = (ActivityInfo) intentA0.getParcelableExtra("V.Extra.Caller");
        ComponentName component = intent.getComponent();
        if (component == null) {
            if (activityInfo2 == null || activityInfo2.packageName == null || activityInfo2.name == null) {
                return false;
            }
            component = new ComponentName(activityInfo2.packageName, activityInfo2.name);
            intent.setComponent(component);
        }
        String packageName = component.getPackageName();
        AppInfo appInfoFindApp = VirtualCore.getCore().findApp(packageName);
        if (appInfoFindApp == null) {
            return false;
        }
        if (activityInfo3 != null && activityInfo3.applicationInfo == null) {
            ApplicationInfo applicationInfo = new ApplicationInfo();
            activityInfo3.applicationInfo = applicationInfo;
            applicationInfo.packageName = activityInfo3.packageName;
        }
        if (activityInfo != null && activityInfo2 != null) {
            com.virtualapppubg.internal.q2.b.c(appInfoFindApp, activityInfo2);
            ApplicationInfo applicationInfo2 = activityInfo2.applicationInfo;
            if (applicationInfo2 != null) {
                applicationInfo2.uid = Process.myUid();
            }
            String str = ((ComponentInfo) activityInfo2).processName;
            if (str == null) {
                str = ((ComponentInfo) activityInfo2).packageName;
                ((ComponentInfo) activityInfo2).processName = str;
            }
            if (!VClientImpl.getClient().isBound()) {
                VClientImpl.getClient().bindApplication(packageName, str);
                if (!VClientImpl.getClient().isBound()) {
                    return true;
                }
            }
            String str2 = activityInfo2.targetActivity;
            if (str2 != null) {
                intent.setClassName(activityInfo2.packageName, str2);
            }
            intent.setExtrasClassLoader(appInfoFindApp.getClassLoader());
            try {
                intent.putExtra("V.Extra.StubActivityInfo", activityInfo);
                intent.putExtra("V.Extra.TargetActivityInfo", activityInfo2);
                intent.putExtra("V.Extra.Caller", activityInfo3);
            } catch (Throwable unused) {
            }
            a.V0(obj, intent);
            a.S0(obj, activityInfo2);
            LoadedApk packageInfo = VClientImpl.getClient().getPackageInfo();
            if (packageInfo != null) {
                a.Y0(obj, packageInfo);
            }
        }
        return false;
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message message) {
        Handler.Callback callback;
        if (!this.calling) {
            this.calling = true;
            try {
                int i = message.what;
                if (i == 145 || i == 110 || i == 100 || i == 159 || i == 114) {
                    long jUptimeMillis = SystemClock.uptimeMillis();
                    if (jUptimeMillis - sLastProviderFixAt > 1000) {
                        sLastProviderFixAt = jUptimeMillis;
                        ProviderHook.fixExistingProviders();
                    }
                }
            } catch (Throwable unused) {
            }
            try {
                int i2 = message.what;
                // LAUNCH_ACTIVITY (100) and EXECUTE_TRANSACTION (159) share one tail in the smali
                // (cond_59). When the message is not deferred, or after 3 deferrals, both first set
                // mDeferCount to 0 and then dispatch to otherCallback. CREATE_SERVICE (114),
                // BIND_SERVICE (121) and every other message dispatch without the reset.
                if (100 == i2) {
                    if (handleLaunchActivity(message)) {
                        int i4 = this.mDeferCount;
                        this.mDeferCount = i4 + 1;
                        if (i4 < 3) {
                            getH().sendMessageAtFrontOfQueue(Message.obtain(message));
                            this.calling = false;
                            return true;
                        }
                    }
                    this.mDeferCount = 0;
                } else if (159 == i2) {
                    if (handleExecuteTransaction(message)) {
                        int i3 = this.mDeferCount;
                        this.mDeferCount = i3 + 1;
                        if (i3 < 3) {
                            getH().sendMessageAtFrontOfQueue(Message.obtain(message));
                            this.calling = false;
                            return true;
                        }
                    }
                    this.mDeferCount = 0;
                } else if (114 == i2) {
                    Log.e("VIRTUALAPPPUBG_ACC", "HCallbackHook: handling CREATE_SERVICE msg.obj=" + message.obj);
                    if (handleCreateService(message)) {
                        this.calling = false;
                        return true;
                    }
                } else if (121 == i2) {
                    Log.e("VIRTUALAPPPUBG_ACC", "HCallbackHook: handling BIND_SERVICE msg.obj=" + message.obj);
                    Object obj = message.obj;
                    if (obj != null) {
                        for (Field field : obj.getClass().getDeclaredFields()) {
                            field.setAccessible(true);
                            try {
                                Log.e("VIRTUALAPPPUBG_ACC", "BindServiceData field: " + field.getName() + "=" + field.get(message.obj));
                            } catch (Throwable unused2) {
                            }
                        }
                    }
                }
                callback = this.otherCallback;
                if (callback != null) {
                    boolean zHandleMessage = callback.handleMessage(message);
                    this.calling = false;
                    return zHandleMessage;
                }
                this.calling = false;
            } catch (Throwable th) {
                this.calling = false;
                throw th;
            }
        }
        return false;
    }

    @Override // com.virtualapppubg.internal.t2.b
    public void inject() throws IllegalAccessException {
        this.otherCallback = getHCallback();
        f_handleCallback.set(getH(), this);
    }

    @Override // com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHCallback() != this;
    }

    private IBinder getActivityToken(Object obj, Object obj2) {
        if (obj2 != null) {
            try {
                IBinder iBinder = (IBinder) obj2.getClass().getMethod("getActivityToken", new Class[0]).invoke(obj2, new Object[0]);
                if (iBinder != null) {
                    return iBinder;
                }
            } catch (Throwable unused) {
            }
            try {
                Field fieldFindFieldInHierarchy = findFieldInHierarchy(obj2.getClass(), "mActivityToken", "mToken", "activityToken");
                if (fieldFindFieldInHierarchy != null) {
                    fieldFindFieldInHierarchy.setAccessible(true);
                    IBinder iBinder2 = (IBinder) fieldFindFieldInHierarchy.get(obj2);
                    if (iBinder2 != null) {
                        return iBinder2;
                    }
                }
            } catch (Throwable unused2) {
            }
        }
        return getActivityToken(obj);
    }
}
