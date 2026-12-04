package com.virtualapppubg.client.hook.patchs.supervision;

import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookSupervisionBinder;

public class SupervisionManagerPatch extends PatchObject<IInterface, HookSupervisionBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookSupervisionBinder initHookObject() {
        return new HookSupervisionBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService(HookSupervisionBinder.SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        HookSupervisionBinder hookObject = getHookObject();
        return (hookObject == null || hookObject.getBaseBinder() == null || ServiceManager.getService(HookSupervisionBinder.SERVICE_NAME) == hookObject) ? false : true;
    }
}
