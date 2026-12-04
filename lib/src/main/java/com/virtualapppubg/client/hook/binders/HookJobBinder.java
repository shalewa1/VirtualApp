package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.app.job.IJobScheduler;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

@TargetApi(21)
public class HookJobBinder extends HookBinder<IJobScheduler> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IJobScheduler mo0createInterface(IBinder iBinder) {
        return IJobScheduler.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("jobscheduler");
    }
}
