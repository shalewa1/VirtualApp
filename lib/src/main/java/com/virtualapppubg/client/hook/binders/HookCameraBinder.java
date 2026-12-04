package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.hardware.ICameraService;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

@TargetApi(21)
public class HookCameraBinder extends HookBinder<ICameraService> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public ICameraService mo0createInterface(IBinder iBinder) {
        return ICameraService.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("camera");
    }
}
