package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.ServiceManager;
import android.view.IWindowManager;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookWindowManagerBinder extends HookBinder<IWindowManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("window");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IWindowManager mo0createInterface(IBinder iBinder) {
        return IWindowManager.Stub.asInterface(iBinder);
    }
}
