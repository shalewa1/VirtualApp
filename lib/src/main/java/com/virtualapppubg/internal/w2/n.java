package com.virtualapppubg.internal.w2;

/** Real name: VMRuntimeCompat. */

public abstract class n {
    public static final com.virtualapppubg.internal.z2.b a;

    static {
        com.virtualapppubg.internal.z2.b runtime = null;
        try {
            runtime = com.virtualapppubg.internal.z2.b.k("dalvik.system.VMRuntime").b("getRuntime", new Object[0]);
        } catch (Throwable unused) {
        }
        a = runtime;
    }

    public static void a(String str, String str2, String str3) {
        try {
            a.b("registerAppInfo", str, str2, str3);
        } catch (Throwable unused) {
        }
    }

    public static void b(int i) {
        com.virtualapppubg.internal.z2.b bVar = a;
        if (bVar != null) {
            try {
                bVar.b("setTargetSdkVersion", Integer.valueOf(i));
            } catch (Throwable unused) {
            }
        }
    }
}
