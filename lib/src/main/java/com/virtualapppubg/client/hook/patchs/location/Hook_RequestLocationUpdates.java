package com.virtualapppubg.client.hook.patchs.location;

import android.location.LocationRequest;
import com.virtualapppubg.client.hook.base.ApiLimit;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

@ApiLimit(start = 23)
public class Hook_RequestLocationUpdates extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        // The APK calls the (hidden) LocationRequest.setHideFromAppOps(false) directly.
        if (objArr[0] instanceof LocationRequest) {
            try {
                Method setHideFromAppOps = LocationRequest.class.getDeclaredMethod("setHideFromAppOps", Boolean.TYPE);
                setHideFromAppOps.setAccessible(true);
                setHideFromAppOps.invoke(objArr[0], Boolean.FALSE);
            } catch (Throwable unused) {
            }
        }
        return super.beforeHook(obj, method, objArr);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "requestLocationUpdates";
    }
}
