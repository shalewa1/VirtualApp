package com.virtualapppubg.client.hook.patchs.dropbox;

import android.os.ServiceManager;
import com.android.internal.os.IDropBoxManagerService;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ResultStaticHook;
import com.virtualapppubg.client.hook.binders.HookDropBoxBinder;

public class DropBoxManagerPatch extends PatchObject<IDropBoxManagerService, HookDropBoxBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ResultStaticHook("getNextEntry", null));
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookDropBoxBinder initHookObject() {
        return new HookDropBoxBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("dropbox");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("dropbox");
    }
}
