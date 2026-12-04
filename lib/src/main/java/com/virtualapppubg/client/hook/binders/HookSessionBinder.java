package com.virtualapppubg.client.hook.binders;

import android.annotation.TargetApi;
import android.media.session.ISessionManager;
import android.os.IBinder;
import android.os.ServiceManager;
import android.util.Log;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.Method;

@TargetApi(21)
public class HookSessionBinder extends HookBinder<ISessionManager> {
    private static final String TAG = "HookSessionBinder";

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public ISessionManager mo0createInterface(IBinder iBinder) {
        return ISessionManager.Stub.asInterface(iBinder);
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        if (objArr != null && objArr.length > 0) {
            HookUtils.replaceAppPkg(objArr);
        }
        try {
            return super.onInvoke(obj, method, objArr);
        } catch (SecurityException e) {
            Log.w(TAG, "Intercepted MediaSession SecurityException in " + method.getName() + ": " + e.getMessage());
            Class<?> returnType = method.getReturnType();
            if (returnType == Boolean.TYPE) {
                return Boolean.FALSE;
            }
            return returnType == Integer.TYPE ? 0 : null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("media_session");
    }
}
