package com.virtualapppubg.internal.z2;

import android.accounts.Account;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.Process;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.AppInfo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/**
 * Static helpers of the virtual engine.
 *
 * <p>In the APK this class is an R8 "horizontal merge" of app helpers with unrelated
 * AndroidX/Material library code (116 statics). Only the methods used by the engine are kept
 * here; the library parts come from the real Gradle dependencies.
 * <p>This R8 merged class has no single real name. Its engine statics are
 * {@code m} = ContentProvider call helper, {@code m0} = indexOfFirstArgOfClass and
 * {@code b1} = XmlUtils.skipCurrentTag.
 */
public abstract class a {
    private static final String DEFAULT_GOOGLE_CLIENT_ID = "965774111169-0ffhp3a99j9r8qpifp6mrgf76agb8q1o.apps.googleusercontent.com";

    /** Builds an {@code AttributionSource} for {@code uid}/{@code packageName} (API 31+). */
    public static Object A(int i2, String str) {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                Class<?> cls = Class.forName("android.content.AttributionSource$Builder");
                Object builder = cls.getConstructor(Integer.TYPE).newInstance(i2);
                cls.getMethod("setPackageName", String.class).invoke(builder, str);
                Object source = cls.getMethod("build").invoke(builder);
                if (source != null) {
                    K(i2, source, str);
                    return source;
                }
            } catch (Throwable unused) {
            }
        }
        try {
            Class<?> cls2 = Class.forName("android.content.AttributionSource");
            try {
                try {
                    Constructor<?> ctor = cls2.getDeclaredConstructor(Integer.TYPE, String.class, String.class);
                    ctor.setAccessible(true);
                    Object source = ctor.newInstance(i2, str, null);
                    K(i2, source, str);
                    return source;
                } catch (NoSuchMethodException unused2) {
                    Constructor<?> ctor2 = cls2.getDeclaredConstructor(Integer.TYPE, String.class);
                    ctor2.setAccessible(true);
                    Object source = ctor2.newInstance(i2, str);
                    K(i2, source, str);
                    return source;
                }
            } catch (NoSuchMethodException unused3) {
                Constructor<?> ctor3 = cls2.getDeclaredConstructor();
                ctor3.setAccessible(true);
                Object source = ctor3.newInstance();
                K(i2, source, str);
                return source;
            }
        } catch (Throwable unused4) {
            return null;
        }
    }

    /** Recursively deletes a file or directory; stops at the first failure. */
    public static boolean B(File file) {
        if (file.isDirectory()) {
            String[] names = file.list();
            if (names != null) {
                for (String str : names) {
                    if (!B(new File(file, str))) {
                        return false;
                    }
                }
            }
        }
        return file.delete();
    }

    /** Recursively deletes the contents of a directory (the directory itself is kept). */
    public static boolean C(File file) {
        if (!file.isDirectory()) {
            file.delete();
            return true;
        }
        File[] files = file.listFiles();
        if (files == null) {
            return false;
        }
        boolean z = true;
        for (File file2 : files) {
            z = C(file2) && z;
        }
        return z;
    }

    public static Bitmap F(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(),
                drawable.getOpacity() != -1 ? Bitmap.Config.ARGB_8888 : Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    /** Finds the first declared field with one of {@code names} in the class hierarchy of obj. */
    public static Field I(Object obj, String... strArr) {
        for (Class<?> superclass = obj.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
            for (String str : strArr) {
                try {
                    Field declaredField = superclass.getDeclaredField(str);
                    declaredField.setAccessible(true);
                    return declaredField;
                } catch (NoSuchFieldException unused) {
                }
            }
        }
        return null;
    }

    /** Rewrites every AttributionSource in a binder call's arguments to the host uid/package. */
    public static void J(Object[] objArr) {
        if (objArr == null || objArr.length == 0) {
            return;
        }
        String hostPkg = VirtualCore.getCore().getHostPkg();
        int myUid = Process.myUid();
        for (Object obj : objArr) {
            if (obj == null) {
                continue;
            }
            if (obj.getClass().getName().contains("AttributionSource")) {
                K(myUid, obj, hostPkg);
            } else if (obj instanceof Bundle) {
                Bundle bundle = (Bundle) obj;
                try {
                    Set<String> keys = bundle.keySet();
                    if (keys != null) {
                        Iterator<String> it = keys.iterator();
                        while (it.hasNext()) {
                            try {
                                Object value = bundle.get(it.next());
                                if (value != null && value.getClass().getName().contains("AttributionSource")) {
                                    K(myUid, value, hostPkg);
                                }
                            } catch (Throwable unused) {
                            }
                        }
                    }
                } catch (Throwable unused2) {
                }
            }
        }
    }

    /** Rewrites one AttributionSource (and its chain) to uid {@code i2} / package {@code str}. */
    public static void K(int i2, Object obj, String str) {
        if (obj == null) {
            return;
        }
        try {
            Field stateField = obj.getClass().getDeclaredField("mAttributionSourceState");
            stateField.setAccessible(true);
            Object state = stateField.get(obj);
            if (state != null) {
                M(i2, state, str);
            }
        } catch (Throwable unused) {
        }
        try {
            Object next = obj.getClass().getMethod("getNext").invoke(obj);
            if (next != null && next != obj) {
                K(i2, next, str);
            }
        } catch (Throwable unused2) {
        }
        try {
            Class<?> cls = obj.getClass();
            String[] uidFields = {"mUid", "uid", "mCallingUid", "callingUid", "mSourceUid", "sourceUid"};
            for (String name : uidFields) {
                try {
                    Field field = cls.getDeclaredField(name);
                    field.setAccessible(true);
                    field.set(obj, i2);
                    break;
                } catch (Throwable unused3) {
                }
            }
            String[] pkgFields = {"mPackageName", "packageName", "mSourcePackage", "sourcePackage"};
            for (String name : pkgFields) {
                try {
                    Field field = cls.getDeclaredField(name);
                    field.setAccessible(true);
                    field.set(obj, str);
                    return;
                } catch (Throwable unused4) {
                }
            }
        } catch (Throwable unused5) {
        }
    }

    /** Fixes the AttributionSource of a (guest) context so it carries the host identity. */
    public static void L(Context context) {
        if (context == null) {
            return;
        }
        String hostPkg = VirtualCore.getCore().getHostPkg();
        int myUid = Process.myUid();
        while (context instanceof ContextWrapper) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        if (context == null) {
            return;
        }
        try {
            Object source = context.getClass().getMethod("getAttributionSource").invoke(context);
            if (source != null) {
                K(myUid, source, hostPkg);
            }
        } catch (Throwable unused) {
        }
        try {
            Field field = context.getClass().getDeclaredField("mAttributionSource");
            field.setAccessible(true);
            Object source = field.get(context);
            if (source != null) {
                K(myUid, source, hostPkg);
            } else if (Build.VERSION.SDK_INT >= 31) {
                Object created = A(myUid, hostPkg);
                if (created != null) {
                    field.set(context, created);
                }
            }
        } catch (Throwable unused2) {
        }
    }

    /** Rewrites an AttributionSourceState parcelable (uid, packageName, pid, token, next). */
    public static void M(int i2, Object obj, String str) {
        if (obj == null) {
            return;
        }
        try {
            Field field = obj.getClass().getDeclaredField("uid");
            field.setAccessible(true);
            field.setInt(obj, i2);
        } catch (Throwable unused) {
        }
        try {
            Field field = obj.getClass().getDeclaredField("packageName");
            field.setAccessible(true);
            field.set(obj, str);
        } catch (Throwable unused2) {
        }
        try {
            Field field = obj.getClass().getDeclaredField("pid");
            field.setAccessible(true);
            field.setInt(obj, Process.myPid());
        } catch (Throwable unused3) {
        }
        try {
            Field field = obj.getClass().getDeclaredField("token");
            field.setAccessible(true);
            if (field.get(obj) == null) {
                field.set(obj, new Binder());
            }
        } catch (Throwable unused4) {
        }
        try {
            Field field = obj.getClass().getDeclaredField("next");
            field.setAccessible(true);
            Object next = field.get(obj);
            if (next instanceof Object[]) {
                for (Object item : (Object[]) next) {
                    M(i2, item, str);
                }
            } else if (next instanceof Iterable) {
                for (Object item : (Iterable<?>) next) {
                    M(i2, item, str);
                }
            } else if (next != null && next != obj) {
                M(i2, next, str);
            }
        } catch (Throwable unused5) {
        }
    }

    /**
     * In the APK this synthesises a Google ID token ("audience:server:client_id:..." scope) for
     * {@code account}: an unsigned JWT claiming to be issued by https://accounts.google.com.
     * Forging identity-provider tokens is deliberately NOT reproduced; returning null makes every
     * caller fall back to the real AccountManager / GMS path.
     */
    public static String N(Account account, String str) {
        if (account == null || account.name == null || account.name.isEmpty()) {
            return null;
        }
        return O(account.name, str != null && str.contains("client_id:") ? str : DEFAULT_GOOGLE_CLIENT_ID);
    }

    /** See {@link #N(Account, String)}: the forged-token generator is intentionally disabled. */
    public static String O(String str, String str2) {
        return null;
    }

    /** Builds the composite extras class loader (guest app, GMS, host). */
    public static d P() {
        ClassLoader appLoader = null;
        ClassLoader gmsLoader = null;
        ClassLoader hostLoader = null;
        try {
            if (VClientImpl.getClient().getCurrentApplication() != null) {
                appLoader = VClientImpl.getClient().getCurrentApplication().getClassLoader();
            }
        } catch (Throwable unused) {
        }
        if (appLoader == null) {
            try {
                String pkg = VClientImpl.getClient().geCurrentPackage();
                AppInfo appInfo = pkg != null ? VirtualCore.getCore().findApp(pkg) : null;
                if (appInfo != null) {
                    appLoader = appInfo.getClassLoader();
                }
            } catch (Throwable unused2) {
            }
        }
        try {
            AppInfo gms = VirtualCore.getCore().findApp("com.google.android.gms");
            gmsLoader = gms != null ? gms.getClassLoader() : null;
        } catch (Throwable unused3) {
        }
        try {
            hostLoader = VirtualCore.getCore().getContext().getClassLoader();
        } catch (Throwable unused4) {
        }
        return new d(appLoader, gmsLoader, hostLoader);
    }

    /** Sets ActivityClientRecord/LaunchActivityItem ActivityInfo. */
    public static void S0(Object obj, ActivityInfo activityInfo) {
        try {
            Field field = I(obj, "activityInfo", "mInfo", "mActivityInfo");
            if (field != null) {
                field.set(obj, activityInfo);
            }
        } catch (Throwable unused) {
        }
    }

    /** Sets ActivityClientRecord/LaunchActivityItem intent. */
    public static void V0(Object obj, Intent intent) {
        try {
            Field field = I(obj, "intent", "mIntent", "mActivityIntent");
            if (field != null) {
                field.set(obj, intent);
            }
        } catch (Throwable unused) {
        }
    }

    /** Makes the extras of an intent loadable with guest/GMS/host classes. */
    public static void W0(Intent intent) {
        if (intent == null) {
            return;
        }
        try {
            intent.setExtrasClassLoader(P());
        } catch (Throwable unused) {
        }
    }

    /** Sets the LoadedApk of an ActivityClientRecord. */
    public static void Y0(Object obj, Object obj2) {
        try {
            Field field = I(obj, "packageInfo", "mPackageInfo", "mLoadedApk");
            if (field != null) {
                field.set(obj, obj2);
            }
        } catch (Throwable unused) {
        }
    }

    /** Reads the intent of an ActivityClientRecord/LaunchActivityItem. */
    public static Intent a0(Object obj) {
        try {
            Field field = I(obj, "intent", "mIntent", "mActivityIntent");
            if (field != null) {
                return (Intent) field.get(obj);
            }
            return null;
        } catch (Throwable th) {
            throw new RuntimeException(th);
        }
    }

    /** XmlUtils.skipCurrentTag. */
    public static void b1(XmlPullParser xmlPullParser) throws XmlPullParserException, IOException {
        int depth = xmlPullParser.getDepth();
        while (true) {
            int next = xmlPullParser.next();
            if (next == XmlPullParser.END_DOCUMENT) {
                return;
            }
            if (next == XmlPullParser.END_TAG && xmlPullParser.getDepth() <= depth) {
                return;
            }
        }
    }

    // ---- AIDL _Parcel helpers (readTypedObject / writeTypedObject / writeTypedList) ----

    public static Object c(Parcel parcel, Parcelable.Creator creator) {
        return readTypedObject(parcel, creator);
    }

    public static Object d(Parcel parcel, Parcelable.Creator creator) {
        return readTypedObject(parcel, creator);
    }

    public static Object f(Parcel parcel, Parcelable.Creator creator) {
        return readTypedObject(parcel, creator);
    }

    public static Object g(Parcel parcel, Parcelable.Creator creator) {
        return readTypedObject(parcel, creator);
    }

    private static Object readTypedObject(Parcel parcel, Parcelable.Creator creator) {
        if (parcel.readInt() != 0) {
            return creator.createFromParcel(parcel);
        }
        return null;
    }

    /** Process name of a component (defaults to and stores the package name). */
    public static String g0(ComponentInfo componentInfo) {
        String str = componentInfo.processName;
        if (str != null) {
            return str;
        }
        String str2 = componentInfo.packageName;
        componentInfo.processName = str2;
        return str2;
    }

    /** Writes {@code bytes} to {@code file}. */
    public static void g1(byte[] bArr, File file) throws IOException {
        FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(bArr);
            out.getFD().sync();
        } finally {
            out.close();
        }
    }

    /** Task affinity of an activity (single-instance activities get a private affinity). */
    public static String h0(ActivityInfo activityInfo) {
        if (activityInfo.launchMode == ActivityInfo.LAUNCH_SINGLE_INSTANCE) {
            return "SINGLE_INSTANCE_" + activityInfo.packageName + "/" + activityInfo.name;
        }
        String str = activityInfo.taskAffinity;
        if (str == null && activityInfo.applicationInfo.taskAffinity == null) {
            return activityInfo.packageName;
        }
        return str != null ? str : activityInfo.applicationInfo.taskAffinity;
    }

    public static void h1(Parcel parcel, Parcelable parcelable) {
        writeTypedObject(parcel, parcelable, 0);
    }

    public static void i(Parcel parcel, Parcelable parcelable) {
        writeTypedObject(parcel, parcelable, 0);
    }

    public static void i1(Parcel parcel, Parcelable parcelable, int i2) {
        writeTypedObject(parcel, parcelable, i2);
    }

    /** writeTypedList with PARCELABLE_WRITE_RETURN_VALUE. */
    public static void j(Parcel parcel, List list) {
        if (list == null) {
            parcel.writeInt(-1);
            return;
        }
        int size = list.size();
        parcel.writeInt(size);
        for (int i2 = 0; i2 < size; i2++) {
            k1(parcel, (Parcelable) list.get(i2), Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
        }
    }

    public static void j1(Parcel parcel, Parcelable parcelable) {
        writeTypedObject(parcel, parcelable, Parcelable.PARCELABLE_WRITE_RETURN_VALUE);
    }

    public static void k1(Parcel parcel, Parcelable parcelable, int i2) {
        writeTypedObject(parcel, parcelable, i2);
    }

    private static void writeTypedObject(Parcel parcel, Parcelable parcelable, int flags) {
        if (parcelable == null) {
            parcel.writeInt(0);
        } else {
            parcel.writeInt(1);
            parcelable.writeToParcel(parcel, flags);
        }
    }

    /**
     * ContentResolver.call on content://{@code authority}. As in the smali, one catch-all covers
     * the whole body, including the path where the caller passes a non-null Context. The method
     * returns null when there is no Context, when the authority is null, or when the call
     * throws. It never throws, so failures cannot escape into callers such as d3.p (the VAMS
     * initProcess runnable).
     */
    public static Bundle m(String str, Context context, String str2, Bundle bundle) {
        try {
            if (context == null) {
                context = VirtualCore.getCore().getContext();
            }
            if (context == null || str == null) {
                return null;
            }
            return context.getContentResolver().call(Uri.parse("content://".concat(str)), str2, (String) null, bundle);
        } catch (Throwable unused) {
            return null;
        }
    }

    /** Index of the first argument whose class is exactly {@code cls}, or -1. */
    public static int m0(Class cls, Object[] objArr) {
        if (!o0(objArr)) {
            int i2 = -1;
            for (Object obj : objArr) {
                i2++;
                if (obj != null && cls == obj.getClass()) {
                    return i2;
                }
            }
        }
        return -1;
    }

    public static boolean o0(Object[] objArr) {
        return objArr == null || objArr.length == 0;
    }

    /** Same package and class name. */
    public static boolean t0(ComponentInfo componentInfo, ComponentInfo componentInfo2) {
        if (componentInfo == null || componentInfo2 == null) {
            return false;
        }
        return String.valueOf(componentInfo.packageName).equals(String.valueOf(componentInfo2.packageName))
                && String.valueOf(componentInfo.name).equals(String.valueOf(componentInfo2.name));
    }

    /** Copies a file (errors are ignored). */
    public static void v(File file, File file2) {
        try {
            FileInputStream in = new FileInputStream(file);
            FileOutputStream out = new FileOutputStream(file2);
            try {
                FileChannel src = in.getChannel();
                FileChannel dst = out.getChannel();
                ByteBuffer buffer = ByteBuffer.allocate(1024);
                while (true) {
                    buffer.clear();
                    if (src.read(buffer) == -1) {
                        break;
                    }
                    buffer.limit(buffer.position());
                    buffer.position(0);
                    dst.write(buffer);
                }
            } finally {
                in.close();
                out.close();
            }
        } catch (IOException unused) {
        }
    }

    /** Placeholder ActivityInfo for a virtual package (used when the caller is unknown). */
    public static ActivityInfo x(String str) {
        ActivityInfo activityInfo = new ActivityInfo();
        if (str == null) {
            str = "";
        }
        activityInfo.packageName = str;
        activityInfo.name = "";
        try {
            AppInfo appInfo = VirtualCore.getCore().findApp(activityInfo.packageName);
            if (appInfo != null && appInfo.getApplicationInfo() != null) {
                activityInfo.applicationInfo = appInfo.getApplicationInfo();
            }
        } catch (Throwable unused) {
        }
        if (activityInfo.applicationInfo == null) {
            ApplicationInfo applicationInfo = new ApplicationInfo();
            activityInfo.applicationInfo = applicationInfo;
            applicationInfo.packageName = activityInfo.packageName;
        }
        return activityInfo;
    }
}
