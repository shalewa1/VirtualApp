package com.virtualapppubg.client.hook.patchs.safetycenter;

import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookSafetyCenterBinder;

public class SafetyCenterManagerPatch extends PatchObject<IInterface, HookSafetyCenterBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookSafetyCenterBinder initHookObject() {
        return new HookSafetyCenterBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService(HookSafetyCenterBinder.SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        HookSafetyCenterBinder hookObject = getHookObject();
        return (hookObject == null || hookObject.getBaseBinder() == null || ServiceManager.getService(HookSafetyCenterBinder.SERVICE_NAME) == hookObject) ? false : true;
    }
}
