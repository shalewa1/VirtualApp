package com.virtualapppubg.client.hook.patchs.power;

import android.os.IPowerManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceLastPkgHook;
import com.virtualapppubg.client.hook.base.ReplaceSequencePkgHook;
import com.virtualapppubg.client.hook.binders.HookPowerBinder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class PowerManagerPatch extends PatchObject<IPowerManager, HookPowerBinder> {
    
    public Object onHandleError(InvocationTargetException invocationTargetException) throws Throwable {
        if (invocationTargetException.getCause() instanceof SecurityException) {
            return 0;
        }
        throw invocationTargetException.getCause();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceSequencePkgHook("acquireWakeLock", 2) { // from class: com.virtualapppubg.client.hook.patchs.power.PowerManagerPatch.1
            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    return super.onHook(obj, method, objArr);
                } catch (InvocationTargetException e) {
                    return PowerManagerPatch.this.onHandleError(e);
                }
            }
        });
        addHook(new ReplaceLastPkgHook("acquireWakeLockWithUid") { // from class: com.virtualapppubg.client.hook.patchs.power.PowerManagerPatch.2
            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    return super.onHook(obj, method, objArr);
                } catch (InvocationTargetException e) {
                    return PowerManagerPatch.this.onHandleError(e);
                }
            }
        });
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookPowerBinder initHookObject() {
        return new HookPowerBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("power");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("power") != getHookObject();
    }
}
