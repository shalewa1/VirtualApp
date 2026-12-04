package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.media.IMediaRouterService;
import android.os.IBinder;
import android.os.ServiceManager;
import android.util.Log;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookBinder;
import java.lang.reflect.Method;

@TargetApi(16)
public class HookMediaRouterBinder extends HookBinder<IMediaRouterService> {
    private static final String TAG = "HookMediaRouterBinder";

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IMediaRouterService mo0createInterface(IBinder iBinder) {
        return IMediaRouterService.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        if (objArr != null) {
            String hostPkg = VirtualCore.getCore().getHostPkg();
            for (int i = 0; i < objArr.length; i++) {
                Object obj2 = objArr[i];
                if (obj2 instanceof String) {
                    String str = (String) obj2;
                    if ("registerClientAsUser".equals(method.getName()) && i == 1) {
                        objArr[i] = hostPkg;
                    } else if ("registerClientGroupId".equals(method.getName()) && i == 1) {
                        objArr[i] = hostPkg;
                    } else if (VirtualCore.getCore().isAppInstalled(str)) {
                        objArr[i] = hostPkg;
                    }
                }
            }
        }
        try {
            return super.onInvoke(obj, method, objArr);
        } catch (SecurityException e) {
            Log.w(TAG, "Intercepted MediaRouter SecurityException in " + method.getName() + ": " + e.getMessage());
            Class<?> returnType = method.getReturnType();
            if (returnType == Boolean.TYPE) {
                return Boolean.FALSE;
            }
            return returnType == Integer.TYPE ? 0 : null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("media_router");
    }
}
