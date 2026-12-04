package com.virtualapppubg.client.hook.patchs.am;

import android.os.Build;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

public class Hook_GetHistoricalProcessExitReasons extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getHistoricalProcessExitReasons";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (Build.VERSION.SDK_INT < 30) {
            return null;
        }
        try {
            return Class.forName("android.content.pm.ParceledListSlice").getConstructor(List.class).newInstance(Collections.emptyList());
        } catch (Throwable unused) {
            return null;
        }
    }
}
