package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.os.IBinder;
import android.os.ServiceManager;
import com.android.internal.appwidget.IAppWidgetService;
import com.virtualapppubg.client.hook.base.HookBinder;

@TargetApi(21)
public class HookAppWidgetBinder extends HookBinder<IAppWidgetService> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("appwidget");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IAppWidgetService mo0createInterface(IBinder iBinder) {
        return IAppWidgetService.Stub.asInterface(iBinder);
    }
}
