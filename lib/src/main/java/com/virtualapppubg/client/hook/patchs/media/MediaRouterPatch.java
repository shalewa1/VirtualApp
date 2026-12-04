package com.virtualapppubg.client.hook.patchs.media;

import android.media.IMediaRouterService;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookMediaRouterBinder;

public class MediaRouterPatch extends PatchObject<IMediaRouterService, HookMediaRouterBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookMediaRouterBinder initHookObject() {
        return new HookMediaRouterBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("media_router");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("media_router") != getHookObject();
    }
}
