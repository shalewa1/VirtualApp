package com.virtualapppubg.client.hook.patchs.am;

import android.content.pm.UserInfo;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

public class Hook_GetCurrentUser extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getCurrentUser";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        try {
            return new UserInfo(0, "user", 1);
        } catch (Throwable unused) {
            return null;
        }
    }
}
