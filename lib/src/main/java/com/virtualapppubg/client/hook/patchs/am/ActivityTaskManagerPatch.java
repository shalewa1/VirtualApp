package com.virtualapppubg.client.hook.patchs.am;

import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import android.util.Log;
import android.util.Singleton;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.lsposed.hiddenapibypass.HiddenApiBypass;

@Patch({Hook_StartActivity.class, Hook_StartActivities.class, Hook_StartActivityAndWait.class, Hook_StartActivityWithConfig.class, Hook_StartActivityIntentSender.class, Hook_StartActivityAsCaller.class, Hook_StartActivityAsUser.class, Hook_GetTasks.class, Hook_FinishActivity.class, Hook_GetCallingPackage.class, Hook_GetCallingActivity.class})
public class ActivityTaskManagerPatch extends PatchObject<IInterface, HookBinder<IInterface>> {
    private static final String SERVICE_NAME = "activity_task";
    private static final String TAG = "ActivityTaskManagerPatch";

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookBinder<IInterface> initHookObject() {
        return new HookBinder<IInterface>() { // from class: com.virtualapppubg.client.hook.patchs.am.ActivityTaskManagerPatch.1
            @Override // com.virtualapppubg.client.hook.base.HookBinder
            
            public IInterface mo0createInterface(IBinder iBinder) {
                if (iBinder == null) {
                    return null;
                }
                try {
                    return (IInterface) Class.forName("android.app.IActivityTaskManager$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinder);
                } catch (Throwable unused) {
                    return null;
                }
            }

            @Override // com.virtualapppubg.client.hook.base.HookBinder
            public IBinder queryBaseBinder() {
                return ServiceManager.getService(ActivityTaskManagerPatch.SERVICE_NAME);
            }
        };
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        HookBinder<IInterface> binder = this.hookObject;
        if (Build.VERSION.SDK_INT < 29 || binder == null || binder.getBaseObject() == null) {
            return;
        }
        try {
            binder.injectService(SERVICE_NAME);
        } catch (Throwable unused) {
        }
        try {
            Class<?> cls = Class.forName("android.app.ActivityTaskManager");
            // Touch getService() so that the singleton instance exists before it is replaced.
            try {
                Method getService = cls.getDeclaredMethod("getService", new Class[0]);
                getService.setAccessible(true);
                getService.invoke(null, new Object[0]);
            } catch (Throwable unused2) {
            }
            Field singletonField = null;
            try {
                singletonField = cls.getDeclaredField("IActivityTaskManagerSingleton");
                singletonField.setAccessible(true);
            } catch (Throwable unused3) {
                try {
                    for (Object _f : HiddenApiBypass.getStaticFields(cls)) { Field field = (Field) _f;
                        if ("IActivityTaskManagerSingleton".equals(field.getName())) {
                            try {
                                field.setAccessible(true);
                            } catch (Throwable unused4) {
                            }
                            singletonField = field;
                            break;
                        }
                    }
                } catch (Throwable unused5) {
                }
            }
            Object obj = singletonField.get(null);
            Field instanceField = null;
            if (obj instanceof Singleton) {
                Singleton<?> singleton = (Singleton<?>) obj;
                try {
                    singleton.get();
                } catch (Throwable unused6) {
                }
                try {
                    instanceField = Singleton.class.getDeclaredField("mInstance");
                    instanceField.setAccessible(true);
                } catch (Throwable unused7) {
                    try {
                        for (Object _f2 : HiddenApiBypass.getInstanceFields(Singleton.class)) { Field field2 = (Field) _f2;
                            if ("mInstance".equals(field2.getName())) {
                                try {
                                    field2.setAccessible(true);
                                } catch (Throwable unused8) {
                                }
                                instanceField = field2;
                                break;
                            }
                        }
                    } catch (Throwable unused9) {
                    }
                }
                if (instanceField != null) {
                    instanceField.set(singleton, binder.getProxyObject());
                    Log.e("VIRTUALAPPPUBG_ATM", "ActivityTaskManagerPatch: successfully hooked mInstance on Singleton!");
                }
                return;
            }
            if (obj == null) {
                return;
            }
            for (Class<?> superclass = obj.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
                try {
                    instanceField = superclass.getDeclaredField("mInstance");
                    break;
                } catch (NoSuchFieldException unused10) {
                }
            }
            if (instanceField != null) {
                instanceField.setAccessible(true);
                instanceField.set(obj, binder.getProxyObject());
            }
        } catch (Throwable unused11) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        HookBinder<IInterface> binder = this.hookObject;
        if (Build.VERSION.SDK_INT < 29 || binder == null || binder.getProxyObject() == null) {
            return false;
        }
        try {
            Method declaredMethod = Class.forName("android.app.ActivityTaskManager").getDeclaredMethod("getService", new Class[0]);
            declaredMethod.setAccessible(true);
            Object objInvoke = declaredMethod.invoke(null, new Object[0]);
            return (objInvoke == null || objInvoke == binder.getProxyObject()) ? false : true;
        } catch (Throwable unused) {
            return true;
        }
    }
}
