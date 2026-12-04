package com.virtualapppubg.client.hook.binders;

import android.os.Build;
import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;

public class HookMountServiceBinder extends HookBinder<IInterface> {
    public static final String SERVICE_NAME = "mount";

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IInterface mo0createInterface(IBinder iBinder) {
        if (iBinder == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                return (IInterface) Class.forName("android.os.storage.IStorageManager$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinder);
            } catch (Throwable unused) {
            }
        }
        try {
            return (IInterface) Class.forName("android.os.storage.IMountService$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinder);
        } catch (Throwable unused2) {
            return null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        IBinder service = ServiceManager.getService("storage");
        return service == null ? ServiceManager.getService(SERVICE_NAME) : service;
    }
}
