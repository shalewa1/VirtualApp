package com.virtualapppubg.internal.w2;

import android.accounts.AbstractAccountAuthenticator;
import android.app.ActivityThread;
import android.app.Application;
import android.app.Instrumentation;
import android.app.LoadedApk;
import android.app.Service;
import android.content.ContentResolver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.AppInfo;
import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class h {
    public static volatile ClassLoader c;
    public static volatile long d;
    public static volatile ClassLoader e;
    public static volatile long f;
    public static final String[] a = {"com.google.android.gms", "com.google.android.gsf", "com.google.android.gsf.login", "com.android.vending", "com.google.android.play.games"};
    public static volatile boolean b = false;
    public static volatile boolean g = false;
    public static volatile boolean h = false;

    public static void a(AbstractAccountAuthenticator abstractAccountAuthenticator) {
        try {
            Field declaredField = AbstractAccountAuthenticator.class.getDeclaredField("mContext");
            declaredField.setAccessible(true);
            Context context = (Context) declaredField.get(abstractAccountAuthenticator);
            if (context == null || (context instanceof f)) {
                return;
            }
            declaredField.set(abstractAccountAuthenticator, new f(context));
        } catch (Throwable unused) {
        }
    }

    public static void b(ClassLoader classLoader, String str, Context context) {
        try {
            Class<?> clsLoadClass = classLoader.loadClass(str);
            try {
                Method declaredMethod = clsLoadClass.getDeclaredMethod("a", Context.class);
                declaredMethod.setAccessible(true);
                declaredMethod.invoke(null, context);
            } catch (Throwable unused) {
            }
            for (Field field : clsLoadClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && Context.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    if (field.get(null) == null) {
                        field.set(null, context);
                    } else {
                        continue;
                    }
                }
            }
        } catch (Throwable unused2) {
        }
    }

    public static void c(File file, File file2) {
        if (file == null || !file.exists()) {
            return;
        }
        if (!file.isDirectory()) {
            File parentFile = file2.getParentFile();
            if (parentFile != null && !parentFile.exists()) {
                parentFile.mkdirs();
            }
            com.virtualapppubg.internal.z2.a.v(file, file2);
            return;
        }
        if (!file2.exists()) {
            file2.mkdirs();
        }
        String[] list = file.list();
        if (list != null) {
            for (String str : list) {
                if (!str.equals(".config.lock")) {
                    c(new File(file, str), new File(file2, str));
                }
            }
        }
    }

    public static File d() {
        try {
            Context context = VirtualCore.getCore().getContext();
            if (context == null) {
                return null;
            }
            return new File(context.getFilesDir(), "virtualapppubg_dynamite_cache.txt");
        } catch (Throwable unused) {
            return null;
        }
    }

    
    public static synchronized void e(String str, String str2) {
        FileWriter fileWriter = null;
        try {
            try {
                File fileD = d();
                if (fileD == null) {
                    return;
                }
                FileWriter fileWriter2 = new FileWriter(fileD, true);
                try {
                    fileWriter2.write(str + "\t" + str2 + "\n");
                    fileWriter2.close();
                } catch (Throwable unused) {
                    fileWriter = fileWriter2;
                    if (fileWriter != null) {
                        fileWriter.close();
                    }
                }
            } catch (Throwable unused2) {
            }
            if (fileWriter != null) {
                fileWriter.close();
            }
        } catch (Throwable unused3) {
        }
    }

    public static String f(byte[] bArr) {
        int i;
        int iP;
        if (bArr.length < 112) {
            return null;
        }
        try {
            byte[] bytes = "Duplicated init of DynamiteApplicationContext".getBytes("latin1");
            int i2 = -1;
            int i3 = 0;
            if (bytes.length != 0) {
                int length = bArr.length - bytes.length;
                i = 0;
                loop4: while (true) {
                    if (i > length) {
                        i = -1;
                        break;
                    }
                    if (bArr[i] == bytes[0]) {
                        int i4 = 1;
                        while (true) {
                            if (i4 >= bytes.length) {
                                break loop4;
                            }
                            if (bArr[i + i4] != bytes[i4]) {
                                break;
                            }
                            i4++;
                        }
                    }
                    i++;
                }
            } else {
                i = 0;
            }
            if (i < 0) {
                return null;
            }
            int iP2 = p(bArr, 60);
            int iP3 = p(bArr, 56);
            int iP4 = p(bArr, 68);
            int iP5 = p(bArr, 64);
            int i5 = 0;
            while (true) {
                if (i5 >= iP3) {
                    i5 = -1;
                    break;
                }
                if (Math.abs(p(bArr, (i5 * 4) + iP2) - i) <= 5) {
                    break;
                }
                i5++;
            }
            if (i5 < 0) {
                return null;
            }
            byte b2 = (byte) (i5 & 255);
            byte b3 = (byte) ((i5 >> 8) & 255);
            int i6 = 0;
            while (true) {
                if (i6 >= bArr.length - 4) {
                    i6 = -1;
                    break;
                }
                if (bArr[i6] == 26 && bArr[i6 + 2] == b2 && bArr[i6 + 3] == b3) {
                    break;
                }
                i6++;
            }
            if (i6 < 0) {
                return null;
            }
            int iMax = Math.max(0, i6 - 60);
            for (int i7 = i6 - 4; i7 >= iMax; i7 -= 2) {
                if (bArr[i7] == 28) {
                    i2 = (bArr[i7 + 2] & 255) | ((bArr[i7 + 3] & 255) << 8);
                    break;
                }
            }
            if (i2 >= 0 && i2 < iP5 && (iP = p(bArr, (i2 * 4) + iP4)) >= 0 && iP < iP3) {
                int iP6 = p(bArr, (iP * 4) + iP2);
                int i8 = 0;
                while (iP6 < bArr.length) {
                    int i9 = iP6 + 1;
                    byte b4 = bArr[iP6];
                    i3 |= (b4 & 127) << i8;
                    if ((b4 & 128) == 0) {
                        iP6 = i9;
                        break;
                    }
                    i8 += 7;
                    iP6 = i9;
                }
                if (i3 > 0 && iP6 + i3 <= bArr.length) {
                    String str = new String(bArr, iP6, i3, "latin1");
                    if (str.startsWith("L") && str.endsWith(";")) {
                        return str.substring(1, str.length() - 1).replace('/', '.');
                    }
                }
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    public static Field g(String str, Class cls) {
        while (cls != null && cls != Object.class) {
            try {
                return cls.getDeclaredField(str);
            } catch (NoSuchFieldException unused) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    public static void h(Object obj) {
        if (obj == null) {
            return;
        }
        try {
            for (Class<?> superclass = obj.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
                for (Field field : superclass.getDeclaredFields()) {
                    if (!Modifier.isStatic(field.getModifiers()) && !field.getType().isPrimitive()) {
                        field.setAccessible(true);
                        Object obj2 = field.get(obj);
                        if (obj2 instanceof AbstractAccountAuthenticator) {
                            a((AbstractAccountAuthenticator) obj2);
                        } else if (obj2 == null || !field.getName().equals("this$0")) {
                            if (obj2 != null && "mEnforcer".equals(field.getName())) {
                                try {
                                    Field fieldG = g("mContext", obj2.getClass());
                                    if (fieldG != null) {
                                        fieldG.setAccessible(true);
                                        Context context = (Context) fieldG.get(obj2);
                                        if (context != null && !(context instanceof f)) {
                                            fieldG.set(obj2, new f(context));
                                        }
                                    }
                                } catch (Throwable unused) {
                                }
                            }
                        } else if (obj2 instanceof AbstractAccountAuthenticator) {
                            a((AbstractAccountAuthenticator) obj2);
                        }
                    }
                }
            }
        } catch (Throwable unused2) {
        }
    }

    public static void i(Service service, Context context) throws NoSuchMethodException {
        Object obj;
        String name = service.getClass().getName();
        if (name.contains("GmsIntentOperationService") || name.contains("Chimera") || name.contains("PersistentDirectBootAwareApiService") || name.contains("Authenticator") || name.contains("gms") || name.contains("Google")) {
            try {
                Field declaredField = null;
                Field declaredField2 = null;
                Method declaredMethod = null;
                for (Class<?> superclass = service.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                    if (declaredField == null) {
                        try {
                            declaredField = superclass.getDeclaredField("b");
                        } catch (NoSuchFieldException unused) {
                        }
                    }
                    if (declaredField2 == null) {
                        try {
                            declaredField2 = superclass.getDeclaredField("g");
                        } catch (NoSuchFieldException unused2) {
                        }
                    }
                    if (declaredMethod == null) {
                        try {
                            declaredMethod = superclass.getDeclaredMethod("g", new Class[0]);
                        } catch (NoSuchMethodException unused3) {
                        }
                    }
                }
                if (declaredField != null) {
                    declaredField.setAccessible(true);
                    obj = declaredField.get(service);
                } else {
                    obj = null;
                }
                if (declaredField2 != null) {
                    declaredField2.setAccessible(true);
                    declaredField2.get(service);
                }
                if (obj != null) {
                    try {
                        Field declaredField3 = null;
                        for (Class<?> superclass2 = obj.getClass(); superclass2 != null && declaredField3 == null; superclass2 = superclass2.getSuperclass()) {
                            try {
                                declaredField3 = superclass2.getDeclaredField("f");
                            } catch (NoSuchFieldException unused4) {
                            }
                        }
                        if (declaredField3 != null) {
                            declaredField3.setAccessible(true);
                            if (declaredField3.get(obj) == null) {
                                Method declaredMethod2 = null;
                                for (Class<?> superclass3 = obj.getClass(); superclass3 != null && declaredMethod2 == null; superclass3 = superclass3.getSuperclass()) {
                                    try {
                                        declaredMethod2 = superclass3.getDeclaredMethod("onCreate", new Class[0]);
                                    } catch (NoSuchMethodException unused5) {
                                    }
                                }
                                if (declaredMethod2 != null) {
                                    declaredMethod2.setAccessible(true);
                                    declaredMethod2.invoke(obj, new Object[0]);
                                }
                            }
                        }
                    } catch (Throwable unused6) {
                    }
                    try {
                        for (Class<?> superclass4 = obj.getClass(); superclass4 != null; superclass4 = superclass4.getSuperclass()) {
                            for (Field field : superclass4.getDeclaredFields()) {
                                if (field.getType() == Boolean.TYPE && field.getName().equals("g")) {
                                    field.setAccessible(true);
                                    if (field.getBoolean(obj)) {
                                        field.setBoolean(obj, false);
                                    }
                                }
                            }
                        }
                        return;
                    } catch (Throwable unused7) {
                        return;
                    }
                }
                if (declaredMethod != null) {
                    declaredMethod.setAccessible(true);
                    try {
                        declaredMethod.invoke(service, new Object[0]);
                        if (declaredField != null) {
                            obj = declaredField.get(service);
                        }
                    } catch (Throwable unused8) {
                    }
                }
                if (obj != null || declaredField == null) {
                    return;
                }
                String str = name.contains("GmsIntentOperationService") ? "com.google.android.gms.chimera.container.intentoperation.GmsIntentOperationChimeraService" : null;
                if (str != null) {
                    Class<?> clsLoadClass = service.getClassLoader().loadClass(str);
                    Object objNewInstance = clsLoadClass.newInstance();
                    Method method = null;
                    for (Class<?> superclass5 = clsLoadClass; superclass5 != null && method == null; superclass5 = superclass5.getSuperclass()) {
                        for (Method method2 : superclass5.getDeclaredMethods()) {
                            if (method2.getName().equals("setProxyCallbacks") && method2.getParameterTypes().length == 2) {
                                method = method2;
                                break;
                            }
                        }
                    }
                    if (method != null) {
                        method.setAccessible(true);
                        method.invoke(objNewInstance, service, context != null ? context : service);
                    }
                    declaredField.set(service, objNewInstance);
                    Method declaredMethod3 = null;
                    while (clsLoadClass != null && declaredMethod3 == null) {
                        try {
                            declaredMethod3 = clsLoadClass.getDeclaredMethod("onCreate", new Class[0]);
                        } catch (NoSuchMethodException unused9) {
                        }
                        clsLoadClass = clsLoadClass.getSuperclass();
                    }
                    if (declaredMethod3 != null) {
                        declaredMethod3.setAccessible(true);
                        declaredMethod3.invoke(objNewInstance, new Object[0]);
                        for (Class<?> superclass6 = objNewInstance.getClass(); superclass6 != null; superclass6 = superclass6.getSuperclass()) {
                            for (Field field2 : superclass6.getDeclaredFields()) {
                                if (field2.getType() == Boolean.TYPE && field2.getName().equals("g")) {
                                    field2.setAccessible(true);
                                    field2.setBoolean(objNewInstance, false);
                                }
                            }
                        }
                    }
                }
            } catch (Throwable unused10) {
            }
        }
    }

    public static void j(Context context, String str) {
        if (context == null) {
            return;
        }
        try {
            Field fieldG = g("mBasePackageName", context.getClass());
            if (fieldG != null) {
                fieldG.setAccessible(true);
                fieldG.set(context, str);
            }
        } catch (Throwable unused) {
        }
        try {
            Field fieldG2 = g("mOpPackageName", context.getClass());
            if (fieldG2 != null) {
                fieldG2.setAccessible(true);
                String hostPkg = VirtualCore.getCore().getHostPkg();
                if (hostPkg == null) {
                    hostPkg = context.getPackageName();
                }
                fieldG2.set(context, hostPkg);
            }
        } catch (Throwable unused2) {
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                com.virtualapppubg.internal.z2.a.L(context);
            } catch (Throwable unused3) {
            }
        }
    }

    /**
     * <p>Phase 1 runs on every call and is throttled to once per 3 s per ClassLoader (static
     * fields e/f). It runs the GMS Dynamite/Chimera module initializers and fills in any static
     * Context fields that are still null.
     * <p>Phase 2 runs once per process (flag h). It scans the GMS split APKs whose path contains
     * "GoogleCertificates" or "Dynamite" and finds the initializer class name with f(dexBytes).
     * It then calls that class's static a(Context) and fills its null static Context fields. The
     * result is cached as "path|length|mtime" -> className (or "-" when none) through d()/e().
     * A cached hit goes to b().
     * <p>The method never throws. m() calls it outside any try block, and so does VClientImpl
     * for GMS-family apps.
     */
    public static void k(Context context, ClassLoader classLoader) {
        if (context != null && classLoader != null && !b) {
            long now = SystemClock.uptimeMillis();
            if (classLoader == e && now - f < 3000) {
                return;
            }
            e = classLoader;
            f = now;
        }
        Context ctx = context;
        if (ctx == null && VirtualCore.getCore() != null) {
            ctx = VirtualCore.getCore().getContext();
        }
        if (classLoader == null && ctx != null) {
            classLoader = ctx.getClassLoader();
        }
        if (classLoader == null) {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        if (classLoader == null || ctx == null) {
            return;
        }
        Context appCtx = null;
        try {
            appCtx = ctx.getApplicationContext();
        } catch (Throwable unused) {
        }
        if (appCtx != null) {
            ctx = appCtx;
        }
        String[] initializers = {"m5.by", "com.google.android.gms.chimera.DynamiteModuleInitializer",
                "com.google.android.gms.chimera.container.DynamiteModuleApi"};
        for (String name : initializers) {
            try {
                Class<?> cls = classLoader.loadClass(name);
                try {
                    Method m2 = cls.getDeclaredMethod("initializeModuleV2", Context.class, Boolean.TYPE);
                    m2.setAccessible(true);
                    m2.invoke(null, ctx, Boolean.TRUE);
                } catch (Throwable unused2) {
                }
                try {
                    Method m1 = cls.getDeclaredMethod("initializeModuleV1", Context.class);
                    m1.setAccessible(true);
                    m1.invoke(null, ctx);
                } catch (Throwable unused3) {
                }
                try {
                    Method ma = cls.getDeclaredMethod("a", Context.class);
                    ma.setAccessible(true);
                    ma.invoke(null, ctx);
                } catch (Throwable unused4) {
                }
                for (Field field : cls.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) && Context.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        if (field.get(null) == null) {
                            field.set(null, ctx);
                        }
                    }
                }
            } catch (Throwable unused5) {
            }
        }
        if (h) {
            return;
        }
        h = true;
        try {
            java.util.ArrayList<String> paths = new java.util.ArrayList<>();
            try {
                if (VirtualCore.getCore() != null) {
                    AppInfo gms = VirtualCore.getCore().findApp("com.google.android.gms");
                    if (gms != null && gms.getApplicationInfo() != null && gms.getApplicationInfo().splitSourceDirs != null) {
                        for (String split : gms.getApplicationInfo().splitSourceDirs) {
                            if (split != null) {
                                paths.add(split);
                            }
                        }
                    }
                }
            } catch (Throwable unused6) {
            }
            for (String path : paths) {
                if (!path.contains("GoogleCertificates") && !path.contains("Dynamite")) {
                    continue;
                }
                File apk = new File(path);
                if (!apk.exists()) {
                    continue;
                }
                String key = path + "|" + apk.length() + "|" + apk.lastModified();
                String cached = null;
                java.io.BufferedReader reader = null;
                try {
                    File cacheFile = d();
                    if (cacheFile != null && cacheFile.exists()) {
                        reader = new java.io.BufferedReader(new java.io.FileReader(cacheFile));
                        String line;
                        while ((line = reader.readLine()) != null) {
                            int tab = line.indexOf('\t');
                            if (tab > 0 && line.substring(0, tab).equals(key)) {
                                cached = line.substring(tab + 1); // the last matching line wins
                            }
                        }
                        try {
                            reader.close();
                        } catch (Throwable unused7) {
                        }
                    }
                } catch (Throwable unused8) {
                    if (reader != null) {
                        try {
                            reader.close();
                        } catch (Throwable unused9) {
                        }
                    }
                    cached = null;
                }
                if (cached != null) {
                    if (!"-".equals(cached)) {
                        b(classLoader, cached, ctx);
                    }
                    continue;
                }
                java.util.zip.ZipFile zip = null;
                String firstClass = null;
                boolean completed = false;
                try {
                    zip = new java.util.zip.ZipFile(apk);
                    java.util.Enumeration<? extends java.util.zip.ZipEntry> entries = zip.entries();
                    while (entries.hasMoreElements()) {
                        java.util.zip.ZipEntry entry = entries.nextElement();
                        if (!entry.getName().endsWith(".dex")) {
                            continue;
                        }
                        java.io.InputStream in = zip.getInputStream(entry);
                        int size = (int) entry.getSize();
                        byte[] dex;
                        try {
                            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream(size > 0 ? size : 16384);
                            byte[] buf = new byte[8192];
                            int n;
                            while ((n = in.read(buf)) != -1) {
                                bos.write(buf, 0, n);
                            }
                            dex = bos.toByteArray();
                        } catch (Throwable unused10) {
                            dex = null;
                        }
                        try {
                            in.close();
                        } catch (Throwable unused11) {
                        }
                        if (dex == null) {
                            continue;
                        }
                        // If f() throws, this APK is abandoned and nothing is cached for it (as in the dex).
                        String clsName = f(dex);
                        if (clsName == null) {
                            continue;
                        }
                        if (firstClass == null) {
                            firstClass = clsName;
                        }
                        try {
                            Class<?> cls = classLoader.loadClass(clsName);
                            try {
                                Method ma = cls.getDeclaredMethod("a", Context.class);
                                ma.setAccessible(true);
                                ma.invoke(null, ctx);
                            } catch (Throwable unused12) {
                            }
                            for (Field field : cls.getDeclaredFields()) {
                                if (Modifier.isStatic(field.getModifiers()) && Context.class.isAssignableFrom(field.getType())) {
                                    field.setAccessible(true);
                                    if (field.get(null) == null) {
                                        field.set(null, ctx);
                                    }
                                }
                            }
                        } catch (Throwable unused13) {
                        }
                    }
                    completed = true;
                    try {
                        zip.close();
                    } catch (Throwable unused14) {
                    }
                } catch (Throwable unused15) {
                    if (zip != null) {
                        try {
                            zip.close();
                        } catch (Throwable unused16) {
                        }
                    }
                }
                if (completed) {
                    e(key, firstClass != null ? firstClass : "-");
                }
            }
        } catch (Throwable unused17) {
        }
    }

    /**
     * Try coverage follows the smali. The ContextWrapper unwrap and j() share one catch-all that
     * ends the method (try_0). The ContentResolver mPackageName fix has its own catch-all (try_1).
     * m() runs inside a catch-all as well (try_2). So l() never throws. VClientImpl.bindApplication
     * and AppInstrumentation call it without a try block. The old port called j() and m()
     * unguarded, so an NPE from m() (for example, a bare new Application() with no base context)
     * escaped into bindApplication.
     */
    public static void l(Application application, String str) {
        Field fieldG;
        if (application == null || !t(str)) {
            return;
        }
        try {
            Context baseContext = application;
            while (baseContext instanceof ContextWrapper) {
                baseContext = ((ContextWrapper) baseContext).getBaseContext();
            }
            j(baseContext, str);
        } catch (Throwable unused) {
            return;
        }
        try {
            ContentResolver contentResolver = application.getContentResolver();
            if (contentResolver != null && (fieldG = g("mPackageName", contentResolver.getClass())) != null) {
                fieldG.setAccessible(true);
                String hostPkg = VirtualCore.getCore().getHostPkg();
                if (hostPkg == null) {
                    hostPkg = application.getPackageName();
                }
                fieldG.set(contentResolver, hostPkg);
            }
        } catch (Throwable unused2) {
        }
        try {
            m(application);
        } catch (Throwable unused3) {
        }
    }

    public static void m(Application application) {
        Class<?> clsLoadClass;
        Object objNewProxyInstance;
        Object objNewProxyInstance2;
        Object objNewProxyInstance3;
        Application currentApplication;
        if (application == null) {
            return;
        }
        ClassLoader classLoader = application.getClassLoader();
        if (classLoader == null && VClientImpl.getClient() != null && (currentApplication = VClientImpl.getClient().getCurrentApplication()) != null) {
            classLoader = currentApplication.getClassLoader();
        }
        if (classLoader == null) {
            classLoader = Thread.currentThread().getContextClassLoader();
        }
        if (classLoader == null) {
            return;
        }
        n(application, classLoader);
        k(application, classLoader);
        try {
            clsLoadClass = classLoader.loadClass("adtz");
        } catch (Throwable unused) {
            clsLoadClass = null;
        }
        if (clsLoadClass != null) {
            try {
                Field fieldG = g("a", clsLoadClass);
                if (fieldG != null && Modifier.isStatic(fieldG.getModifiers())) {
                    fieldG.setAccessible(true);
                    if (fieldG.get(null) == null) {
                        fieldG.set(null, application);
                    }
                }
            } catch (Throwable unused2) {
            }
            try {
                Field fieldG2 = g("b", clsLoadClass);
                if (fieldG2 != null && Modifier.isStatic(fieldG2.getModifiers())) {
                    fieldG2.setAccessible(true);
                    if (fieldG2.get(null) == null) {
                        try {
                            objNewProxyInstance3 = classLoader.loadClass("bhiv").newInstance();
                        } catch (Throwable unused3) {
                            objNewProxyInstance3 = null;
                        }
                        if (objNewProxyInstance3 == null && fieldG2.getType().isInterface()) {
                            try {
                                objNewProxyInstance3 = Proxy.newProxyInstance(classLoader, new Class[]{fieldG2.getType()}, new d(0));
                            } catch (Throwable unused4) {
                            }
                        }
                        if (objNewProxyInstance3 != null) {
                            fieldG2.set(null, objNewProxyInstance3);
                        }
                    }
                }
            } catch (Throwable unused5) {
            }
            try {
                Field fieldG3 = g("c", clsLoadClass);
                if (fieldG3 != null && Modifier.isStatic(fieldG3.getModifiers())) {
                    fieldG3.setAccessible(true);
                    if (fieldG3.get(null) == null) {
                        try {
                            objNewProxyInstance2 = classLoader.loadClass("bnct").newInstance();
                        } catch (Throwable unused6) {
                            objNewProxyInstance2 = null;
                        }
                        if (objNewProxyInstance2 == null && fieldG3.getType().isInterface()) {
                            try {
                                objNewProxyInstance2 = Proxy.newProxyInstance(classLoader, new Class[]{fieldG3.getType()}, new d(1));
                            } catch (Throwable unused7) {
                            }
                        }
                        if (objNewProxyInstance2 != null) {
                            fieldG3.set(null, objNewProxyInstance2);
                        }
                    }
                }
            } catch (Throwable unused8) {
            }
            try {
                Field fieldG4 = g("d", clsLoadClass);
                if (fieldG4 != null && Modifier.isStatic(fieldG4.getModifiers())) {
                    fieldG4.setAccessible(true);
                    if (fieldG4.get(null) == null) {
                        try {
                            objNewProxyInstance = classLoader.loadClass("bncu").newInstance();
                        } catch (Throwable unused9) {
                            objNewProxyInstance = null;
                        }
                        if (objNewProxyInstance == null && fieldG4.getType().isInterface()) {
                            try {
                                objNewProxyInstance = Proxy.newProxyInstance(classLoader, new Class[]{fieldG4.getType()}, new d(2));
                            } catch (Throwable unused10) {
                            }
                        }
                        if (objNewProxyInstance != null) {
                            fieldG4.set(null, objNewProxyInstance);
                        }
                    }
                }
            } catch (Throwable unused11) {
            }
            try {
                Field fieldG5 = g("e", clsLoadClass);
                if (fieldG5 != null && Modifier.isStatic(fieldG5.getModifiers())) {
                    fieldG5.setAccessible(true);
                    if (fieldG5.get(null) == null) {
                        fieldG5.set(null, classLoader.loadClass("adxy").newInstance());
                    }
                }
            } catch (Throwable unused12) {
            }
        }
        try {
            Class<?> clsLoadClass2 = classLoader.loadClass("com.google.android.chimera.config.ModuleManager");
            Field fieldG6 = g("a", classLoader.loadClass("adyf"));
            if (fieldG6 != null && Modifier.isStatic(fieldG6.getModifiers())) {
                fieldG6.setAccessible(true);
                Object obj = fieldG6.get(null);
                if (obj != null) {
                    clsLoadClass2.getMethod("setModuleManagerSupplier", classLoader.loadClass("com.google.android.chimera.config.ModuleManager$ModuleManagerSupplier")).invoke(null, obj);
                }
            }
        } catch (Throwable unused13) {
        }
        try {
            Class<?> clsLoadClass3 = classLoader.loadClass("bncz");
            Field fieldG7 = g("a", clsLoadClass3);
            if (fieldG7 == null || !Modifier.isStatic(fieldG7.getModifiers())) {
                return;
            }
            fieldG7.setAccessible(true);
            if (fieldG7.get(null) == null) {
                for (Field field : application.getClass().getDeclaredFields()) {
                    if (clsLoadClass3.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        Object obj2 = field.get(application);
                        if (obj2 != null) {
                            fieldG7.set(null, obj2);
                            return;
                        }
                    }
                }
            }
        } catch (Throwable unused14) {
        }
    }

    public static void n(Context context, ClassLoader classLoader) {
        if (context == null || classLoader == null) {
            return;
        }
        if (!b) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            if (classLoader == c && jUptimeMillis - d < 3000) {
                return;
            }
            c = classLoader;
            d = jUptimeMillis;
        }
        if (!b) {
            o(context, classLoader);
        }
        String[] strArr = {"bnmh", "adtz", "adua", "gnzd", "gnzo", "botu", "gnzg", "gnzf", "com.google.android.gms.common.config.GservicesValue", "com.google.android.chimera.config.GservicesValue"};
        for (int i = 0; i < 10; i++) {
            String str = strArr[i];
            if (!b || (!"gnzd".equals(str) && !"gnzo".equals(str) && !"gnzg".equals(str) && !"gnzf".equals(str))) {
                try {
                    s(context, classLoader.loadClass(str));
                } catch (Throwable unused) {
                }
            }
        }
    }

    public static void o(Context context, ClassLoader classLoader) {
        ContentResolver contentResolver;
        Class<?> clsLoadClass;
        Class<?> clsLoadClass2;
        Class<?> clsLoadClass3;
        Class<?> clsLoadClass4;
        Object objNewInstance;
        if (context == null || classLoader == null || (contentResolver = context.getContentResolver()) == null) {
            return;
        }
        try {
            clsLoadClass = classLoader.loadClass("gnzo");
        } catch (Throwable unused) {
            clsLoadClass = null;
        }
        try {
            clsLoadClass2 = classLoader.loadClass("gnzg");
        } catch (Throwable unused2) {
            clsLoadClass2 = null;
        }
        try {
            clsLoadClass3 = classLoader.loadClass("gnzf");
        } catch (Throwable unused3) {
            clsLoadClass3 = null;
        }
        try {
            clsLoadClass4 = classLoader.loadClass("gnzd");
        } catch (Throwable unused4) {
            clsLoadClass4 = null;
        }
        // Every step after the class lookups is guarded in the APK (any failure ends the method).
        try {
            int i = 0;
            if (clsLoadClass != null) {
                try {
                    Constructor<?>[] declaredConstructors = clsLoadClass.getDeclaredConstructors();
                    int length = declaredConstructors.length;
                    int i2 = 0;
                    while (true) {
                        if (i2 >= length) {
                            objNewInstance = null;
                            break;
                        }
                        Constructor<?> constructor = declaredConstructors[i2];
                        Class<?>[] parameterTypes = constructor.getParameterTypes();
                        if (parameterTypes.length == 1 && parameterTypes[0] == ContentResolver.class) {
                            try {
                                constructor.setAccessible(true);
                                objNewInstance = constructor.newInstance(contentResolver);
                                break;
                            } catch (Throwable unused5) {
                            }
                        }
                        i2++;
                    }
                    if (objNewInstance == null) {
                        try {
                            objNewInstance = clsLoadClass.newInstance();
                        } catch (Throwable unused6) {
                        }
                    }
                    if (objNewInstance != null) {
                        for (Field field : clsLoadClass.getDeclaredFields()) {
                            if (field.getType() == ContentResolver.class) {
                                field.setAccessible(true);
                                field.set(objNewInstance, contentResolver);
                            }
                        }
                    }
                } catch (Throwable unused7) {
                    return;
                }
            } else {
                objNewInstance = null;
            }
            if (clsLoadClass2 != null && objNewInstance != null && !b) {
                for (Method method : clsLoadClass2.getDeclaredMethods()) {
                    if (Modifier.isStatic(method.getModifiers()) && method.getParameterTypes().length == 1) {
                        try {
                            method.setAccessible(true);
                            method.invoke(null, objNewInstance);
                            break;
                        } catch (Throwable unused8) {
                            continue;
                        }
                    }
                }
                for (Field field2 : clsLoadClass2.getDeclaredFields()) {
                    if (Modifier.isStatic(field2.getModifiers())) {
                        field2.setAccessible(true);
                        if (field2.getType().isInstance(objNewInstance) || (clsLoadClass3 != null && field2.getType() == clsLoadClass3)) {
                            field2.set(null, objNewInstance);
                        }
                    }
                }
            }
            if (clsLoadClass2 != null) {
                try {
                    Field declaredField = clsLoadClass2.getDeclaredField("a");
                    declaredField.setAccessible(true);
                    Object obj = declaredField.get(null);
                    if (obj != null) {
                        for (Field field3 : obj.getClass().getDeclaredFields()) {
                            if (field3.getType() == ContentResolver.class) {
                                field3.setAccessible(true);
                                field3.set(obj, contentResolver);
                            }
                        }
                    } else if (objNewInstance != null) {
                        declaredField.set(null, objNewInstance);
                    }
                } catch (Throwable unused9) {
                }
            }
            if (clsLoadClass4 != null) {
                Field[] declaredFields = clsLoadClass4.getDeclaredFields();
                int length2 = declaredFields.length;
                int i3 = 0;
                while (i3 < length2) {
                    Field field4 = declaredFields[i3];
                    if (Modifier.isStatic(field4.getModifiers())) {
                        field4.setAccessible(true);
                        if (clsLoadClass3 != null && field4.getType() == clsLoadClass3) {
                            Object obj2 = field4.get(null);
                            if (obj2 != null) {
                                Field[] declaredFields2 = obj2.getClass().getDeclaredFields();
                                int length3 = declaredFields2.length;
                                for (int i4 = i; i4 < length3; i4++) {
                                    Field field5 = declaredFields2[i4];
                                    if (field5.getType() == ContentResolver.class) {
                                        field5.setAccessible(true);
                                        field5.set(obj2, contentResolver);
                                    }
                                }
                            }
                            if (objNewInstance != null) {
                                field4.set(null, objNewInstance);
                            }
                        }
                    }
                    i3++;
                    i = 0;
                }
            }
        } catch (Throwable unused10) {
        }
    }

    public static int p(byte[] bArr, int i) {
        return ((bArr[i + 3] & 255) << 24) | (bArr[i] & 255) | ((bArr[i + 1] & 255) << 8) | ((bArr[i + 2] & 255) << 16);
    }

    public static Service q(IBinder iBinder) {
        if (iBinder == null) {
            return null;
        }
        try {
            ActivityThread activityThreadMainThread = VirtualCore.mainThread();
            Field fieldG = g("mServices", ActivityThread.class);
            if (fieldG != null) {
                fieldG.setAccessible(true);
                Map map = (Map) fieldG.get(activityThreadMainThread);
                if (map != null) {
                    return (Service) map.get(iBinder);
                }
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    public static void r(Application application, String str) {
        if (t(str)) {
            m(application);
        }
    }

    public static void s(Context context, Class cls) {
        if (cls == null || context == null) {
            return;
        }
        try {
            ContentResolver contentResolver = context.getContentResolver();
            for (Field field : cls.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    Class<?> type = field.getType();
                    if (type == Context.class) {
                        if (field.get(null) == null) {
                            field.set(null, context);
                        }
                    } else if (type != ContentResolver.class || contentResolver == null) {
                        if (!type.isPrimitive() && type != Object.class && type != Set.class && type != String.class && field.get(null) == null) {
                            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                                Class<?>[] parameterTypes = constructor.getParameterTypes();
                                if (parameterTypes.length == 1 && parameterTypes[0] == ContentResolver.class) {
                                    constructor.setAccessible(true);
                                    field.set(null, constructor.newInstance(contentResolver));
                                    break;
                                }
                            }
                        }
                    } else if (field.get(null) == null) {
                        field.set(null, contentResolver);
                    }
                }
            }
            for (Method method : cls.getDeclaredMethods()) {
                if (Modifier.isStatic(method.getModifiers())) {
                    Class<?>[] parameterTypes2 = method.getParameterTypes();
                    if (parameterTypes2.length == 1) {
                        Class<?> cls2 = parameterTypes2[0];
                        if (cls2 == ContentResolver.class && contentResolver != null) {
                            try {
                                method.setAccessible(true);
                                method.invoke(null, contentResolver);
                            } catch (Throwable unused) {
                            }
                        } else if (cls2 == Context.class) {
                            method.setAccessible(true);
                            method.invoke(null, context);
                        }
                    }
                }
            }
        } catch (Throwable unused2) {
        }
    }

    public static boolean t(String str) {
        if (str == null) {
            return false;
        }
        String[] strArr = a;
        for (int i = 0; i < 5; i++) {
            if (strArr[i].equals(str)) {
                return true;
            }
        }
        return false;
    }

    
    /**
     * without, then with, the default-application fallback, else the manifest class (or a plain
     * Application) attached to a package-scoped context wrapper.
     */
    public static Application u(LoadedApk loadedApk, Context context, String str) {
        g = false;
        try {
            AppInfo appInfoFindApp = VirtualCore.getCore().findApp(str);
            if (appInfoFindApp != null && appInfoFindApp.dataDir != null) {
                File file = new File(appInfoFindApp.dataDir, "app_chimera");
                File file2 = new File(file, "current_config.fb");
                if (!file2.exists() || file2.length() == 0) {
                    File[] fileArr = {new File("/data/user_de/0/com.google.android.gms/app_chimera"), new File("/data/user/0/com.google.android.gms/app_chimera"), new File("/data/data/com.google.android.gms/app_chimera")};
                    for (int i = 0; i < 3; i++) {
                        File file3 = fileArr[i];
                        File file4 = new File(file3, "current_config.fb");
                        if (file4.exists() && file4.length() > 0) {
                            Log.e("VIRTUALAPPPUBG_GMS", "Syncing host Chimera config from " + file3 + " to " + file);
                            c(file3, file);
                            break;
                        }
                    }
                }
                File file5 = new File(appInfoFindApp.dataDir, "app_chimera/.config.lock");
                if (file5.exists()) {
                    file5.delete();
                }
                File file6 = new File(appInfoFindApp.dataDir + "_de", "app_chimera/.config.lock");
                if (file6.exists()) {
                    file6.delete();
                }
            }
        } catch (Throwable unused) {
        }
        ClassLoader classLoader = null;
        try {
            Field fieldG = g("mClassLoader", loadedApk.getClass());
            if (fieldG != null) {
                fieldG.setAccessible(true);
                classLoader = (ClassLoader) fieldG.get(loadedApk);
            }
        } catch (Throwable unused2) {
            classLoader = null;
        }
        if (classLoader == null && context != null) {
            classLoader = context.getClassLoader();
        }
        b = true;
        try {
            n(context, classLoader);
            k(context, classLoader);
        } catch (Throwable th) {
            b = false;
            throw th;
        }
        b = false;
        try {
            Application application = loadedApk.makeApplication(false, (Instrumentation) null);
            if (application != null) {
                v(application);
                return application;
            }
        } catch (Throwable unused3) {
        }
        try {
            Application application2 = loadedApk.makeApplication(true, (Instrumentation) null);
            if (application2 != null) {
                g = true;
                v(application2);
                return application2;
            }
        } catch (Throwable unused4) {
        }
        ApplicationInfo applicationInfo = null;
        try {
            Field fieldG2 = g("mApplicationInfo", loadedApk.getClass());
            if (fieldG2 != null) {
                fieldG2.setAccessible(true);
                applicationInfo = (ApplicationInfo) fieldG2.get(loadedApk);
            }
        } catch (Throwable unused5) {
            applicationInfo = null;
        }
        try {
            String className = (applicationInfo == null || applicationInfo.className == null) ? null : applicationInfo.className;
            Application application3 = null;
            if (className != null && classLoader != null) {
                try {
                    application3 = (Application) classLoader.loadClass(className).newInstance();
                } catch (Throwable unused6) {
                }
            }
            if (application3 == null) {
                application3 = new Application();
            }
            try {
                Method attach = Application.class.getDeclaredMethod("attachBaseContext", Context.class);
                attach.setAccessible(true);
                e wrapped = new e(context, str);
                attach.invoke(application3, wrapped);
                n(wrapped, classLoader);
                k(wrapped, classLoader);
            } catch (Throwable unused7) {
                try {
                    Method attach2 = Application.class.getDeclaredMethod("attachBaseContext", Context.class);
                    attach2.setAccessible(true);
                    attach2.invoke(application3, context);
                } catch (Throwable unused8) {
                }
            }
            try {
                Field fieldG3 = g("mApplication", loadedApk.getClass());
                if (fieldG3 != null) {
                    fieldG3.setAccessible(true);
                    fieldG3.set(loadedApk, application3);
                }
            } catch (Throwable unused9) {
            }
            v(application3);
            return application3;
        } catch (Throwable unused10) {
            try {
                Application application4 = new Application();
                Method attach3 = Application.class.getDeclaredMethod("attachBaseContext", Context.class);
                attach3.setAccessible(true);
                attach3.invoke(application4, context);
                v(application4);
                return application4;
            } catch (Throwable unused11) {
                Application application5 = new Application();
                v(application5);
                return application5;
            }
        }
    }

    public static void v(Application application) {
        Field fieldG;
        try {
            ActivityThread activityThreadMainThread = VirtualCore.mainThread();
            if (activityThreadMainThread != null) {
                Field fieldG2 = g("mAllApplications", activityThreadMainThread.getClass());
                if (fieldG2 != null) {
                    fieldG2.setAccessible(true);
                    Object obj = fieldG2.get(activityThreadMainThread);
                    if (obj instanceof List) {
                        List list = (List) obj;
                        synchronized (list) {
                            do {
                                try {
                                } catch (Throwable th) {
                                    throw th;
                                }
                            } while (list.remove((Object) null));
                            if (!list.contains(application)) {
                                list.add(application);
                            }
                        }
                    }
                }
                Field fieldG3 = g("mComponentCallbacksController", activityThreadMainThread.getClass());
                if (fieldG3 != null) {
                    fieldG3.setAccessible(true);
                    Object obj2 = fieldG3.get(activityThreadMainThread);
                    if (obj2 == null || (fieldG = g("mComponentCallbacks", obj2.getClass())) == null) {
                        return;
                    }
                    fieldG.setAccessible(true);
                    Object obj3 = fieldG.get(obj2);
                    if (obj3 instanceof List) {
                        List list2 = (List) obj3;
                        synchronized (list2) {
                            do {
                            } while (list2.remove((Object) null));
                        }
                    }
                }
            }
        } catch (Throwable unused) {
        }
    }

    public static boolean w() {
        return g;
    }
}
