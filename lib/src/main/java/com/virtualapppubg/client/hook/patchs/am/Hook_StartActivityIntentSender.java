package com.virtualapppubg.client.hook.patchs.am;

import android.content.Intent;
import android.util.Log;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.c;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Method;

public class Hook_StartActivityIntentSender extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "startActivityIntentSender";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        try {
            String strGeCurrentPackage = VClientImpl.getClient().geCurrentPackage();
            if (strGeCurrentPackage != null && !h.t(strGeCurrentPackage)) {
                c.c.o(strGeCurrentPackage);
                if (objArr != null && method != null) {
                    Class<?>[] parameterTypes = method.getParameterTypes();
                    int i = 0;
                    while (true) {
                        if (i >= parameterTypes.length) {
                            i = -1;
                            break;
                        }
                        if (parameterTypes[i] == Intent.class) {
                            break;
                        }
                        i++;
                    }
                    if (i != -1 && i < objArr.length) {
                        Intent intent = (Intent) objArr[i];
                        if (intent == null) {
                            intent = new Intent();
                            objArr[i] = intent;
                        }
                        intent.putExtra("V.Extra.Caller", a.x(strGeCurrentPackage));
                        Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivityIntentSender: injected caller=" + strGeCurrentPackage + " into fillInIndex=" + i);
                    }
                }
            }
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivityIntentSender error", th);
        }
        return super.onHook(obj, method, objArr);
    }
}
