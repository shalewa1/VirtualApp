package com.virtualapppubg.client.hook.patchs.am;

import android.app.ActivityManager;
import android.app.ActivityManagerNative;
import android.app.IActivityManager;
import android.os.IBinder;
import android.os.ServiceManager;
import android.util.Log;
import android.util.Singleton;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.client.hook.base.HookObject;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Patch({Hook_StartActivities.class, Hook_StartActivity.class, Hook_StartActivityAsCaller.class, Hook_StartActivityAndWait.class, Hook_StartActivityWithConfig.class, Hook_StartActivityIntentSender.class, Hook_StartNextMatchingActivity.class, Hook_StartVoiceActivity.class, Hook_StartActivityAsUser.class, Hook_GetIntentSender.class, Hook_GetIntentSenderWithFeature.class, Hook_GetIntentSenderWithSourceToken.class, Hook_RegisterReceiver.class, Hook_RegisterReceiverWithFeature.class, Hook_GetContentProvider.class, Hook_GetContentProviderExternal.class, Hook_GetActivityClassForToken.class, Hook_GetTasks.class, Hook_GetRunningAppProcesses.class, Hook_StartService.class, Hook_StopService.class, Hook_StopServiceToken.class, Hook_BindService.class, Hook_BindServiceInstance.class, Hook_BindIsolatedService.class, Hook_UnbindService.class, Hook_PeekService.class, Hook_ServiceDoneExecuting.class, Hook_UnbindFinished.class, Hook_PublishService.class, Hook_HandleIncomingUser.class, Hook_SetServiceForeground.class, Hook_BroadcastIntent.class, Hook_BroadcastIntentWithFeature.class, Hook_GetCallingPackage.class, Hook_GrantUriPermissionFromOwner.class, Hook_CheckGrantUriPermission.class, Hook_GetPersistedUriPermissions.class, Hook_KillApplicationProcess.class, Hook_ForceStopPackage.class, Hook_AddPackageDependency.class, Hook_UpdateDeviceOwner.class, Hook_CrashApplication.class, Hook_GetPackageForToken.class, Hook_SetPackageAskScreenCompat.class, Hook_GetPackageAskScreenCompat.class, Hook_SetAppLockedVerifying.class, Hook_CheckPermission.class, Hook_PublishContentProviders.class, Hook_GetCurrentUser.class, Hook_GetCurrentUserId.class, Hook_IsUserRunning.class, Hook_GetRunningUserIds.class, Hook_UnstableProviderDied.class, Hook_GetCallingActivity.class, Hook_FinishActivity.class, Hook_GetServices.class, Hook_GetHistoricalProcessExitReasons.class})
public class ActivityManagerPatch extends PatchObject<IActivityManager, HookObject<IActivityManager>> {
    public static IActivityManager getAMN() {
        try {
            try {
                Method declaredMethod = ActivityManager.class.getDeclaredMethod("getService", new Class[0]);
                declaredMethod.setAccessible(true);
                return (IActivityManager) declaredMethod.invoke(null, new Object[0]);
            } catch (Throwable unused) {
                return ActivityManagerNative.getDefault();
            }
        } catch (Throwable unused2) {
            return null;
        }
    }

    private void injectSingleton(Object obj) {
        if (obj == null) {
            return;
        }
        Throwable error;
        String message;
        if (obj instanceof Singleton) {
            Singleton singleton = (Singleton) obj;
            try {
                singleton.get();
            } catch (Throwable unused) {
            }
            try {
                Field instance = Singleton.class.getDeclaredField("mInstance");
                if (!instance.isAccessible()) {
                    instance.setAccessible(true);
                }
                instance.set(singleton, getHookObject().getProxyObject());
                return;
            } catch (Throwable th) {
                error = th;
                message = "injectSingleton failed";
            }
        } else {
            Field instance2 = null;
            for (Class<?> cls = obj.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                try {
                    instance2 = cls.getDeclaredField("mInstance");
                    break;
                } catch (NoSuchFieldException unused2) {
                }
            }
            if (instance2 == null) {
                return;
            }
            try {
                if (!instance2.isAccessible()) {
                    instance2.setAccessible(true);
                }
                instance2.set(obj, getHookObject().getProxyObject());
                return;
            } catch (Throwable th2) {
                error = th2;
                message = "injectSingleton mInstance failed";
            }
        }
        Log.e("VIRTUALAPPPUBG_ACC", message, error);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookObject<IActivityManager> initHookObject() {
        IActivityManager amn = getAMN();
        if (amn == null) {
            try {
                amn = ActivityManagerNative.asInterface(ServiceManager.getService("activity"));
            } catch (Throwable unused) {
            }
        }
        // R8 renames our compileOnly stub IActivityManager to a short name (e.g. "fi") and places
        // it in the app's PathClassLoader. If we pass that stub class as the proxy interface, the
        // system checkcast against android.app.IActivityManager (boot image) fails.
        // Fix: load the REAL android.app.IActivityManager from the BootClassLoader (amn's loader),
        // then create the proxy in the app classloader so HookHandler (InvocationHandler) is
        // accessible. The proxy implements the boot class, so system casts succeed.
        Class<?> iamRealClass = IActivityManager.class; // fallback: may be stub
        try {
            ClassLoader bootCl = amn.getClass().getClassLoader(); // BootClassLoader
            if (bootCl != null) {
                iamRealClass = bootCl.loadClass("android.app.IActivityManager");
            } else {
                // Boot classloader in ART is represented as null in some APIs; use forName
                iamRealClass = Class.forName("android.app.IActivityManager", false,
                        ClassLoader.getSystemClassLoader());
            }
        } catch (Throwable t) {
            Log.e("VIRTUALAPPPUBG_ACC", "ActivityManagerPatch: could not load real IActivityManager: " + t);
        }
        // Proxy in the app's PathClassLoader so HookHandler is accessible.
        ClassLoader proxyCl = ActivityManagerPatch.class.getClassLoader();
        return new HookObject<>(proxyCl, amn, iamRealClass);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        try {
            Field declaredField = ActivityManager.class.getDeclaredField("IActivityManagerSingleton");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(null);
            if (obj != null) {
                injectSingleton(obj);
                Log.e("VIRTUALAPPPUBG_ACC", "ActivityManagerPatch: hooked ActivityManager.IActivityManagerSingleton");
            }
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_ACC", "ActivityManagerPatch: hook IActivityManagerSingleton error", th);
        }
        try {
            Field declaredField2 = ActivityManagerNative.class.getDeclaredField("gDefault");
            declaredField2.setAccessible(true);
            Object obj2 = declaredField2.get(null);
            if (declaredField2.getType() == IActivityManager.class) {
                declaredField2.set(null, getHookObject().getProxyObject());
                Log.e("VIRTUALAPPPUBG_ACC", "ActivityManagerPatch: hooked ActivityManagerNative.gDefault (direct)");
            } else if (obj2 != null) {
                injectSingleton(obj2);
                Log.e("VIRTUALAPPPUBG_ACC", "ActivityManagerPatch: hooked ActivityManagerNative.gDefault (singleton)");
            }
        } catch (Throwable unused) {
        }
        // On Android 15 (SDK 35) HookBinder construction may fail with ClassCastException
        // because the Proxy created for IActivityManager can't be cast at the HookBinder.bind()
        // call site. The injectSingleton hook above is sufficient for SDK 35; this block is a
        // secondary ServiceManager-level hook that only matters on older SDKs.
        try {
            HookBinder<IActivityManager> hookBinder = new HookBinder<IActivityManager>() { // from class: com.virtualapppubg.client.hook.patchs.am.ActivityManagerPatch.1
                @Override // com.virtualapppubg.client.hook.base.HookBinder
                
                public IActivityManager mo0createInterface(IBinder iBinder) {
                    return ActivityManagerPatch.this.getHookObject().getProxyObject();
                }

                @Override // com.virtualapppubg.client.hook.base.HookBinder
                public IBinder queryBaseBinder() {
                    return ServiceManager.getService("activity");
                }
            };
            hookBinder.injectService("activity");
        } catch (Throwable unused2) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        IActivityManager amn = getAMN();
        return (amn == null || amn == getHookObject().getProxyObject()) ? false : true;
    }
}
