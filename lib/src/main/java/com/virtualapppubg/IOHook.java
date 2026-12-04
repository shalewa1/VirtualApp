package com.virtualapppubg;

/**
 * IO hook facade.
 */
public class IOHook {
    static {
        try {
            System.loadLibrary("virtualapppubg");
            a = true;
        } catch (Throwable t) {
            android.util.Log.w("IOHook", "libvirtualapppubg.so load failed: " + t);
            a = false;
        }
    }

    /** True when libvirtualapppubg.so loaded successfully. */
    public static volatile boolean a = false;

    public static void disablePointerTagging() {
        if (a) {
            try {
                nativeDisablePointerTagging();
            } catch (Throwable unused) {
            }
        }
    }

    public static String getRedirectedPath(String str) {
        return str;
    }

    public static void hook() {
    }

    public static void hookNative() {
    }

    public static boolean isLoaded() {
        return a;
    }

    /** Native: disables ARM MTE pointer tagging for the current process (registered by libvirtualapppubg.so). */
    public static native void nativeDisablePointerTagging();

    public static int onGetCallingUid(int i) {
        return i;
    }

    public static void onKillProcess(int i, int i2) {
    }

    public static void redirect(String str, String str2) {
    }

    public static String restoreRedirectedPath(String str) {
        return str;
    }
}
