package com.virtualapppubg.client.hook.patchs.am;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.stub.KeepService;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.internal.u2.c;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

class Hook_GetIntentSender extends Hook_BaseStartActivity {
    private Intent redirectIntentSender(int i, Intent intent) {
        ActivityInfo activityInfoResolveActivityInfo;
        ActivityInfo activityInfo;
        Intent intent2 = null;
        if (i != 2) {
            if (i != 4 || (activityInfoResolveActivityInfo = VirtualCore.getCore().resolveActivityInfo(intent)) == null || !isAppPkg(activityInfoResolveActivityInfo.packageName)) {
                return null;
            }
            Intent intent3 = new Intent(getHostContext(), (Class<?>) KeepService.class);
            intent3.putExtra("V.Extra.Flags", i);
            intent3.putExtra("V.Extra.Intent", intent);
            intent3.putExtra("V.Extra.What", 5);
            return intent3;
        }
        ActivityInfo activityInfoResolveActivityInfo2 = VirtualCore.getCore().resolveActivityInfo(intent);
        if (activityInfoResolveActivityInfo2 != null && isAppPkg(activityInfoResolveActivityInfo2.packageName)) {
            if (intent.getComponent() == null) {
                intent.setComponent(new ComponentName(activityInfoResolveActivityInfo2.packageName, activityInfoResolveActivityInfo2.name));
            }
            VRedirectActRequest vRedirectActRequest = new VRedirectActRequest(activityInfoResolveActivityInfo2, intent.getFlags());
            vRedirectActRequest.fromHost = false;
            vRedirectActRequest.resultTo = null;
            VActRedirectResult vActRedirectResultN = c.c.n(vRedirectActRequest);
            if (vActRedirectResultN != null && (activityInfo = vActRedirectResultN.stubActInfo) != null) {
                intent2 = new Intent();
                intent2.setClassName(activityInfo.packageName, activityInfo.name);
                intent2.setFlags(vActRedirectResultN.flags);
                intent2.putExtra("V.Extra.TargetIntent", intent);
                intent2.putExtra("V.Extra.StubActivityInfo", activityInfo);
                intent2.putExtra("V.Extra.TargetActivityInfo", activityInfoResolveActivityInfo2);
                String strGeCurrentPackage = VClientImpl.getClient().geCurrentPackage();
                if (strGeCurrentPackage == null) {
                    strGeCurrentPackage = activityInfoResolveActivityInfo2.packageName;
                }
                intent2.putExtra("V.Extra.Caller", a.x(strGeCurrentPackage));
            }
        }
        return intent2;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getIntentSender";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_BaseStartActivity, com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr != null && objArr.length > 1 && objArr[1] instanceof String) {
            String creator = (String) objArr[1];
            if (isAppPkg(creator) || !getHostPkg().equals(creator)) {
                objArr[1] = getHostPkg();
            }
        }
        if (objArr != null && objArr.length > 0) {
            a.J(objArr);
        }
        int intentIndex = -1;
        if (objArr != null) {
            for (int k = 0; k < objArr.length; k++) {
                if ((objArr[k] instanceof Intent) || (objArr[k] instanceof Intent[])) {
                    intentIndex = k;
                    break;
                }
            }
        }
        int type = (objArr != null && objArr.length > 0 && objArr[0] instanceof Number) ? ((Number) objArr[0]).intValue() : 0;
        if (intentIndex != -1) {
            Object target = objArr[intentIndex];
            boolean redirected = false;
            if (target instanceof Intent) {
                Intent intent = (Intent) target;
                Intent redirect = redirectIntentSender(type, intent);
                if (redirect != null) {
                    objArr[intentIndex] = redirect;
                    redirected = true;
                } else if (type == 1 && intent.getPackage() != null && (isAppPkg(intent.getPackage()) || !getHostPkg().equals(intent.getPackage()))) {
                    intent.setPackage(getHostPkg());
                }
            } else if (target instanceof Intent[]) {
                Intent[] intents = (Intent[]) target;
                for (int k = intents.length - 1; k >= 0; k--) {
                    Intent intent2 = intents[k];
                    Intent redirect2 = redirectIntentSender(type, intent2);
                    if (redirect2 != null) {
                        intents[k] = redirect2;
                        redirected = true;
                    } else if (type == 1 && intent2.getPackage() != null && (isAppPkg(intent2.getPackage()) || !getHostPkg().equals(intent2.getPackage()))) {
                        intent2.setPackage(getHostPkg());
                    }
                }
            }
            // Service senders are re-targeted at the stub: make the flags FLAG_UPDATE_CURRENT.
            if (redirected && type == 4) {
                for (int k = 0; k < objArr.length; k++) {
                    if ((objArr[k] instanceof Integer) && k > intentIndex) {
                        objArr[k] = PendingIntent.FLAG_UPDATE_CURRENT;
                        break;
                    }
                }
                objArr[0] = 4;
            }
        }
        try {
            return method.invoke(obj, objArr);
        } catch (SecurityException unused) {
            return null;
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof SecurityException) {
                return null;
            }
            throw e.getCause();
        }
    }
}
