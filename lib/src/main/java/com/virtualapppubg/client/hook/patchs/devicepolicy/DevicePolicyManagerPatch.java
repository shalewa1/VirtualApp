package com.virtualapppubg.client.hook.patchs.devicepolicy;

import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookDevicePolicyBinder;

public class DevicePolicyManagerPatch extends PatchObject<IInterface, HookDevicePolicyBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookDevicePolicyBinder initHookObject() {
        return new HookDevicePolicyBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService(HookDevicePolicyBinder.SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        HookDevicePolicyBinder hookObject = getHookObject();
        return (hookObject == null || hookObject.getBaseBinder() == null || ServiceManager.getService(HookDevicePolicyBinder.SERVICE_NAME) == hookObject) ? false : true;
    }
}
