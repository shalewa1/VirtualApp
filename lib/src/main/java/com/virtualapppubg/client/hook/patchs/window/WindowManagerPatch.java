package com.virtualapppubg.client.hook.patchs.window;

import android.os.ServiceManager;
import android.view.IWindowManager;
import android.view.WindowManagerGlobal;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookWindowManagerBinder;
import com.virtualapppubg.internal.z2.b;

@Patch({Hook_OverridePendingAppTransition.class, Hook_OverridePendingAppTransitionInPlace.class, Hook_OpenSession.class, Hook_SetAppStartingWindow.class})
public class WindowManagerPatch extends PatchObject<IWindowManager, HookWindowManagerBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookWindowManagerBinder initHookObject() {
        return new HookWindowManagerBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        Class<?> cls;
        getHookObject().injectService("window");
        IWindowManager proxyObject = getHookObject().getProxyObject();
        try {
            b.h(WindowManagerGlobal.class).m("sWindowManagerService", proxyObject);
        } catch (Throwable unused) {
        }
        try {
            cls = Class.forName("com.android.internal.policy.impl.PhoneWindow$WindowManagerHolder");
        } catch (Throwable unused2) {
            cls = null;
        }
        if (cls == null) {
            try {
                cls = Class.forName("com.android.internal.policy.impl.PhoneWindow$WindowManagerHolder");
            } catch (Throwable unused3) {
            }
        }
        if (cls != null) {
            try {
                b.h(cls).m("sWindowManager", proxyObject);
            } catch (Throwable unused4) {
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("window") != getHookObject();
    }
}
