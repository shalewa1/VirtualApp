package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.os.IBinder;
import android.os.ServiceManager;
import com.android.internal.app.IAppOpsService;
import com.virtualapppubg.client.hook.base.HookBinder;

@TargetApi(19)
public class HookAppOpsBinder extends HookBinder<IAppOpsService> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("appops");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IAppOpsService mo0createInterface(IBinder iBinder) {
        return IAppOpsService.Stub.asInterface(iBinder);
    }
}
