package com.virtualapppubg.client.hook.patchs.media;

import android.media.session.ISessionManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookSessionBinder;

public class MediaSessionPatch extends PatchObject<ISessionManager, HookSessionBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookSessionBinder initHookObject() {
        return new HookSessionBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("media_session");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("media_session") != getHookObject();
    }
}
