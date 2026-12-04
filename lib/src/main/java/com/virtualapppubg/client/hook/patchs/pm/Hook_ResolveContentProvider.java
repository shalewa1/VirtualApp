package com.virtualapppubg.client.hook.patchs.pm;

import android.content.pm.ProviderInfo;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.v2.b;
import java.lang.reflect.Method;

class Hook_ResolveContentProvider extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "resolveContentProvider";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ProviderInfo providerInfoF;
        String str = (String) objArr[0];
        Object obj2 = objArr[1];
        int iIntValue = obj2 instanceof Number ? ((Number) obj2).intValue() : 0;
        String hostPkg = getHostPkg();
        if (str != null && (str.equals(b.c()) || (hostPkg != null && str.startsWith(hostPkg)))) {
            return method.invoke(obj, objArr);
        }
        try {
            providerInfoF = e.d.f(str, iIntValue);
        } catch (Throwable unused) {
            providerInfoF = null;
        }
        return providerInfoF != null ? providerInfoF : method.invoke(obj, objArr);
    }
}
