package com.virtualapppubg.client.hook.patchs.job;

import android.annotation.TargetApi;
import android.app.job.IJobScheduler;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookJobBinder;

@TargetApi(21)
@Patch({Hook_Schedule.class})
public class JobPatch extends PatchObject<IJobScheduler, HookJobBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookJobBinder initHookObject() {
        return new HookJobBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("jobscheduler");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("jobscheduler");
    }
}
