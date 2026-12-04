package com.virtualapppubg.internal.p2;

import android.content.pm.ApplicationInfo;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.w2.n;

public abstract class g {
    public static String a;
    public static String b;

    static {
        new Handler(Looper.getMainLooper());
    }

    public static void a(RemoteException remoteException) {
        Log.e("VIRTUALAPPPUBG_VRT", "VirtualRuntime.crash in proc=" + b + " pid=" + Process.myPid(), remoteException);
        if (!VirtualCore.getCore().isMainProcess()) {
            Process.killProcess(Process.myPid());
        }
        throw new RuntimeException(remoteException);
    }

    public static void b(String str, ApplicationInfo applicationInfo) {
        if (a == null) {
            a = applicationInfo.packageName;
        }
        b = str;
        try {
            // Process.setArgV0(String) is hidden; the APK calls it directly.
            java.lang.reflect.Method setArgV0 = Process.class.getDeclaredMethod("setArgV0", String.class);
            setArgV0.setAccessible(true);
            setArgV0.invoke(null, str);
        } catch (Throwable unused) {
        }
        try {
            com.virtualapppubg.internal.z2.b.k("android.ddm.DdmHandleAppName").m("mAppName", str);
        } catch (Throwable unused2) {
        }
        try {
            n.a(applicationInfo.packageName, applicationInfo.dataDir, str);
        } catch (Throwable unused3) {
        }
    }
}
