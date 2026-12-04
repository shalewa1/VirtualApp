package com.virtualapppubg.client.hook.patchs.search;

import android.annotation.TargetApi;
import android.app.ISearchManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookSearchBinder;

@TargetApi(17)
@Patch({Hook_GetSearchableInfo.class})
public class SearchManagerPatch extends PatchObject<ISearchManager, HookSearchBinder> {
    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookSearchBinder initHookObject() {
        return new HookSearchBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        getHookObject().injectService("search");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getHookObject() != ServiceManager.getService("search");
    }
}
