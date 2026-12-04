package com.virtualapppubg.client.hook.patchs.audio;

import android.media.IAudioService;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceLastPkgHook;
import com.virtualapppubg.client.hook.binders.HookAudioBinder;

public class AudioManagerPatch extends PatchObject<IAudioService, HookAudioBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceLastPkgHook("adjustVolume"));
        addHook(new ReplaceLastPkgHook("adjustLocalOrRemoteStreamVolume"));
        addHook(new ReplaceLastPkgHook("adjustSuggestedStreamVolume"));
        addHook(new ReplaceLastPkgHook("adjustStreamVolume"));
        addHook(new ReplaceLastPkgHook("adjustMasterVolume"));
        addHook(new ReplaceLastPkgHook("setStreamVolume"));
        addHook(new ReplaceLastPkgHook("setMasterVolume"));
        addHook(new ReplaceLastPkgHook("requestAudioFocus"));
        addHook(new ReplaceLastPkgHook("registerRemoteControlClient"));
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookAudioBinder initHookObject() {
        return new HookAudioBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("audio");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("audio") != getHookObject();
    }
}
