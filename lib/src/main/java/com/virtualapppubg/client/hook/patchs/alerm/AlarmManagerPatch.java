package com.virtualapppubg.client.hook.patchs.alerm;

import android.app.IAlarmManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookAlarmBinder;

@Patch({Hook_Set.class})
public class AlarmManagerPatch extends PatchObject<IAlarmManager, HookAlarmBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookAlarmBinder initHookObject() {
        return new HookAlarmBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("alarm");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("alarm");
    }
}
