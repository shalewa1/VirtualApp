package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.ServiceManager;
import com.android.internal.os.IDropBoxManagerService;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookDropBoxBinder extends HookBinder<IDropBoxManagerService> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("dropbox");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IDropBoxManagerService mo0createInterface(IBinder iBinder) {
        return IDropBoxManagerService.Stub.asInterface(iBinder);
    }
}
