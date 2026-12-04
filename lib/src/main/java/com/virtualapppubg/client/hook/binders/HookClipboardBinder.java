package com.virtualapppubg.client.hook.binders;

import android.content.IClipboard;
import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookClipboardBinder extends HookBinder<IClipboard> {
    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IClipboard mo0createInterface(IBinder iBinder) {
        return IClipboard.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("clipboard");
    }
}
