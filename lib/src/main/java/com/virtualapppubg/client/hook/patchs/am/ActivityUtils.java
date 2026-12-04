package com.virtualapppubg.client.hook.patchs.am;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.IBinder;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.internal.u2.c;
import com.virtualapppubg.internal.z2.a;

class ActivityUtils {
    private static boolean addFlagIfExist(int i, Intent intent, Intent intent2) {
        if (!isContainFlag(intent, i)) {
            return false;
        }
        intent2.addFlags(i);
        return true;
    }

    private static boolean isContainFlag(Intent intent, int i) {
        return (intent.getFlags() & i) != 0;
    }

    private static void removeFlag(Intent intent, int i) {
        intent.setFlags((~i) & intent.getFlags());
    }

    public static boolean replaceIntent(IBinder iBinder, Object[] objArr, int i) {
        ActivityInfo activityInfo;
        Intent intent = (Intent) objArr[i];
        if (intent != null) {
            a.W0(intent);
        }
        ActivityInfo activityInfoResolveActivityInfo = VirtualCore.getCore().resolveActivityInfo(intent);
        if (activityInfoResolveActivityInfo == null) {
            return true;
        }
        if (intent != null && intent.getComponent() == null) {
            intent.setClassName(activityInfoResolveActivityInfo.packageName, activityInfoResolveActivityInfo.name);
        }
        if (!VirtualCore.getCore().isAppInstalled(activityInfoResolveActivityInfo.packageName)) {
            return true;
        }
        VRedirectActRequest vRedirectActRequest = new VRedirectActRequest(activityInfoResolveActivityInfo, intent.getFlags());
        vRedirectActRequest.fromHost = !VirtualCore.getCore().isVAppProcess();
        vRedirectActRequest.resultTo = iBinder;
        VActRedirectResult vActRedirectResultN = c.c.n(vRedirectActRequest);
        if (vActRedirectResultN == null || (activityInfo = vActRedirectResultN.stubActInfo) == null) {
            return false;
        }
        a.g0(activityInfoResolveActivityInfo);
        Intent intent2 = new Intent();
        intent2.setClassName(activityInfo.packageName, activityInfo.name);
        intent2.setFlags(vActRedirectResultN.flags);
        intent2.putExtra("V.Extra.TargetIntent", intent);
        intent2.putExtra("V.Extra.StubActivityInfo", activityInfo);
        intent2.putExtra("V.Extra.TargetActivityInfo", activityInfoResolveActivityInfo);
        objArr[i] = intent2;
        return true;
    }
}
