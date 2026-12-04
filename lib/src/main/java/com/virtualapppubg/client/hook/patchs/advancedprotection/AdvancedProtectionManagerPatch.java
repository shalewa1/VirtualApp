package com.virtualapppubg.client.hook.patchs.advancedprotection;

import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookAdvancedProtectionBinder;

public class AdvancedProtectionManagerPatch extends PatchObject<IInterface, HookAdvancedProtectionBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookAdvancedProtectionBinder initHookObject() {
        return new HookAdvancedProtectionBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService(HookAdvancedProtectionBinder.SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        HookAdvancedProtectionBinder hookObject = getHookObject();
        return (hookObject == null || hookObject.getBaseBinder() == null || ServiceManager.getService(HookAdvancedProtectionBinder.SERVICE_NAME) == hookObject) ? false : true;
    }
}
