package com.virtualapppubg.client.hook.patchs.pm;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.w2.j;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class Hook_QueryIntentActivities extends Hook {
    private static boolean isFacebookNativeApp(String str) {
        if (str == null) {
            return false;
        }
        return "com.facebook.katana".equals(str) || "com.facebook.wakizashi".equals(str) || "com.facebook.lite".equals(str) || "com.facebook.orca".equals(str);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "queryIntentActivities";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws IllegalAccessException, InvocationTargetException {
        ActivityInfo activityInfo;
        e eVar = e.d;
        Intent intent = (Intent) objArr[0];
        String str = (String) objArr[1];
        Object obj2 = objArr[2];
        List listD = eVar.d(intent, str, obj2 instanceof Number ? ((Number) obj2).intValue() : 0);
        if (isServiceProcess()) {
            if (!j.d(method)) {
                return listD;
            }
            if (listD == null) {
                listD = Collections.emptyList();
            }
            return j.a(method, listD);
        }
        Object objInvoke = method.invoke(obj, objArr);
        List listC = j.c(objInvoke);
        if (listC == null) {
            listC = new ArrayList();
        }
        if (listD != null && !listD.isEmpty()) {
            listC.addAll(listD);
        }
        if (isAppProcess() && !listC.isEmpty()) {
            for (int size = listC.size() - 1; size >= 0; size--) {
                ResolveInfo resolveInfo = (ResolveInfo) listC.get(size);
                if (resolveInfo != null && (activityInfo = resolveInfo.activityInfo) != null && isFacebookNativeApp(activityInfo.packageName) && !VirtualCore.getCore().isAppInstalled(resolveInfo.activityInfo.packageName)) {
                    listC.remove(size);
                }
            }
        }
        if (objInvoke != null && (listD == null || listD.isEmpty())) {
            return objInvoke;
        }
        if (j.d(method)) {
            Object objA = j.a(method, listC);
            if (objA != null) {
                return objA;
            }
            if (objInvoke != null) {
                return objInvoke;
            }
        }
        return listC;
    }
}
