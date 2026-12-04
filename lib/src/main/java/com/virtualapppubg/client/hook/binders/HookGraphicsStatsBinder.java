package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.ServiceManager;
import android.view.IGraphicsStats;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookGraphicsStatsBinder extends HookBinder<IGraphicsStats> {
    public static final String SERVICE_NAME = "graphicsstats";

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService(SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IGraphicsStats mo0createInterface(IBinder iBinder) {
        return IGraphicsStats.Stub.asInterface(iBinder);
    }
}
