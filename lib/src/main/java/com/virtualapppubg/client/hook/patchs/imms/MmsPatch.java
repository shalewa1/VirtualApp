package com.virtualapppubg.client.hook.patchs.imms;

import android.os.ServiceManager;
import com.android.internal.telephony.IMms;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookIMMSBinder;

public class MmsPatch extends PatchObject<IMms, HookIMMSBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookIMMSBinder initHookObject() {
        return new HookIMMSBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService(HookIMMSBinder.SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService(HookIMMSBinder.SERVICE_NAME);
    }
}
