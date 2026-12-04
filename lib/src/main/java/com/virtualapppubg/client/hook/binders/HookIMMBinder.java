package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.os.IBinder;
import android.os.ServiceManager;
import com.android.internal.view.IInputMethodManager;
import com.virtualapppubg.client.hook.base.HookBinder;

@TargetApi(16)
public class HookIMMBinder extends HookBinder<IInputMethodManager> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("input_method");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IInputMethodManager mo0createInterface(IBinder iBinder) {
        return IInputMethodManager.Stub.asInterface(iBinder);
    }
}
