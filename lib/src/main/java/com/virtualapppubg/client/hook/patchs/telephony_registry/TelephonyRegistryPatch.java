package com.virtualapppubg.client.hook.patchs.telephony_registry;

import android.os.ServiceManager;
import com.android.internal.telephony.ITelephonyRegistry;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookITelephonyRegistryBinder;

@Patch({Hook_AddOnSubscriptionsChangedListener.class, Hook_RemoveOnSubscriptionsChangedListener.class, Hook_Listen.class, Hook_ListenForSubscriber.class, Hook_ListenWithEventList.class})
public class TelephonyRegistryPatch extends PatchObject<ITelephonyRegistry, HookITelephonyRegistryBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookITelephonyRegistryBinder initHookObject() {
        return new HookITelephonyRegistryBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("telephony.registry");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("telephony.registry");
    }
}
