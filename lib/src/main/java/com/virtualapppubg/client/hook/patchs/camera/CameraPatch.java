package com.virtualapppubg.client.hook.patchs.camera;

import android.annotation.TargetApi;
import android.hardware.ICameraService;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookCameraBinder;

@TargetApi(21)
@Patch({Hook_Connect.class, Hook_ConnectDevice.class, Hook_ConnectLegacy.class, Hook_ConnectPro.class})
public class CameraPatch extends PatchObject<ICameraService, HookCameraBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookCameraBinder initHookObject() {
        return new HookCameraBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("camera");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("camera");
    }
}
