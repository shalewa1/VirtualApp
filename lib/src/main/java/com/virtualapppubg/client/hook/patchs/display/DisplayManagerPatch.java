package com.virtualapppubg.client.hook.patchs.display;

import android.annotation.TargetApi;
import android.hardware.display.DisplayManagerGlobal;
import android.hardware.display.IDisplayManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookDisplayManagerBinder;
import com.virtualapppubg.internal.z2.b;

@TargetApi(17)
@Patch({Hook_CreateVirtualDisplay.class})
public class DisplayManagerPatch extends PatchObject<IDisplayManager, HookDisplayManagerBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookDisplayManagerBinder initHookObject() {
        return new HookDisplayManagerBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("display");
        try {
            b.i(DisplayManagerGlobal.getInstance()).m("mDm", getHookObject().getProxyObject());
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("display");
    }
}
