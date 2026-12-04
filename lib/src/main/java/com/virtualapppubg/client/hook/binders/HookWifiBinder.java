package com.virtualapppubg.client.hook.binders;

import android.net.wifi.IWifiManager;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookWifiBinder extends HookBinder<IWifiManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IWifiManager mo0createInterface(IBinder iBinder) {
        return IWifiManager.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("wifi");
    }
}
