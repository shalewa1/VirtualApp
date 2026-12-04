package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.HookBinder;
import miui.security.ISecurityManager;

public class HookMIUISecurityBinder extends HookBinder<ISecurityManager> {
    public static final String MIUI_SECURITY_SERVICE = "miui.security.SecurityManager";
    public static final String SECURITY_SERVICE = "security";

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        IBinder service = ServiceManager.getService(SECURITY_SERVICE);
        return service == null ? ServiceManager.getService(MIUI_SECURITY_SERVICE) : service;
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public ISecurityManager mo0createInterface(IBinder iBinder) {
        return ISecurityManager.Stub.asInterface(iBinder);
    }
}
