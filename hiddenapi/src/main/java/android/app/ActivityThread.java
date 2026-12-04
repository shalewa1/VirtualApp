package android.app;

import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageManager;
import android.content.res.CompatibilityInfo;
import android.os.Handler;

/**
 * Compile-time stub of the hidden framework class (not packaged). Every member declared here
 * must keep the exact AOSP descriptor, because the app binds to the real class at runtime.
 */
public final class ActivityThread {
    public static ActivityThread currentActivityThread() {
        throw new RuntimeException("Stub!");
    }

    public static IPackageManager getPackageManager() {
        throw new RuntimeException("Stub!");
    }

    public String getProcessName() {
        throw new RuntimeException("Stub!");
    }

    public Instrumentation getInstrumentation() {
        throw new RuntimeException("Stub!");
    }

    public ApplicationThread getApplicationThread() {
        throw new RuntimeException("Stub!");
    }

    public final LoadedApk getPackageInfoNoCheck(ApplicationInfo ai, CompatibilityInfo compatInfo) {
        throw new RuntimeException("Stub!");
    }

    public final LoadedApk peekPackageInfo(String packageName, boolean includeCode) {
        throw new RuntimeException("Stub!");
    }

    /** Hidden binder implementation of {@link IApplicationThread}. */
    private abstract static class ApplicationThread extends IApplicationThread.Stub {
    }

    /** Hidden main-thread handler; only compile-time constants are referenced. */
    public static class H extends Handler {
        public static final int BIND_APPLICATION = 110;
        public static final int EXECUTE_TRANSACTION = 159;
    }
}
