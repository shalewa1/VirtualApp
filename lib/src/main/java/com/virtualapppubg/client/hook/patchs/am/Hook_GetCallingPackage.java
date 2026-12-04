package com.virtualapppubg.client.hook.patchs.am;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.IBinder;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.env.HackServiceConnection;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.u2.a;
import com.virtualapppubg.internal.u2.c;
import com.virtualapppubg.internal.w2.h;
import java.lang.reflect.Method;

class Hook_GetCallingPackage extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getCallingPackage";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        a aVarD;
        Intent intent;
        String str;
        String str2;
        String str3;
        IBinder iBinder = (IBinder) objArr[0];
        c cVar = c.c;
        ActivityInfo activityInfoE = cVar.e(iBinder);
        if ((activityInfoE == null || ((str3 = activityInfoE.packageName) != null && h.t(str3))) && (aVarD = cVar.d(iBinder)) != null && (intent = aVarD.b) != null) {
            activityInfoE = (ActivityInfo) intent.getParcelableExtra("V.Extra.Caller");
        }
        if (activityInfoE == null || ((str2 = activityInfoE.packageName) != null && h.t(str2))) {
            try {
                activityInfoE = cVar.e(null);
            } catch (Throwable unused) {
            }
        }
        if (activityInfoE != null && (str = activityInfoE.packageName) != null && !h.t(str)) {
            return activityInfoE.packageName;
        }
        String lastGamePkg = HackServiceConnection.getLastGamePkg();
        if (lastGamePkg != null && !h.t(lastGamePkg)) {
            return lastGamePkg;
        }
        String strGeCurrentPackage = VClientImpl.getClient().geCurrentPackage();
        return (strGeCurrentPackage == null || h.t(strGeCurrentPackage)) ? method.invoke(obj, objArr) : strGeCurrentPackage;
    }
}
