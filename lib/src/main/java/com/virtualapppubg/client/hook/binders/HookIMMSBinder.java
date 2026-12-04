package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.ServiceManager;
import com.android.internal.telephony.IMms;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookIMMSBinder extends HookBinder<IMms> {
    public static final String SERVICE_NAME = "imms";

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService(SERVICE_NAME);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IMms mo0createInterface(IBinder iBinder) {
        return IMms.Stub.asInterface(iBinder);
    }
}
