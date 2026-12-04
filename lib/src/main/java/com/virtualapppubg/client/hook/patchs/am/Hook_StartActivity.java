package com.virtualapppubg.client.hook.patchs.am;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.IBinder;
import android.util.Log;
import com.android.internal.content.ReferrerIntent;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.internal.u2.a;
import com.virtualapppubg.internal.u2.c;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.internal.w2.i;
import java.io.File;
import java.lang.reflect.Method;
import java.util.Collections;

class Hook_StartActivity extends Hook_BaseStartActivity {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        return super.beforeHook(obj, method, objArr);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "startActivity";
    }

    
    
    
    
    
    
    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_BaseStartActivity, com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        int i2;
        String str;
        String str2 = "V.Extra.Caller";
        boolean zIsAppInstalled;
        String str3 = "V.Extra.TargetActivityInfo";
        String str4 = "V.Extra.StubActivityInfo";
        int intExtra;
        VActRedirectResult vActRedirectResultN;
        ActivityInfo activityInfoX;
        a aVarD;
        String strGeCurrentPackage;
        super.onHook(obj, method, objArr);
        int iM0 = com.virtualapppubg.internal.z2.a.m0(Intent.class, objArr);
        if (iM0 == -1) {
            return method.invoke(obj, objArr);
        }
        // resultTo search, as in the smali. First try objArr[iM0 + 2]. If that is not an IBinder,
        // take the first IBinder found from iM0 + 1 onwards. If none is found, the token slot

        // searched, and it read objArr[length] when the Intent was the last argument.)
        int i3 = iM0 + 2;
        IBinder iBinder = null;
        int i = i3;
        if (i3 < objArr.length && objArr[i3] instanceof IBinder) {
            iBinder = (IBinder) objArr[i3];
        } else {
            for (int j = iM0 + 1; j < objArr.length; j++) {
                if (objArr[j] instanceof IBinder) {
                    iBinder = (IBinder) objArr[j];
                    i = j;
                    break;
                }
            }
        }
        Intent intent = (Intent) objArr[iM0];
        if (intent != null) {
            com.virtualapppubg.internal.z2.a.W0(intent);
        }
        Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity ENTER: targetIntent=" + intent + " resultTo=" + iBinder);
        i2 = iM0;
        str = "";
        if (intent != null) {
            if (intent.getComponent() != null && intent.getComponent().getClassName().contains("StubActivity")) {
                return method.invoke(obj, objArr);
            }
            try {
                intent.removeExtra("V.Extra.TargetActivityInfo");
                intent.removeExtra("V.Extra.TargetIntent");
                intent.removeExtra("V.Extra.StubActivityInfo");
                intent.removeExtra("V.Extra.Caller");
            } catch (Throwable unused) {
            }
            Uri data = intent.getData();
            if (data != null) {
                String string = data.toString();
                if (string.contains("xls.cgi") || string.contains("13.113.125.63") || string.contains("pubgnewstate_support") || string.contains("reason=")) {
                    Log.e("VIRTUALAPPPUBG_SEC", "Suppressed security warning/exit web intent: ".concat(string));
                    return 0;
                }
            }
            // Account/sync settings redirect, as in the smali. Only an action that contains
            // "accountsettings", or that equals SYNC_SETTINGS or ACCOUNT_SYNC_SETTINGS, or a
            // component class name that contains "accountsettings", opens the host's sync settings.
            // Both cases share one try block. If it throws, control falls through to

            // swallowed ordinary guest startActivity calls.)
            String action = intent.getAction();
            ComponentName component = intent.getComponent();
            String className = component != null ? component.getClassName() : "";
            boolean toSync = (action != null && (action.contains("accountsettings")
                    || action.equals("android.settings.SYNC_SETTINGS")
                    || action.equals("android.settings.ACCOUNT_SYNC_SETTINGS")))
                    || className.contains("accountsettings");
            if (toSync) {
                try {
                    Intent intent2 = new Intent("android.settings.SYNC_SETTINGS");
                    intent2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    VirtualCore.getCore().getContext().startActivity(intent2);
                    return 0;
                } catch (Throwable ignored) {
                    // Fall through to resolveActivityInfo, as in the APK.
                }
            }
        }
        ActivityInfo activityInfoResolveActivityInfo = VirtualCore.getCore().resolveActivityInfo(intent);
        Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity: targetActInfo=" + activityInfoResolveActivityInfo);
        if (activityInfoResolveActivityInfo == null) {
            Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity: targetActInfo is null, calling original method!");
            return method.invoke(obj, objArr);
        }
        if (intent.getComponent() == null) {
            intent.setClassName(activityInfoResolveActivityInfo.packageName, activityInfoResolveActivityInfo.name);
        }
        Log.e("VIRTUALAPPPUBG_ACT", "Step B: component=" + intent.getComponent());
        String str5 = activityInfoResolveActivityInfo.packageName;
        try {
            zIsAppInstalled = VirtualCore.getCore().isAppInstalled(str5);
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_ACT", "Step C isAppInstalled error: ", th);
            zIsAppInstalled = false;
        }
        if (!zIsAppInstalled && (strGeCurrentPackage = VClientImpl.getClient().geCurrentPackage()) != null && strGeCurrentPackage.equals(str5)) {
            zIsAppInstalled = true;
        }
        Log.e("VIRTUALAPPPUBG_ACT", "Step C: installed=" + zIsAppInstalled);
        if (!zIsAppInstalled) {
            Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity: " + str5 + " not installed in virtualapppubg, calling original method!");
            return method.invoke(obj, objArr);
        }
        if ("com.android.vending".equals(str5)) {
            try {
                Context context = VirtualCore.getCore().getContext();
                if (context != null) {
                    str3 = "V.Extra.TargetActivityInfo";
                    try {
                        File file = new File(context.getFilesDir(), "adding_google_account.flag");
                        StringBuilder sb = new StringBuilder();
                        str4 = "V.Extra.StubActivityInfo";
                        try {
                            sb.append("/data/data/");
                            sb.append(context.getPackageName());
                            sb.append("/adding_google_account.flag");
                            File file2 = new File(sb.toString());
                            if (file.exists() || file2.exists()) {
                                return 0;
                            }
                        } catch (Throwable unused3) {
                        }
                    } catch (Throwable unused4) {
                        str4 = "V.Extra.StubActivityInfo";
                    }
                } else {
                    str4 = "V.Extra.StubActivityInfo";
                    str3 = "V.Extra.TargetActivityInfo";
                }
            } catch (Throwable unused5) {
            }
        } else {
            str4 = "V.Extra.StubActivityInfo";
            str3 = "V.Extra.TargetActivityInfo";
        }
        try {
            intExtra = intent.getIntExtra("virtualapppubg_clone_id", 0);
        } catch (Throwable th2) {
            Log.e("VIRTUALAPPPUBG_ACT", "Step D getIntExtra error: ", th2);
            intExtra = 0;
        }
        Log.e("VIRTUALAPPPUBG_ACT", "Step D: cloneId=" + intExtra);
        VRedirectActRequest vRedirectActRequest = new VRedirectActRequest(activityInfoResolveActivityInfo, intent.getFlags());
        try {
            vRedirectActRequest.fromHost = !VirtualCore.getCore().isVAppProcess();
        } catch (Throwable th3) {
            Log.e("VIRTUALAPPPUBG_ACT", "isVAppProcess error: ", th3);
        }
        vRedirectActRequest.resultTo = iBinder;
        vRedirectActRequest.cloneId = intExtra;
        Log.e("VIRTUALAPPPUBG_ACT", "Step E: calling redirectTargetActivity for " + activityInfoResolveActivityInfo.name);
        try {
            vActRedirectResultN = c.g().n(vRedirectActRequest);
        } catch (Throwable th4) {
            Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity: redirectTargetActivity threw exception: ", th4);
            vActRedirectResultN = null;
        }
        StringBuilder sb2 = new StringBuilder("Step F: redirect result=");
        sb2.append(vActRedirectResultN);
        sb2.append((vActRedirectResultN == null || vActRedirectResultN.stubActInfo == null) ? str : " stub=" + vActRedirectResultN.stubActInfo.name);
        Log.e("VIRTUALAPPPUBG_ACT", sb2.toString());
        if (vActRedirectResultN == null || vActRedirectResultN.justReturn) {
            return 0;
        }
        if (vActRedirectResultN.newIntentToken != null) {
            try {
                com.virtualapppubg.internal.w2.i.d(com.virtualapppubg.internal.w2.i.a(vActRedirectResultN.targetClient), Collections.singletonList(new ReferrerIntent(intent, str5)), vActRedirectResultN.newIntentToken);
            } catch (Throwable unused6) {
            }
            return 0;
        }
        IBinder iBinder2 = vActRedirectResultN.replaceToken;
        if (iBinder2 != null && i < objArr.length) {
            objArr[i] = iBinder2;
        }
        ActivityInfo activityInfo = vActRedirectResultN.stubActInfo;
        if (activityInfo == null) {
            Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity: selectStubActInfo is null!");
            return method.invoke(obj, objArr);
        }
        if (iBinder != null) {
            activityInfoX = c.g().c(iBinder);
            if (activityInfoX == null && (aVarD = c.g().d(iBinder)) != null) {
                activityInfoX = aVarD.a;
            }
        } else {
            activityInfoX = null;
        }
        if (activityInfoX == null && VClientImpl.getClient().geCurrentPackage() != null) {
            activityInfoX = com.virtualapppubg.internal.z2.a.x(VClientImpl.getClient().geCurrentPackage());
        }
        if (activityInfoX != null && activityInfoX.applicationInfo == null) {
            ApplicationInfo applicationInfo = new ApplicationInfo();
            activityInfoX.applicationInfo = applicationInfo;
            applicationInfo.packageName = activityInfoX.packageName;
        }
        Intent intent4 = new Intent();
        intent4.setClassName(activityInfo.packageName, activityInfo.name);
        intent4.setFlags(vActRedirectResultN.flags);
        intent4.putExtra("virtualapppubg_clone_id", intExtra);
        intent4.putExtra("V.Extra.TargetIntent", intent);
        intent4.putExtra(str4, activityInfo);
        intent4.putExtra(str3, activityInfoResolveActivityInfo);
        if (activityInfoX != null) {
            intent4.putExtra(str2, activityInfoX);
            if (!h.t(activityInfoX.packageName)) {
                try {
                    c.g().o(activityInfoX.packageName);
                } catch (Throwable unused7) {
                }
            }
        }
        objArr[i2] = intent4;
        int i4 = i2;
        for (int i5 = 0; i5 < i4; i5++) {
            Object obj4 = objArr[i5];
            if (obj4 instanceof String) {
                if (VirtualCore.getCore().isAppInstalled((String) obj4)) {
                    objArr[i5] = VirtualCore.getCore().getHostPkg();
                    break;
                }
            }
        }
        Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity INVOKING: stub=" + activityInfo.name + " stubIntent=" + intent4);
        try {
            Object objInvoke = method.invoke(obj, objArr);
            Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity SUCCESS: res=" + objInvoke);
            return objInvoke;
        } catch (Throwable th5) {
            Log.e("VIRTUALAPPPUBG_ACT", "Hook_StartActivity FAILED with exception: ", th5);
            throw th5;
        }
    }
}
