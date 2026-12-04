package com.virtualapppubg.client.hook.patchs.pm;

import android.annotation.SuppressLint;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Process;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Method;
import java.util.Arrays;

@SuppressLint({"PackageManagerGetSignatures"})
class Hook_CheckSignatures extends Hook {
    private static boolean isGoogleOrGmsPackage(String str) {
        if (str == null) {
            return false;
        }
        return h.t(str) || "com.google.android.play.games".equals(str) || "com.google.android.apps.play.games".equals(str);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "checkSignatures";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        int iIntValue;
        int iIntValue2;
        if (objArr.length >= 2 && (objArr[0] instanceof String) && (objArr[1] instanceof String)) {
            PackageManager pm = VirtualCore.getPM();
            String str = (String) objArr[0];
            String str2 = (String) objArr[1];
            try {
                PackageInfo packageInfo = pm.getPackageInfo(str, 64);
                PackageInfo packageInfo2 = pm.getPackageInfo(str2, 64);
                Signature[] signatureArr = packageInfo.signatures;
                Signature[] signatureArr2 = packageInfo2.signatures;
                if (a.o0(signatureArr)) {
                    return !a.o0(signatureArr2) ? -1 : 1;
                }
                if (a.o0(signatureArr2)) {
                    return -2;
                }
                if (!Arrays.equals(signatureArr, signatureArr2) && (!isGoogleOrGmsPackage(str) || !isGoogleOrGmsPackage(str2))) {
                    return -3;
                }
                return 0;
            } catch (Throwable unused) {
            }
        }
        if (objArr.length >= 2) {
            Object obj2 = objArr[0];
            if ((obj2 instanceof Number) && (objArr[1] instanceof Number) && ((iIntValue = ((Number) obj2).intValue()) == (iIntValue2 = ((Number) objArr[1]).intValue()) || iIntValue == Process.myUid() || iIntValue2 == Process.myUid())) {
                return 0;
            }
        }
        return method.invoke(obj, objArr);
    }
}
