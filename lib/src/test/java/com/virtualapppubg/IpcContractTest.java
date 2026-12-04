package com.virtualapppubg;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import org.junit.Test;

/**
 *
 * <p>The expected descriptors and transaction codes were extracted from the proxies in the
 * shipped classes.dex (the R8-renamed Stub.Proxy classes com.virtualapppubg.service.a..d,
 * com.virtualapppubg.service.interfaces.a..d and com.virtualapppubg.client.a). Any drift breaks binder calls
 * between the :x server process, the stub processes and the host UI, so every code is pinned.
 */
public class IpcContractTest {

    private static Map<String, Integer> codes(Object... pairs) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], (Integer) pairs[i + 1]);
        }
        return map;
    }

    /** Reads the (package-private) TRANSACTION_* constants of {@code stubClassName}. */
    private static Map<String, Integer> declaredCodes(String stubClassName) throws Exception {
        Map<String, Integer> result = new TreeMap<>();
        for (Field field : Class.forName(stubClassName).getDeclaredFields()) {
            if (field.getName().startsWith("TRANSACTION_") && Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                result.put(field.getName().substring("TRANSACTION_".length()), field.getInt(null));
            }
        }
        return result;
    }

    private static String descriptor(String className) throws Exception {
        Field field = Class.forName(className).getField("DESCRIPTOR");
        return (String) field.get(null);
    }

    private static void assertContract(String iface, String expectedDescriptor, Map<String, Integer> expected) throws Exception {
        assertEquals(iface + " descriptor", expectedDescriptor, descriptor(iface));
        assertEquals(iface + ".Stub descriptor", expectedDescriptor, descriptor(iface + "$Stub"));
        Map<String, Integer> actual = declaredCodes(iface + "$Stub");
        assertEquals(iface + " transaction codes", new TreeMap<>(expected), actual);
        // AIDL codes are dense: FIRST_CALL_TRANSACTION (1) .. N without gaps or duplicates.
        for (int code = 1; code <= expected.size(); code++) {
            assertTrue(iface + " missing code " + code, actual.containsValue(code));
        }
    }

    @Test
    public void appManager() throws Exception {
        assertContract("com.virtualapppubg.service.IAppManager", "com.virtualapppubg.service.IAppManager", codes(
                "preloadAllApps", 1, "findAppInfo", 2, "installApp", 3, "uninstallApp", 4, "getAllApps", 5,
                "getAppCount", 6, "isAppInstalled", 7, "registerObserver", 8, "unregisterObserver", 9));
    }

    @Test
    public void activityManager() throws Exception {
        assertContract("com.virtualapppubg.service.IActivityManager", "com.virtualapppubg.service.IActivityManager", codes(
                "attachClient", 1, "isAppProcess", 2, "isAppPid", 3, "getAppProcessName", 4,
                "getProcessPkgList", 5, "killAllApps", 6, "killAppByPkg", 7, "killApplicationProcess", 8,
                "dump", 9, "registerProcessObserver", 10, "unregisterProcessObserver", 11,
                "getInitialPackage", 12, "handleApplicationCrash", 13, "appDoneExecuting", 14,
                "redirectTargetActivity", 15, "onActivityCreated", 16, "onActivityResumed", 17,
                "onActivityDestroyed", 18, "getCallingActivity", 19, "getTaskInfo", 20,
                "getPackageForToken", 21, "getActivityInfo", 22, "startService", 23, "stopService", 24,
                "stopServiceToken", 25, "setServiceForeground", 26, "bindService", 27, "unbindService", 28,
                "unbindFinished", 29, "serviceDoneExecuting", 30, "peekService", 31, "publishService", 32,
                "getServices", 33, "publishContentProviders", 34, "getContentProvider", 35,
                "ensureAppBound", 36, "setLastPendingCaller", 37, "getTaskIdForPackage", 38));
    }

    @Test
    public void packageManager() throws Exception {
        assertContract("com.virtualapppubg.service.IPackageManager", "com.virtualapppubg.service.IPackageManager", codes(
                "checkPermission", 1, "getPackageInfo", 2, "getActivityInfo", 3, "activitySupportsIntent", 4,
                "getReceiverInfo", 5, "getServiceInfo", 6, "getProviderInfo", 7, "resolveIntent", 8,
                "queryIntentActivities", 9, "queryIntentReceivers", 10, "resolveService", 11,
                "queryIntentServices", 12, "queryIntentContentProviders", 13, "getInstalledPackages", 14,
                "getInstalledApplications", 15, "getPermissionInfo", 16, "queryPermissionsByGroup", 17,
                "getPermissionGroupInfo", 18, "getAllPermissionGroups", 19, "resolveContentProvider", 20,
                "getApplicationInfo", 21, "queryContentProviders", 22, "queryReceivers", 23,
                "querySharedPackages", 24, "getReceiverIntentFilter", 25));
    }

    @Test
    public void accountManager() throws Exception {
        assertContract("com.virtualapppubg.service.IAccountManager", "com.virtualapppubg.service.IAccountManager", codes(
                "getPassword", 1, "getUserData", 2, "getAuthenticatorTypes", 3, "getAccounts", 4,
                "hasFeatures", 5, "getAccountsByFeatures", 6, "addAccount", 7, "removeAccount", 8,
                "invalidateAuthToken", 9, "peekAuthToken", 10, "setAuthToken", 11, "setPassword", 12,
                "clearPassword", 13, "setUserData", 14, "getAuthToken", 15, "addAcount", 16,
                "updateCredentials", 17, "editProperties", 18, "confirmCredentials", 19, "getAuthTokenLabel", 20));
    }

    @Test
    public void virtualClient() throws Exception {
        assertContract("com.virtualapppubg.client.IVClient", "com.virtualapppubg.client.IVClient", codes(
                "getAppThread", 1, "getToken", 2, "bindApplication", 3, "scheduleCreateService", 4,
                "scheduleBindService", 5, "scheduleUnbindService", 6, "scheduleStopService", 7,
                "scheduleServiceArgs", 8));
    }

    @Test
    public void observersAndFetcher() throws Exception {
        assertContract("com.virtualapppubg.service.interfaces.IAppObserver", "com.virtualapppubg.service.interfaces.IAppObserver",
                codes("onNewApp", 1, "onRemoveApp", 2));
        assertContract("com.virtualapppubg.service.interfaces.IIntentFilterObserver", "com.virtualapppubg.service.interfaces.IIntentFilterObserver",
                codes("filter", 1, "setCallBack", 2, "getCallBack", 3));
        assertContract("com.virtualapppubg.service.interfaces.IProcessObserver", "com.virtualapppubg.service.interfaces.IProcessObserver",
                codes("onProcessCreated", 1, "onProcessDied", 2));
        assertContract("com.virtualapppubg.service.interfaces.IServiceFetcher", "com.virtualapppubg.service.interfaces.IServiceFetcher",
                codes("getService", 1, "addService", 2, "removeService", 3));
    }
}
