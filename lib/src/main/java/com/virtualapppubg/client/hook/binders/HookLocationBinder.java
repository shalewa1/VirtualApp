package com.virtualapppubg.client.hook.binders;

import android.location.ILocationManager;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookLocationBinder extends HookBinder<ILocationManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public ILocationManager mo0createInterface(IBinder iBinder) {
        return ILocationManager.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("location");
    }
}
