package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.hardware.display.IDisplayManager;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

@TargetApi(17)
public class HookDisplayManagerBinder extends HookBinder<IDisplayManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IDisplayManager mo0createInterface(IBinder iBinder) {
        return IDisplayManager.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("display");
    }
}
