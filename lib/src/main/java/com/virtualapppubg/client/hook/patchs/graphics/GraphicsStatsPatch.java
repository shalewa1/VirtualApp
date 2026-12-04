package com.virtualapppubg.client.hook.patchs.graphics;

import android.os.ServiceManager;
import android.view.IGraphicsStats;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookGraphicsStatsBinder;

@Patch({Hook_RequestBufferForProcess.class})
public class GraphicsStatsPatch extends PatchObject<IGraphicsStats, HookGraphicsStatsBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookGraphicsStatsBinder initHookObject() {
        return new HookGraphicsStatsBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService(HookGraphicsStatsBinder.SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService(HookGraphicsStatsBinder.SERVICE_NAME) != getHookObject();
    }
}
