package com.virtualapppubg.client.hook.patchs.clipboard;

import android.content.IClipboard;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceLastPkgHook;
import com.virtualapppubg.client.hook.binders.HookClipboardBinder;

public class ClipBoardPatch extends PatchObject<IClipboard, HookClipboardBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceLastPkgHook("getPrimaryClip"));
        addHook(new ReplaceLastPkgHook("setPrimaryClip"));
        addHook(new ReplaceLastPkgHook("getPrimaryClipDescription"));
        addHook(new ReplaceLastPkgHook("hasPrimaryClip"));
        addHook(new ReplaceLastPkgHook("addPrimaryClipChangedListener"));
        addHook(new ReplaceLastPkgHook("removePrimaryClipChangedListener"));
        addHook(new ReplaceLastPkgHook("hasClipboardText"));
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookClipboardBinder initHookObject() {
        return new HookClipboardBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("clipboard");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("clipboard") != getHookObject();
    }
}
