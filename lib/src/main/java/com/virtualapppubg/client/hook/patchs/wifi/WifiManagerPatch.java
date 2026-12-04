package com.virtualapppubg.client.hook.patchs.wifi;

import android.net.wifi.IWifiManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookWifiBinder;

@Patch({Hook_GetBatchedScanResults.class, Hook_GetScanResults.class, Hook_SetWifiEnabled.class})
public class WifiManagerPatch extends PatchObject<IWifiManager, HookWifiBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookWifiBinder initHookObject() {
        return new HookWifiBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("wifi");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("wifi") != getHookObject();
    }
}
