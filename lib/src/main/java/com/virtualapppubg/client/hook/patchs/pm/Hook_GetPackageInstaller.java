package com.virtualapppubg.client.hook.patchs.pm;

import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.IPackageInstaller;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import com.virtualapppubg.helper.proto.InstallResult;
import com.virtualapppubg.internal.z2.a;
import com.virtualapppubg.service.IAppManager;
import com.virtualapppubg.service.interfaces.IAppObserver;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FilenameFilter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * IPackageManager.getPackageInstaller(): client-side emulation of PackageInstaller sessions for
 * virtual apps (e.g. the virtual Play Store). Session data is staged in
 * {@code <hostCache>/va_session_<id>}; commit installs the base APK into the virtual environment
 * through {@link VirtualCore#installApp(String, int)} and reports the result through the
 * caller's IntentSender, the registered SessionCallbacks and the PACKAGE_ADDED broadcasts.
 */
class Hook_GetPackageInstaller extends Hook {
    private static final String TAG = "Hook_GetPackageInstaller";
    private static final Map<Integer, SessionRecord> sSessions = new ConcurrentHashMap<>();
    private static final List<Object> sCallbacks = new CopyOnWriteArrayList<>();
    private static final Set<Integer> sCompletedSessions = Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());
    private static boolean sObserverRegistered = false;

    /** One staged session: id, target package (if known), staging dir, live FileBridges. */
    public static class SessionRecord {
        public final int a;
        public final String b;
        public final File c;
        public final CopyOnWriteArrayList<Object> d = new CopyOnWriteArrayList<>();

        public SessionRecord(int i, String str, File file) {
            this.a = i;
            this.b = str;
            this.c = file;
        }
    }

    /**
     * Opens {@code file} for writing and, when android.os.FileBridge is available, returns the
     * bridge's client socket (the way the framework's own sessions hand out write fds).
     */
    public static ParcelFileDescriptor createBridgePfd(SessionRecord sessionRecord, File file) throws FileNotFoundException {
        ParcelFileDescriptor target = ParcelFileDescriptor.open(file,
                ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE);
        try {
            Class<?> bridgeClass = Class.forName("android.os.FileBridge");
            Object bridge = bridgeClass.newInstance();
            boolean targetSet;
            try {
                bridgeClass.getMethod("setTargetFile", ParcelFileDescriptor.class).invoke(bridge, target);
                targetSet = true;
            } catch (Throwable unused) {
                targetSet = false;
            }
            if (!targetSet) {
                try {
                    bridgeClass.getMethod("setTargetFile", FileDescriptor.class).invoke(bridge, target.getFileDescriptor());
                } catch (Throwable unused2) {
                    return target;
                }
            }
            bridgeClass.getMethod("start").invoke(bridge);
            Object client = bridgeClass.getMethod("getClientSocket").invoke(bridge);
            if (sessionRecord != null) {
                sessionRecord.d.add(bridge);
            }
            if (client instanceof ParcelFileDescriptor) {
                return (ParcelFileDescriptor) client;
            }
            if (client instanceof FileDescriptor) {
                return ParcelFileDescriptor.dup((FileDescriptor) client);
            }
        } catch (Throwable unused3) {
        }
        return target;
    }

    /** Marks sessions finished when their package shows up through IAppObserver.onNewApp. */
    public static synchronized void ensureAppObserver() {
        if (sObserverRegistered) {
            return;
        }
        try {
            IAppManager service = VirtualCore.getCore().getService();
            if (service != null) {
                service.registerObserver(new IAppObserver.Stub() {
                    @Override // com.virtualapppubg.service.interfaces.IAppObserver
                    public void onNewApp(String str) {
                        try {
                            File mapping = new File(VirtualCore.getCore().getContext().getCacheDir(), "va_pkg_to_session_" + str);
                            if (!mapping.exists()) {
                                return;
                            }
                            String value = readSmallFile(mapping);
                            if (value == null) {
                                return;
                            }
                            int sessionId = Integer.parseInt(value);
                            sCompletedSessions.add(sessionId);
                            notifySessionFinished(sessionId, true);
                        } catch (Throwable unused) {
                        }
                    }

                    @Override // com.virtualapppubg.service.interfaces.IAppObserver
                    public void onRemoveApp(String str) {
                    }
                });
                sObserverRegistered = true;
            }
        } catch (Throwable unused) {
        }
    }

    private static String readSmallFile(File file) throws Exception {
        FileInputStream in = new FileInputStream(file);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[100];
            int read;
            while ((read = in.read(buffer, 0, 100)) > 0) {
                out.write(buffer, 0, read);
            }
            byte[] bytes = out.toByteArray();
            return bytes.length > 0 ? new String(bytes, "UTF-8").trim() : null;
        } finally {
            in.close();
        }
    }

    /** Session commit: runs on the "VA-InstallerSessionCommit" thread. */
    public static void handleCommit(final SessionRecord sessionRecord, final IntentSender intentSender, final Object obj) {
        new Thread(new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                try {
                    commit(sessionRecord, intentSender);
                } catch (Throwable th) {
                    sendInstallStatus(intentSender, sessionRecord.a, sessionRecord.b, PackageInstaller.STATUS_FAILURE, th.getMessage());
                    notifySessionFinished(sessionRecord.a, false);
                } finally {
                    sessionRecord.d.clear();
                    a.B(sessionRecord.c);
                    sSessions.remove(sessionRecord.a);
                    if (obj != null) {
                        try {
                            obj.getClass().getMethod("close").invoke(obj);
                        } catch (Throwable unused) {
                        }
                    }
                }
            }
        }, "VA-InstallerSessionCommit").start();
    }

    private static void commit(SessionRecord sessionRecord, IntentSender intentSender) throws Exception {
        try {
            Thread.sleep(300L);
        } catch (InterruptedException unused) {
        }
        File stageDir = sessionRecord.c;
        // Files written without an extension are renamed to .apk when they are zip archives.
        File[] staged = stageDir.listFiles();
        if (staged != null) {
            for (File file : staged) {
                String lower = file.getName().toLowerCase();
                if (!file.isFile() || lower.endsWith(".apk") || lower.endsWith(".dm") || lower.endsWith(".txt") || lower.endsWith(".json")) {
                    continue;
                }
                FileInputStream in = null;
                try {
                    in = new FileInputStream(file);
                    byte[] magic = new byte[2];
                    if (in.read(magic) == 2 && magic[0] == 'P' && magic[1] == 'K') {
                        file.renameTo(new File(stageDir, file.getName() + ".apk"));
                    }
                } catch (Throwable unused2) {
                } finally {
                    if (in != null) {
                        try {
                            in.close();
                        } catch (Throwable unused3) {
                        }
                    }
                }
            }
        }
        File[] apks = stageDir.listFiles(new FilenameFilter() {
            @Override // java.io.FilenameFilter
            public boolean accept(File dir, String name) {
                return name.endsWith(".apk");
            }
        });
        String packageName = sessionRecord.b;
        int sessionId = sessionRecord.a;
        if (apks == null || apks.length == 0) {
            sendInstallStatus(intentSender, sessionId, packageName, PackageInstaller.STATUS_FAILURE, "No APK files found in session");
            notifySessionFinished(sessionId, false);
            return;
        }
        // Base APK: base.apk, else a name containing "base", else the largest non-config/non-split
        // APK, else the largest APK.
        File base = null;
        for (File apk : apks) {
            String lower = apk.getName().toLowerCase();
            if ("base.apk".equals(lower) || lower.contains("base")) {
                base = apk;
                break;
            }
        }
        if (base == null) {
            for (File apk : apks) {
                String lower = apk.getName().toLowerCase();
                if (lower.startsWith("config.") || lower.startsWith("split_")) {
                    continue;
                }
                if (base == null || apk.length() > base.length()) {
                    base = apk;
                }
            }
        }
        if (base == null) {
            for (File apk : apks) {
                if (base == null || apk.length() > base.length()) {
                    base = apk;
                }
            }
        }
        InstallResult result = VirtualCore.getCore().installApp(base.getAbsolutePath(), InstallStrategy.UPDATE_IF_EXIST);
        boolean success = result != null && result.isSuccess;
        if (result != null && result.packageName != null) {
            packageName = result.packageName;
        }
        if (!success) {
            String error = (result != null && result.error != null) ? result.error : "Install failed";
            sendInstallStatus(intentSender, sessionId, packageName, PackageInstaller.STATUS_FAILURE, error);
            notifySessionFinished(sessionId, false);
            return;
        }
        sCompletedSessions.add(sessionId);
        Context context = VirtualCore.getCore().getContext();
        try {
            new File(context.getCacheDir(), "va_completed_session_" + sessionId).createNewFile();
        } catch (Throwable unused4) {
        }
        int uid = Process.myUid();
        try {
            PackageInfo packageInfo = VirtualCore.getCore().getPackageManager().getPackageInfo(packageName, 0);
            if (packageInfo != null && packageInfo.applicationInfo != null) {
                uid = packageInfo.applicationInfo.uid;
            }
        } catch (Throwable unused5) {
        }
        try {
            Intent added = packageAddedIntent("Virtual.android.intent.action.PACKAGE_ADDED", packageName, uid, result.isUpdate);
            added.setPackage(VirtualCore.getCore().getHostPkg());
            context.sendBroadcast(added);
        } catch (Throwable unused6) {
        }
        try {
            Intent added = packageAddedIntent(Intent.ACTION_PACKAGE_ADDED, packageName, uid, result.isUpdate);
            added.setPackage("com.android.vending");
            context.sendBroadcast(added);
        } catch (Throwable unused7) {
        }
        try {
            Intent updated = new Intent("android.content.pm.action.SESSION_UPDATED");
            updated.putExtra(PackageInstaller.EXTRA_PACKAGE_NAME, packageName);
            updated.putExtra(PackageInstaller.EXTRA_SESSION_ID, sessionId);
            updated.putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_SUCCESS);
            updated.putExtra(PackageInstaller.EXTRA_STATUS_MESSAGE, "Session installed");
            updated.putExtra("android.content.pm.extra.LEGACY_STATUS", 1);
            updated.setPackage("com.android.vending");
            context.sendBroadcast(updated);
        } catch (Throwable unused8) {
        }
        try {
            Intent committed = new Intent(PackageInstaller.ACTION_SESSION_COMMITTED);
            committed.putExtra(PackageInstaller.EXTRA_SESSION_ID, sessionId);
            committed.setPackage("com.android.vending");
            context.sendBroadcast(committed);
        } catch (Throwable unused9) {
        }
        sendInstallStatus(intentSender, sessionId, packageName, PackageInstaller.STATUS_SUCCESS, "Session installed");
        notifySessionFinished(sessionId, true);
    }

    private static Intent packageAddedIntent(String action, String packageName, int uid, boolean replacing) {
        Intent intent = new Intent(action);
        intent.setData(Uri.fromParts("package", packageName, null));
        intent.putExtra(Intent.EXTRA_UID, uid);
        intent.putExtra(Intent.EXTRA_REPLACING, replacing);
        intent.putExtra("android.intent.extra.user_handle", 0);
        intent.putExtra("android.intent.extra.USER_HANDLE", 0);
        return intent;
    }

    public static boolean isSessionCompletedOnDisk(int i) {
        try {
            return new File(VirtualCore.getCore().getContext().getCacheDir(), "va_completed_session_" + i).exists();
        } catch (Throwable unused) {
            return false;
        }
    }

    /** Invokes onSessionProgressChanged(1.0)/onSessionFinished on every registered SessionCallback. */
    public static void notifySessionFinished(int i, boolean z) {
        for (Object callback : sCallbacks) {
            if (z) {
                try {
                    callback.getClass().getMethod("onSessionProgressChanged", Integer.TYPE, Float.TYPE).invoke(callback, i, 1.0f);
                } catch (Throwable unused) {
                }
            }
            try {
                callback.getClass().getMethod("onSessionFinished", Integer.TYPE, Boolean.TYPE).invoke(callback, i, z);
            } catch (Throwable unused2) {
            }
        }
    }

    /** Delivers the PackageInstaller status extras to the committer's IntentSender. */
    public static void sendInstallStatus(IntentSender intentSender, int i, String str, int i2, String str2) {
        if (intentSender == null) {
            return;
        }
        try {
            Intent status = new Intent();
            status.putExtra(PackageInstaller.EXTRA_PACKAGE_NAME, str);
            status.putExtra(PackageInstaller.EXTRA_SESSION_ID, i);
            status.putExtra(PackageInstaller.EXTRA_STATUS, i2);
            status.putExtra(PackageInstaller.EXTRA_STATUS_MESSAGE, str2);
            status.putExtra("android.content.pm.extra.LEGACY_STATUS", i2 == PackageInstaller.STATUS_SUCCESS ? 1 : -1);
            try {
                Object target = intentSender.getClass().getMethod("getTarget").invoke(intentSender);
                if (target != null) {
                    Object am;
                    try {
                        am = Class.forName("android.app.ActivityManager").getMethod("getService").invoke(null);
                    } catch (Throwable unused) {
                        am = null;
                    }
                    if (am == null) {
                        try {
                            am = Class.forName("android.app.ActivityManagerNative").getMethod("getDefault").invoke(null);
                        } catch (Throwable unused2) {
                        }
                    }
                    if (am != null) {
                        for (Method method : am.getClass().getMethods()) {
                            if ("getIntentForIntentSender".equals(method.getName()) && method.getParameterTypes().length == 1) {
                                Intent original = (Intent) method.invoke(am, target);
                                if (original != null) {
                                    Intent copy = new Intent(original);
                                    copy.putExtras(status);
                                    copy.setPackage(VirtualCore.getCore().getHostPkg());
                                    VirtualCore.getCore().getContext().sendBroadcast(copy);
                                }
                                break;
                            }
                        }
                    }
                }
            } catch (Throwable unused3) {
            }
            intentSender.sendIntent(VirtualCore.getCore().getContext(), 0, status, new IntentSender.OnFinished() {
                @Override // android.content.IntentSender.OnFinished
                public void onSendFinished(IntentSender intentSender2, Intent intent, int i3, String str3, Bundle bundle) {
                }
            }, null);
        } catch (Throwable unused4) {
        }
    }

    /** Rejects session file names that would escape the staging directory. */
    private static File stagedFile(SessionRecord sessionRecord, Object name) {
        String fileName = (String) name;
        if (fileName == null || fileName.isEmpty() || fileName.contains("/") || fileName.contains("\\")
                || ".".equals(fileName) || "..".equals(fileName)) {
            throw new IllegalArgumentException("Invalid session file name: " + fileName);
        }
        return new File(sessionRecord.c, fileName);
    }

    private static void clearDataLoaderParams(Object params) {
        if (params == null) {
            return;
        }
        try {
            for (Class<?> cls = params.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
                for (Field field : cls.getDeclaredFields()) {
                    if ("dataLoaderParams".equals(field.getName())) {
                        try {
                            field.setAccessible(true);
                            field.set(params, null);
                        } catch (Throwable unused) {
                        }
                    }
                }
            }
        } catch (Throwable unused2) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getPackageInstaller";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        ensureAppObserver();
        final IPackageInstaller installer = (IPackageInstaller) method.invoke(obj, objArr);
        if (installer == null) {
            return null;
        }
        return Proxy.newProxyInstance(installer.getClass().getClassLoader(), new Class[]{IPackageInstaller.class}, new InvocationHandler() {
            @Override // java.lang.reflect.InvocationHandler
            public Object invoke(Object proxy, Method method2, Object[] args) throws Throwable {
                String name = method2.getName();
                if ("createSession".equals(name)) {
                    return createSession(installer, method2, args);
                }
                if ("openSession".equals(name)) {
                    return openSession(installer, method2, args);
                }
                if ("abandonSession".equals(name)) {
                    if (args != null && args.length > 0 && args[0] instanceof Integer) {
                        SessionRecord removed = sSessions.remove((Integer) args[0]);
                        if (removed != null) {
                            a.B(removed.c);
                        }
                    }
                    return method2.invoke(installer, args);
                }
                if ("registerCallback".equals(name)) {
                    if (args != null && args.length > 0 && args[0] != null) {
                        sCallbacks.add(args[0]);
                        ensureAppObserver();
                    }
                } else if ("unregisterCallback".equals(name)) {
                    if (args != null && args.length > 0 && args[0] != null) {
                        sCallbacks.remove(args[0]);
                    }
                } else if ("getMySessions".equals(name)) {
                    HookUtils.replaceFirstAppPkg(args);
                } else if ("getSessionInfo".equals(name)) {
                    return getSessionInfo(installer, method2, args);
                }
                return method2.invoke(installer, args);
            }
        });
    }

    private static Object createSession(IPackageInstaller installer, Method method, Object[] args) throws Throwable {
        String packageName = null;
        if (args != null && args.length > 0 && args[0] != null) {
            try {
                Field appPackageName = args[0].getClass().getDeclaredField("appPackageName");
                appPackageName.setAccessible(true);
                packageName = (String) appPackageName.get(args[0]);
            } catch (Throwable unused) {
            }
            // Incremental (data loader) installs cannot be staged in the virtual environment.
            clearDataLoaderParams(args[0]);
        }
        HookUtils.replaceFirstAppPkg(args);
        int sessionId;
        try {
            sessionId = (Integer) method.invoke(installer, args);
        } catch (Throwable th) {
            if (args != null && args.length > 0) {
                clearDataLoaderParams(args[0]);
            }
            try {
                sessionId = (Integer) method.invoke(installer, args);
            } catch (Throwable th2) {
                if ((th2 instanceof InvocationTargetException) && th2.getCause() != null) {
                    throw th2.getCause();
                }
                throw th2;
            }
        }
        try {
            Context context = VirtualCore.getCore().getContext();
            File stageDir = new File(context.getCacheDir(), "va_session_" + sessionId);
            if (!stageDir.exists()) {
                stageDir.mkdirs();
            }
            if (packageName != null) {
                try {
                    a.g1(packageName.getBytes("UTF-8"), new File(stageDir, "va_pkg.txt"));
                    a.g1(String.valueOf(sessionId).getBytes("UTF-8"), new File(context.getCacheDir(), "va_pkg_to_session_" + packageName));
                } catch (Throwable unused2) {
                }
            }
            sSessions.put(sessionId, new SessionRecord(sessionId, packageName, stageDir));
        } catch (Throwable unused3) {
        }
        return sessionId;
    }

    private static Object openSession(IPackageInstaller installer, Method method, Object[] args) throws Throwable {
        final int sessionId = (Integer) args[0];
        final Object realSession = method.invoke(installer, args);
        SessionRecord record = sSessions.get(sessionId);
        if (record == null) {
            // Session created by an earlier process: recover it from the staging directory.
            try {
                Context context = VirtualCore.getCore().getContext();
                File stageDir = new File(context.getCacheDir(), "va_session_" + sessionId);
                if (stageDir.exists() && stageDir.isDirectory()) {
                    File pkgFile = new File(stageDir, "va_pkg.txt");
                    String packageName = pkgFile.exists() ? readSmallFile(pkgFile) : null;
                    if (packageName != null) {
                        try {
                            a.g1(String.valueOf(sessionId).getBytes("UTF-8"), new File(context.getCacheDir(), "va_pkg_to_session_".concat(packageName)));
                        } catch (Throwable unused) {
                        }
                    }
                    record = new SessionRecord(sessionId, packageName, stageDir);
                    sSessions.put(sessionId, record);
                }
            } catch (Throwable unused2) {
            }
        }
        if (record == null || realSession == null) {
            return realSession;
        }
        final SessionRecord session = record;
        return Proxy.newProxyInstance(installer.getClass().getClassLoader(), realSession.getClass().getInterfaces(), new InvocationHandler() {
            @Override // java.lang.reflect.InvocationHandler
            public Object invoke(Object proxy, Method method2, Object[] args2) throws Throwable {
                String name = method2.getName();
                if ("openWrite".equals(name)) {
                    File file = stagedFile(session, args2[0]);
                    if (file.exists()) {
                        file.delete();
                    }
                    return createBridgePfd(session, file);
                }
                if ("openRead".equals(name)) {
                    return ParcelFileDescriptor.open(stagedFile(session, args2[0]), ParcelFileDescriptor.MODE_READ_ONLY);
                }
                if ("getNames".equals(name)) {
                    String[] names = session.c.list();
                    return names != null ? names : new String[0];
                }
                if ("fsync".equals(name) || "close".equals(name)) {
                    return null;
                }
                if ("commit".equals(name)) {
                    IntentSender sender = null;
                    if (args2 != null) {
                        for (Object arg : args2) {
                            if (arg instanceof IntentSender) {
                                sender = (IntentSender) arg;
                                break;
                            }
                        }
                    }
                    handleCommit(session, sender, realSession);
                    return null;
                }
                if ("abandon".equals(name)) {
                    session.d.clear();
                    a.B(session.c);
                    sSessions.remove(sessionId);
                    try {
                        return method2.invoke(realSession, args2);
                    } catch (Throwable unused) {
                        return null;
                    }
                }
                return method2.invoke(realSession, args2);
            }
        });
    }

    /** Reports sessions installed into the virtual environment as committed and complete. */
    private static Object getSessionInfo(IPackageInstaller installer, Method method, Object[] args) {
        Object info;
        try {
            info = method.invoke(installer, args);
        } catch (Throwable unused) {
            info = null;
        }
        if (args == null || args.length <= 0 || !(args[0] instanceof Integer)) {
            return info;
        }
        int sessionId = (Integer) args[0];
        if (!sCompletedSessions.contains(sessionId) && !isSessionCompletedOnDisk(sessionId)) {
            return info;
        }
        if (info == null) {
            try {
                info = PackageInstaller.SessionInfo.class.newInstance();
                setField(info, "sessionId", sessionId);
            } catch (Throwable unused2) {
            }
        }
        if (info != null) {
            setField(info, "progress", 1.0f);
            setField(info, "isSealed", true);
            setField(info, "isCommitted", true);
            setField(info, "isActive", false);
        }
        return info;
    }

    private static void setField(Object target, String name, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Throwable unused) {
        }
    }

    /** VirtualCore.installApp flags (see VAppManagerService). */
    private static final class InstallStrategy {
        static final int UPDATE_IF_EXIST = 4;
    }
}
