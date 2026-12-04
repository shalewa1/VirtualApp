package com.virtualapppubg.client.hook.patchs.shortcut;

import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookShortcutBinder;

public class ShortcutManagerPatch extends PatchObject<IInterface, HookShortcutBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookShortcutBinder initHookObject() {
        return new HookShortcutBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        if (getHookObject() == null || getHookObject().getBaseBinder() == null) {
            return;
        }
        getHookObject().injectService("shortcut");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return ServiceManager.getService("shortcut") != getHookObject();
    }
}
