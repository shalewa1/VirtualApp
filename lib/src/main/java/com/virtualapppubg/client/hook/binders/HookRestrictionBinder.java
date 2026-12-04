package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.content.IRestrictionsManager;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

@TargetApi(21)
public class HookRestrictionBinder extends HookBinder<IRestrictionsManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IRestrictionsManager mo0createInterface(IBinder iBinder) {
        return IRestrictionsManager.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("restrictions");
    }
}
