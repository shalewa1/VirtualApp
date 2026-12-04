package com.virtualapppubg.internal.w2;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.IServiceConnection;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageManager;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.os.Bundle;
import android.os.DeadObjectException;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.binders.HookMIUISecurityBinder;
import com.virtualapppubg.client.hook.binders.MockStatsBinder;
import com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch;
import com.virtualapppubg.internal.g.r;
import com.virtualapppubg.internal.t0.o;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.lsposed.hiddenapibypass.HiddenApiBypass;

/**
 * Engine utilities (R8-merged in the APK): binder bundle helpers ("V.Extra.Binder"), native
 * library extraction, process-name lookup, the CrashShield classifier, hidden-API exemption and
 * GMS/Play warm-up helpers.
 */
public abstract class c {
    public static volatile boolean a = false;
    public static volatile String b = null;
    public static volatile long c = 0;
    public static volatile boolean d = false;
    public static final String[][] e = {
            {"com.android.vending", "com.google.android.finsky.services.AdIdListener"},
            {"com.android.vending", "com.google.frameworks.client.data.android.server.play.BackgroundProcessEndpointService"},
            {"com.google.android.gms", "com.google.android.gms.checkin.CheckinService"},
            {"com.google.android.gms", "com.google.android.gms.auth.AccountDataService"}};
    public static volatile boolean f = false;
    public static volatile long g;
    public static Boolean h;

    /** True when {@code view} is drawn over a mostly non-white background (splash detection). */
    public static boolean a(ViewGroup viewGroup, View view) {
        int width = viewGroup.getWidth();
        int height = viewGroup.getHeight();
        boolean z = false;
        if (width > 0 && height > 0) {
            int visibility = view.getVisibility();
            Bitmap bitmap = null;
            try {
                bitmap = Bitmap.createBitmap(16, 32, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                canvas.scale(16.0f / width, 32.0f / height);
                view.setVisibility(View.INVISIBLE);
                viewGroup.draw(canvas);
                int[] pixels = new int[512];
                bitmap.getPixels(pixels, 0, 16, 0, 0, 16, 32);
                int white = 0;
                for (int pixel : pixels) {
                    int red = (pixel >> 16) & 255;
                    int green = (pixel >> 8) & 255;
                    int blue = pixel & 255;
                    if (red > 224 && green > 224 && blue > 224) {
                        white++;
                    }
                }
                z = ((float) white) < 512 * 0.6f;
            } catch (Throwable unused) {
            } finally {
                view.setVisibility(visibility);
                if (bitmap != null) {
                    bitmap.recycle();
                }
            }
        }
        return z;
    }

    /** Forces WebView/Chromium into single-process mode (stub processes cannot spawn renderers). */
    public static void b() {
        try {
            System.setProperty("webview.single_process", "true");
            System.setProperty("chromium.single_process", "true");
            System.setProperty("chromium.no_sandbox", "true");
            Class<?> cls = Class.forName("org.chromium.base.CommandLine");
            if ((Boolean) cls.getMethod("isInitialized").invoke(null)) {
                Object commandLine = cls.getMethod("getInstance").invoke(null);
                Method appendSwitch = cls.getMethod("appendSwitch", String.class);
                appendSwitch.invoke(commandLine, "single-process");
                appendSwitch.invoke(commandLine, "in-process-gpu");
                appendSwitch.invoke(commandLine, "no-sandbox");
            } else {
                cls.getMethod("init", String[].class).invoke(null, (Object) new String[]{"--single-process", "--in-process-gpu", "--no-sandbox"});
            }
        } catch (Throwable unused) {
        }
    }

    /** IServiceConnection.connected() across all framework signatures (4-, 3-, 2-arg, raw transact). */
    public static void c(IServiceConnection iServiceConnection, ComponentName componentName, IBinder iBinder) {
        if (iServiceConnection == null) {
            return;
        }
        Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: name=" + componentName + " service=" + iBinder + " conn=" + iServiceConnection);
        try {
            Class<?> cls = iServiceConnection.getClass();
            for (Method method : cls.getMethods()) {
                if ("connected".equals(method.getName()) && method.getParameterTypes().length == 4) {
                    try {
                        method.setAccessible(true);
                        method.invoke(iServiceConnection, componentName, iBinder, null, Boolean.FALSE);
                        Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: 4-arg SUCCESS via " + method);
                        return;
                    } catch (Throwable th) {
                        Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: 4-arg invoke failed", th);
                    }
                }
            }
            for (Method method : cls.getMethods()) {
                if ("connected".equals(method.getName()) && method.getParameterTypes().length == 3) {
                    try {
                        method.setAccessible(true);
                        method.invoke(iServiceConnection, componentName, iBinder, Boolean.FALSE);
                        Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: 3-arg SUCCESS via " + method);
                        return;
                    } catch (Throwable th) {
                        Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: 3-arg invoke failed", th);
                    }
                }
            }
            for (Method method : cls.getMethods()) {
                if ("connected".equals(method.getName()) && method.getParameterTypes().length == 2) {
                    try {
                        method.setAccessible(true);
                        method.invoke(iServiceConnection, componentName, iBinder);
                        Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: 2-arg SUCCESS via " + method);
                        return;
                    } catch (Throwable th) {
                        Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: 2-arg invoke failed", th);
                    }
                }
            }
            IBinder remote = iServiceConnection.asBinder();
            if (remote == null || !remote.isBinderAlive()) {
                return;
            }
            Parcel data = Parcel.obtain();
            try {
                data.writeInterfaceToken(IServiceConnection.Stub.DESCRIPTOR);
                if (componentName != null) {
                    data.writeInt(1);
                    componentName.writeToParcel(data, 0);
                } else {
                    data.writeInt(0);
                }
                data.writeStrongBinder(iBinder);
                if (k()) {
                    data.writeStrongBinder(null);
                }
                if (Build.VERSION.SDK_INT >= 26) {
                    data.writeInt(0);
                }
                remote.transact(IBinder.FIRST_CALL_TRANSACTION, data, null, IBinder.FLAG_ONEWAY);
            } catch (Throwable unused) {
            }
            data.recycle();
            Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: transactConnected fallback executed");
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_ACC", "ServiceConnectionCompat.connected: general error", th);
        }
    }

    /**
     * Extracts the native libraries of {@code apk} for the best ABI into {@code libDir}.
     * The APK retries the whole operation once if the first attempt throws.
     */
    public static void d(File file, File file2) {
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                HashSet abis = g(file.getAbsolutePath());
                if (abis == null || abis.isEmpty()) {
                    return;
                }
                String[] preferred = Build.SUPPORTED_32_BIT_ABIS;
                com.virtualapppubg.internal.z2.b runtime = n.a;
                if (runtime != null) {
                    try {
                        if ((Boolean) runtime.b("is64Bit", new Object[0]).a) {
                            preferred = Build.SUPPORTED_64_BIT_ABIS;
                        }
                    } catch (Throwable unused) {
                    }
                }
                String abi = null;
                for (String candidate : preferred) {
                    if (abis.contains(candidate)) {
                        abi = candidate;
                        break;
                    }
                }
                if (abi == null) {
                    for (String candidate : Build.SUPPORTED_ABIS) {
                        if (abis.contains(candidate)) {
                            abi = candidate;
                            break;
                        }
                    }
                }
                if (abi != null) {
                    f(file, file2, abi);
                }
                return;
            } catch (Throwable unused2) {
            }
        }
    }

    /**
     * Extracts native libraries for a guest package: from its APK, sibling split APKs, the
     * host-installed copy (if any) and the host's nativeLibraryDir.
     */
    public static void e(File file, File file2, String str) {
        if (!file2.exists()) {
            file2.mkdirs();
        }
        if (file.exists()) {
            d(file, file2);
            File parent = file.getParentFile();
            File[] siblings = parent != null && parent.isDirectory() ? parent.listFiles() : null;
            if (siblings != null) {
                for (File sibling : siblings) {
                    if (sibling.isFile() && sibling.getName().endsWith(".apk") && !sibling.equals(file)) {
                        d(sibling, file2);
                    }
                }
            }
        }
        try {
            PackageInfo packageInfo = null;
            IPackageManager realPM = PackageManagerPatch.getRealPM();
            if (realPM != null && str != null) {
                try {
                    try {
                        packageInfo = (PackageInfo) new com.virtualapppubg.internal.z2.b(realPM).b("getPackageInfo", str, 0, 0).a;
                    } catch (Throwable unused) {
                        packageInfo = (PackageInfo) new com.virtualapppubg.internal.z2.b(realPM).b("getPackageInfo", str, 0L, 0).a;
                    }
                } catch (Throwable unused2) {
                    packageInfo = null;
                }
            }
            if (packageInfo == null && str != null) {
                try {
                    Context context = VirtualCore.getCore().getContext();
                    if (context != null) {
                        packageInfo = context.getPackageManager().getPackageInfo(str, 0);
                    }
                } catch (Throwable unused3) {
                }
            }
            ApplicationInfo applicationInfo = packageInfo != null ? packageInfo.applicationInfo : null;
            if (applicationInfo == null) {
                return;
            }
            if (applicationInfo.sourceDir != null) {
                File source = new File(applicationInfo.sourceDir);
                if (source.exists()) {
                    d(source, file2);
                    File parent = source.getParentFile();
                    File[] siblings = parent != null && parent.isDirectory() ? parent.listFiles() : null;
                    if (siblings != null) {
                        for (File sibling : siblings) {
                            if (sibling.isFile() && sibling.getName().endsWith(".apk") && !sibling.equals(source)) {
                                d(sibling, file2);
                            }
                        }
                    }
                }
            }
            if (applicationInfo.splitSourceDirs != null) {
                for (String split : applicationInfo.splitSourceDirs) {
                    if (split != null) {
                        File splitFile = new File(split);
                        if (splitFile.exists()) {
                            d(splitFile, file2);
                        }
                    }
                }
            }
            if (applicationInfo.nativeLibraryDir != null) {
                File libDir = new File(applicationInfo.nativeLibraryDir);
                File[] libs = libDir.exists() && libDir.isDirectory() ? libDir.listFiles() : null;
                if (libs != null) {
                    for (File lib : libs) {
                        if (lib.getName().endsWith(".so")) {
                            File target = new File(file2, lib.getName());
                            if (!target.exists() || target.length() != lib.length()) {
                                com.virtualapppubg.internal.z2.a.v(lib, target);
                                target.setReadable(true, false);
                                target.setExecutable(true, false);
                            }
                        }
                    }
                }
            }
        } catch (Throwable unused4) {
        }
    }

    /** Extracts lib/{abi}/*.so of {@code apk} into {@code libDir}. Returns 1 on success, 0 on failure. */
    public static int f(File file, File file2, String str) {
        ZipFile zipFile = null;
        try {
            if (!file2.exists()) {
                file2.mkdirs();
            }
            zipFile = new ZipFile(file);
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            byte[] buffer = new byte[8192];
            String prefix = "lib/" + str + "/";
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!name.startsWith(prefix) || !name.endsWith(".so")) {
                    continue;
                }
                File target = new File(file2, name.substring(name.lastIndexOf('/') + 1));
                if (target.exists() && target.length() == entry.getSize()) {
                    continue;
                }
                InputStream in = zipFile.getInputStream(entry);
                FileOutputStream out = null;
                try {
                    out = new FileOutputStream(target);
                    int read;
                    while ((read = in.read(buffer)) > 0) {
                        out.write(buffer, 0, read);
                    }
                    target.setReadable(true, false);
                    target.setExecutable(true, false);
                } finally {
                    try {
                        in.close();
                    } catch (Throwable unused) {
                    }
                    if (out != null) {
                        out.close();
                    }
                }
            }
            return 1;
        } catch (Throwable unused2) {
            return 0;
        } finally {
            if (zipFile != null) {
                try {
                    zipFile.close();
                } catch (Throwable unused3) {
                }
            }
        }
    }

    /** ABIs that have at least one native library inside {@code apkPath}. */
    public static HashSet g(String str) {
        try {
            ZipFile zipFile = new ZipFile(str);
            try {
                Enumeration<? extends ZipEntry> entries = zipFile.entries();
                HashSet<String> abis = new HashSet<>();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    String name = entry.getName();
                    if (!name.contains("../") && name.startsWith("lib/") && !entry.isDirectory() && name.endsWith(".so")) {
                        abis.add(name.substring(name.indexOf("/") + 1, name.lastIndexOf("/")));
                    }
                }
                return abis;
            } finally {
                zipFile.close();
            }
        } catch (Exception unused) {
            return null;
        }
    }

    /** BundleCompat.getBinder(bundle, "V.Extra.Binder"). */
    public static IBinder h(Bundle bundle) {
        return bundle.getBinder("V.Extra.Binder");
    }

    /** Current process name (ActivityThread, Application.getProcessName, /proc/self/cmdline). */
    public static String i() {
        if (b == null) {
            try {
                b = (String) Class.forName("android.app.ActivityThread").getMethod("currentProcessName").invoke(null);
            } catch (Throwable unused) {
                try {
                    b = (String) Class.forName("android.app.Application").getMethod("getProcessName").invoke(null);
                } catch (Throwable unused2) {
                }
            }
            if (b == null) {
                try {
                    BufferedReader reader = new BufferedReader(new FileReader("/proc/self/cmdline"));
                    try {
                        b = reader.readLine();
                        if (b != null) {
                            b = b.trim();
                        }
                    } finally {
                        reader.close();
                    }
                } catch (Throwable unused3) {
                }
            }
            if (b == null) {
                b = "";
            }
        }
        return b;
    }

    /** Installs the stats-service mock, single-process WebView and the CrashShield (once). */
    public static synchronized void j() {
        try {
            MockStatsBinder.install();
        } catch (Throwable unused) {
        }
        try {
            b();
        } catch (Throwable unused2) {
        }
        if (a) {
            return;
        }
        try {
            Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler(new r(previous));
            new Handler(Looper.getMainLooper()).post(new com.virtualapppubg.internal.b.j(9, previous));
            a = true;
        } catch (Throwable unused3) {
        }
    }

    /** Whether IServiceConnection.connected has the 4-argument (API 34+) signature. */
    public static boolean k() {
        if (h == null) {
            try {
                boolean found = false;
                for (Method method : IServiceConnection.class.getDeclaredMethods()) {
                    if ("connected".equals(method.getName()) && method.getParameterTypes().length == 4) {
                        found = true;
                        break;
                    }
                }
                h = found;
            } catch (Throwable unused) {
                h = Boolean.FALSE;
            }
        }
        Boolean bool = h;
        return bool != null && bool;
    }

    /** "not implemented" / Binder.getExtension crashes. */
    public static boolean l(Throwable th) {
        if (th == null) {
            return false;
        }
        String message = lower(th);
        if (message.contains("not implemented") || message.contains("method is not implemented")) {
            return true;
        }
        for (StackTraceElement frame : th.getStackTrace()) {
            String cls = frame.getClassName().toLowerCase();
            if ((cls.contains("ibinder") || cls.contains("activityclient") || cls.contains("activitytaskmanager") || cls.contains("activitymanager"))
                    && frame.getMethodName().toLowerCase().contains("getextension")) {
                return true;
            }
        }
        Throwable cause = th.getCause();
        return cause != null && cause != th && l(cause);
    }

    /** Game SDK networking / telephony crashes (MSDK, GCloud, HttpDNS, CrashSight, Bugly...). */
    public static boolean m(Throwable th) {
        if (th == null) {
            return false;
        }
        String message = lower(th);
        if (containsAny(message, "wggethostbyname", "httpdns", "msdk", "gcloud", "crashsight", "tgcp", "telephony",
                "connectivity", "intvalue", "subid", "networktype")) {
            return true;
        }
        for (StackTraceElement frame : th.getStackTrace()) {
            String cls = frame.getClassName().toLowerCase();
            if (containsAny(cls, "msdk", "gcloud", "httpdns", "crashsight", "bugly", "telephony", "connectivity", "dns")) {
                return true;
            }
        }
        Throwable cause = th.getCause();
        return cause != null && cause != th && m(cause);
    }

    /** Activity screen-capture callback crashes (API 34+). */
    public static boolean n(Throwable th) {
        if (th == null) {
            return false;
        }
        String message = lower(th);
        if (containsAny(message, "capture observer already registered", "screencapturecallback", "screencapturecallbackhandler")) {
            return true;
        }
        for (StackTraceElement frame : th.getStackTrace()) {
            String cls = frame.getClassName().toLowerCase();
            String method = frame.getMethodName().toLowerCase();
            if (cls.contains("screencapturecallbackhandler") || method.contains("registerscreencapturecallback")
                    || method.contains("unregisterscreencapturecallback")) {
                return true;
            }
        }
        Throwable cause = th.getCause();
        return cause != null && cause != th && n(cause);
    }

    /** True in guest (stub/GMS/Play/virtual) processes, i.e. everything but the host's own processes. */
    public static boolean o() {
        try {
            if (VirtualCore.getCore().isVAppProcess()) {
                return true;
            }
        } catch (Throwable unused) {
        }
        String process = i();
        if (process != null) {
            if (process.contains(":p") || process.contains("vending") || process.contains("gms") || process.contains("virtual")) {
                return true;
            }
            return !process.isEmpty() && !"io.virtualapppubg".equals(process) && !"io.virtualapppubg:x".equals(process)
                    && !"com.google".equals(process) && !"com.google:x".equals(process)
;
        }
        return false;
    }

    /** Marker file written when the user opened the Play Store from the launcher. */
    public static File p() {
        try {
            return new File(VirtualCore.getCore().getContext().getFilesDir(), "virtualapppubg_playstore_origin");
        } catch (Throwable unused) {
            return null;
        }
    }

    /** Re-opens the virtual Play Store after a Google account was added (throttled to 5s). */
    public static void q(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            long now = SystemClock.elapsedRealtime();
            if (g != 0 && now - g < 5000) {
                return;
            }
            try {
                File marker = p();
                if (marker == null || !marker.exists() || System.currentTimeMillis() - marker.lastModified() > 1200000) {
                    if (!VirtualCore.getCore().isAppInstalled("com.android.vending")) {
                        return;
                    }
                }
            } catch (Throwable unused) {
            }
            try {
                Account[] accounts = AccountManager.get(activity).getAccountsByType("com.google");
                if (accounts == null || accounts.length <= 0) {
                    return;
                }
                g = now;
                Intent intent;
                try {
                    intent = VirtualCore.getCore().getLaunchIntent("com.android.vending");
                } catch (Throwable unused2) {
                    intent = null;
                }
                if (intent == null) {
                    intent = new Intent(Intent.ACTION_MAIN);
                    intent.setClassName("com.android.vending", "com.google.android.finsky.activities.MainActivity");
                }
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            } catch (Throwable unused3) {
            }
        } catch (Throwable unused4) {
            g = 0L;
        }
    }

    /** BundleCompat.putBinder(bundle, "V.Extra.Binder", binder). */
    public static void r(Bundle bundle, IBinder iBinder) {
        bundle.putBinder("V.Extra.Binder", iBinder);
    }

    /**
     * CrashShield classifier: true when {@code th} is a known benign framework/OEM/compat crash of a
     * virtualised app that must not tear down the process.
     */
    public static boolean s(Throwable th) {
        if (th == null) {
            return false;
        }
        // Identity / AttributionSource mismatches.
        if (containsAny(lower(th), "calling uid", "source uid", "attributionsource", "uid mismatch", "does not belong to")) {
            return true;
        }
        for (StackTraceElement frame : th.getStackTrace()) {
            String cls = frame.getClassName().toLowerCase();
            if (cls.contains("attributionsource") || cls.contains("contentprovider")
                    || frame.getMethodName().toLowerCase().contains("enforcecallinguid")) {
                return true;
            }
        }
        // Resource overlays / ApkAssets.
        if (containsAny(lower(th), "resource-cache", "@idmap", ".frro", "systemui", "apkassets", "vivo", "overlay")) {
            return true;
        }
        if (anyClassContains(th, "apkassets", "resourcesmanager", "vivo")) {
            return true;
        }
        boolean isNpe = th instanceof NullPointerException;
        if (isNpe) {
            if (containsAny(lower(th), "context", "mbase", "getresources", "getpackagemanager")) {
                return true;
            }
            if (anyClassContains(th, "contextwrapper", "contextimpl")) {
                return true;
            }
        }
        // OEM framework extensions.
        if (containsAny(lower(th), "miuicamera", "miuisettings", "oplus", "coloros", "sempersona", "scrolltotop", "motorola",
                "moto", "vivo", "funtouch", "originos", "bbk", "iqoo", "mediatek", "mtk", "perfservice", "powerhal", "dplanner",
                "apm", "aee", "hyperos", "xiaomi", "miui", "oneplus", "oxygen", HookMIUISecurityBinder.SECURITY_SERVICE)) {
            return true;
        }
        if (anyClassContains(th, "miui", "oplus", "coloros", "samsung", "motorola", "moto", "lenovo", "vivo", "funtouch",
                "originos", "bbk", "iqoo", "mediatek", "mtk", "perfservice", "aee", "hyperos", "xiaomi", "oneplus", "oxygen")) {
            return true;
        }
        // WebView / Chromium.
        if (containsAny(lower(th), "webview", "data directory", "renderprocess", "renderer", "chromium", "aw_browser")) {
            return true;
        }
        if (anyClassContains(th, "android.webkit", "org.chromium", "aw_browser")) {
            return true;
        }
        if (o()) {
            return true;
        }
        // Google Play services / Play Store.
        if (containsAny(lower(th), "com.google.android.gms", "googleplayservices", "com.android.vending", "finsky", "playstore",
                "chimera", "dynamite", "phenotype", "clearcut", "unable to makeapplication")) {
            return true;
        }
        if (anyClassContains(th, "com.google.android.gms", "com.android.vending", "com.google.android.finsky", "google.android.play",
                "chimera", "dynamite", "phenotype", "clearcut", "gms")) {
            return true;
        }
        if (th instanceof IllegalArgumentException && lower(th).contains("receiver not registered")) {
            return true;
        }
        if (th instanceof SecurityException && containsAny(lower(th), "receiver_exported", "receiver_not_exported")) {
            return true;
        }
        if (th instanceof DeadObjectException || th.getCause() instanceof DeadObjectException) {
            return true;
        }
        if (th instanceof ClassNotFoundException || th instanceof NoClassDefFoundError) {
            String message = lower(th);
            if (o()) {
                return true;
            }
            if (containsAny(message, "vivo", "bbk", "funtouch", "originos", "mediatek", "mtk", "com.google", "dynamite", "chimera",
                    "motorola", "oplus", "miui", "dexpathlist")) {
                return true;
            }
            if (anyClassContains(th, "dexpathlist", "pathclassloader", "chimera", "dynamite", "vivo", "mediatek", "mtk")) {
                return true;
            }
        }
        if (th instanceof NoSuchMethodError || th instanceof NoSuchFieldError || th instanceof IncompatibleClassChangeError) {
            if (o()) {
                return true;
            }
            if (containsAny(lower(th), "getattributiontag", "contextcompat", "processlifecycleowner", "androidx", "googleapi",
                    "games_v2", "firebase")) {
                return true;
            }
        }
        if (l(th)) {
            return true;
        }
        if (isNpe) {
            if (containsAny(lower(th), "ontrimmemory", "componentcallbacks")) {
                return true;
            }
            for (StackTraceElement frame : th.getStackTrace()) {
                String method = frame.getMethodName().toLowerCase();
                if (method.contains("trimmemory") || method.contains("ontrimmemory")) {
                    return true;
                }
            }
        }
        // Configuration changes / client transactions racing a destroyed activity.
        if (containsAny(lower(th), "onconfigurationchanged", "componentcallbacks", "activity must not be null to execute transaction item",
                "activitytransactionitem", "configurationcontroller")) {
            return true;
        }
        for (StackTraceElement frame : th.getStackTrace()) {
            String cls = frame.getClassName().toLowerCase();
            String method = frame.getMethodName().toLowerCase();
            if (cls.contains("configurationcontroller") || cls.contains("activitytransactionitem") || cls.contains("servertransaction")
                    || method.contains("onconfigurationchanged") || method.contains("handleconfigurationchanged")) {
                return true;
            }
        }
        if (n(th)) {
            return true;
        }
        // statsd.
        if (containsAny(lower(th), "istatsmanagerservice", "statsmanager", "setdatafetchoperation", "setfetchreportsoperation")) {
            return true;
        }
        for (StackTraceElement frame : th.getStackTrace()) {
            String cls = frame.getClassName().toLowerCase();
            String method = frame.getMethodName().toLowerCase();
            if (cls.contains("statsmanager") || cls.contains("westworld")
                    || method.contains("setdatafetchoperation") || method.contains("setfetchreportsoperation")) {
                return true;
            }
        }
        return m(th);
    }

    /** Hidden-API exemption for the whole process (HiddenApiBypass, then meta-reflection fallback). */
    public static void t() {
        if (f || Build.VERSION.SDK_INT < 28) {
            return;
        }
        try {
            HiddenApiBypass.addHiddenApiExemptions("L");
            f = true;
        } catch (Throwable unused) {
        }
        try {
            Method forName = Class.class.getDeclaredMethod("forName", String.class);
            Method getDeclaredMethod = Class.class.getDeclaredMethod("getDeclaredMethod", String.class, Class[].class);
            Class<?> vmRuntime = (Class<?>) forName.invoke(null, "dalvik.system.VMRuntime");
            Method getRuntime = (Method) getDeclaredMethod.invoke(vmRuntime, "getRuntime", new Class[0]);
            Method setHiddenApiExemptions = (Method) getDeclaredMethod.invoke(vmRuntime, "setHiddenApiExemptions", new Class[]{String[].class});
            Object runtime = getRuntime.invoke(null);
            Method.class.getDeclaredMethod("invoke", Object.class, Object[].class)
                    .invoke(setHiddenApiExemptions, runtime, new Object[]{new String[]{"L"}});
            f = true;
        } catch (Throwable unused2) {
        }
    }

    /** Starts the "VirtualapppubgWarm" thread (at most every 20s). */
    public static void u() {
        try {
            long now = System.currentTimeMillis();
            if (!d && now - c >= 20000) {
                d = true;
                c = now;
                Thread thread = new Thread(new o(1), "VirtualapppubgWarm");
                thread.setDaemon(true);
                thread.setPriority(Thread.NORM_PRIORITY - 1);
                thread.start();
            }
        } catch (Throwable unused) {
            d = false;
        }
    }

    private static String lower(Throwable th) {
        String message = th.getMessage();
        return message != null ? message.toLowerCase() : "";
    }

    private static boolean containsAny(String haystack, String... needles) {
        for (String needle : needles) {
            if (haystack.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    private static boolean anyClassContains(Throwable th, String... needles) {
        for (StackTraceElement frame : th.getStackTrace()) {
            if (containsAny(frame.getClassName().toLowerCase(), needles)) {
                return true;
            }
        }
        return false;
    }
}

