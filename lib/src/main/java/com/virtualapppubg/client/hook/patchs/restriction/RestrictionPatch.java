package com.virtualapppubg.client.hook.patchs.restriction;

import android.annotation.TargetApi;
import android.content.IRestrictionsManager;
import android.os.Bundle;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.base.ReplaceCallingPkgHook;
import com.virtualapppubg.client.hook.binders.HookRestrictionBinder;
import java.lang.reflect.Method;

@TargetApi(21)
public class RestrictionPatch extends PatchObject<IRestrictionsManager, HookRestrictionBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public void applyHooks() {
        super.applyHooks();
        addHook(new ReplaceCallingPkgHook("getApplicationRestrictions") { // from class: com.virtualapppubg.client.hook.patchs.restriction.RestrictionPatch.1
            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    return super.onHook(obj, method, objArr);
                } catch (Throwable unused) {
                    return new Bundle();
                }
            }
        });
        addHook(new ReplaceCallingPkgHook("notifyPermissionResponse") { // from class: com.virtualapppubg.client.hook.patchs.restriction.RestrictionPatch.2
            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    return super.onHook(obj, method, objArr);
                } catch (Throwable unused) {
                    return null;
                }
            }
        });
        addHook(new ReplaceCallingPkgHook("requestPermission") { // from class: com.virtualapppubg.client.hook.patchs.restriction.RestrictionPatch.3
            @Override // com.virtualapppubg.client.hook.base.Hook
            public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
                try {
                    return super.onHook(obj, method, objArr);
                } catch (Throwable unused) {
                    return null;
                }
            }
        });
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookRestrictionBinder initHookObject() {
        return new HookRestrictionBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("restrictions");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        HookRestrictionBinder hookObject = getHookObject();
        return (hookObject == null || hookObject.getBaseBinder() == null || ServiceManager.getService("restrictions") == hookObject) ? false : true;
    }
}
