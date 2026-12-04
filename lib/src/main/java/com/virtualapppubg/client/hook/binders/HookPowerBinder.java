package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.IPowerManager;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookPowerBinder extends HookBinder<IPowerManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("power");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IPowerManager mo0createInterface(IBinder iBinder) {
        return IPowerManager.Stub.asInterface(iBinder);
    }
}
