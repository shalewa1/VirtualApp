package com.virtualapppubg.client.hook.patchs.telephony;

import android.os.ServiceManager;
import com.android.internal.telephony.ITelephony;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookTelephonyBinder;

@Patch({Hook_GetDeviceId.class, Hook_GetImei.class, Hook_GetImeiForSlot.class, Hook_GetMeid.class, Hook_GetMeidForSlot.class, Hook_GetSubscriberId.class, Hook_GetDeviceIdWithFeature.class, Hook_GetImeiWithFeature.class, Hook_GetCellLocation.class, Hook_GetLine1NumberForDisplay.class})
public class TelephonyPatch extends PatchObject<ITelephony, HookTelephonyBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookTelephonyBinder initHookObject() {
        return new HookTelephonyBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("phone");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("phone");
    }
}
