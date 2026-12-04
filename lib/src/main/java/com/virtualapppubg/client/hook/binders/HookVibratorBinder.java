package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.IVibratorService;
import android.os.ServiceManager;
import android.util.Log;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.Method;

public class HookVibratorBinder extends HookBinder<IVibratorService> {
    private static final String TAG = "HookVibratorBinder";

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        if (objArr != null && objArr.length > 0) {
            HookUtils.replaceAppPkg(objArr);
        }
        try {
            return super.onInvoke(obj, method, objArr);
        } catch (SecurityException e) {
            Log.w(TAG, "Intercepted Vibrator SecurityException in " + method.getName() + ": " + e.getMessage());
            Class<?> returnType = method.getReturnType();
            if (returnType == Boolean.TYPE) {
                return Boolean.FALSE;
            }
            return returnType == Integer.TYPE ? 0 : null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("vibrator");
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IVibratorService mo0createInterface(IBinder iBinder) {
        return IVibratorService.Stub.asInterface(iBinder);
    }
}
