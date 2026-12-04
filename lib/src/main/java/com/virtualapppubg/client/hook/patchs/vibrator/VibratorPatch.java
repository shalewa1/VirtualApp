package com.virtualapppubg.client.hook.patchs.vibrator;

import android.os.IVibratorService;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookVibratorBinder;

@Patch({Hook_Vibrate.class, Hook_VibratePattern.class})
public class VibratorPatch extends PatchObject<IVibratorService, HookVibratorBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookVibratorBinder initHookObject() {
        return new HookVibratorBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("vibrator");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("vibrator");
    }
}
