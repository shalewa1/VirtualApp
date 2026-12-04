package android.os;

import java.util.Map;

/** Compile-time stub of the hidden framework class (not packaged). */
public final class ServiceManager {
    private static Map<String, IBinder> sCache;

    public static IBinder getService(String name) {
        throw new RuntimeException("Stub!");
    }

    public static IBinder checkService(String name) {
        throw new RuntimeException("Stub!");
    }

    public static void addService(String name, IBinder service) {
        throw new RuntimeException("Stub!");
    }

    public static String[] listServices() {
        throw new RuntimeException("Stub!");
    }
}
