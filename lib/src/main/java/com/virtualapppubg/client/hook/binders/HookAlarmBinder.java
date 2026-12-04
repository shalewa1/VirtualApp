package com.virtualapppubg.client.hook.binders;

import android.app.IAlarmManager;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookAlarmBinder extends HookBinder<IAlarmManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IAlarmManager mo0createInterface(IBinder iBinder) {
        return IAlarmManager.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("alarm");
    }
}
