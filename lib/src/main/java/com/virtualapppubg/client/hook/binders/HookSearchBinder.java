package com.virtualapppubg.client.hook.binders;

import android.app.ISearchManager;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookSearchBinder extends HookBinder<ISearchManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public ISearchManager mo0createInterface(IBinder iBinder) {
        return ISearchManager.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("search");
    }
}
