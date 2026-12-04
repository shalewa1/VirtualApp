package com.virtualapppubg.client.hook.patchs.content;

import android.content.ContentResolver;
import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.internal.w2.c;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ContentServicePatch extends PatchObject<IInterface, HookBinder<IInterface>> {
    private static final String SERVICE_NAME = "content";
    private static final String TAG = "ContentServicePatch";
    private static ContentServicePatch sInstance;

    public static ContentServicePatch getDefault() {
        if (sInstance == null) {
            synchronized (ContentServicePatch.class) {
                try {
                    if (sInstance == null) {
                        sInstance = new ContentServicePatch();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return sInstance;
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookBinder<IInterface> initHookObject() {
        return new HookBinder<IInterface>() { // from class: com.virtualapppubg.client.hook.patchs.content.ContentServicePatch.1
            @Override // com.virtualapppubg.client.hook.base.HookBinder
            
            public IInterface mo0createInterface(IBinder iBinder) {
                if (iBinder == null) {
                    return null;
                }
                try {
                    return (IInterface) Class.forName("android.content.IContentService$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinder);
                } catch (Throwable unused) {
                    return null;
                }
            }

            @Override // com.virtualapppubg.client.hook.base.HookBinder
            public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
                if (objArr != null) {
                    String hostPkg = VirtualCore.getCore().getHostPkg();
                    for (int i = 0; i < objArr.length; i++) {
                        if ((objArr[i] instanceof String) && VirtualCore.getCore().isAppInstalled((String) objArr[i])) {
                            objArr[i] = hostPkg;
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
                    if (cause.getMessage() != null) {
                        cause.getMessage().toLowerCase();
                    }
                    if (method.getReturnType() == Boolean.TYPE) {
                        return Boolean.FALSE;
                    }
                    return method.getReturnType() == Integer.TYPE ? 0 : null;
                }
            }

            @Override // com.virtualapppubg.client.hook.base.HookBinder
            public IBinder queryBaseBinder() {
                return ServiceManager.getService(ContentServicePatch.SERVICE_NAME);
            }
        };
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        HookBinder<IInterface> hookObject = getHookObject();
        if (hookObject == null || hookObject.getBaseObject() == null) {
            return;
        }
        try {
            hookObject.injectService(SERVICE_NAME);
        } catch (Throwable unused) {
        }
        try {
            Field declaredField = ContentResolver.class.getDeclaredField("sContentService");
            declaredField.setAccessible(true);
            declaredField.set(null, hookObject.getProxyObject());
        } catch (Throwable unused2) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        try {
            Field declaredField = ContentResolver.class.getDeclaredField("sContentService");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(null);
            return (obj == null || obj == getHookObject().getProxyObject()) ? false : true;
        } catch (Throwable unused) {
            return false;
        }
    }
}
