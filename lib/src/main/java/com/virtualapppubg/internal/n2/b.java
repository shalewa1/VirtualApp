package com.virtualapppubg.internal.n2;

import com.virtualapppubg.internal.w2.g;
import dalvik.system.PathClassLoader;

/** Real name: guest app ClassLoader. */

public final class b extends PathClassLoader {
    public b(String str, String str2, a aVar) {
        super(str, str2, aVar);
    }

    @Override // java.lang.ClassLoader
    public final Class loadClass(String str, boolean z) throws ClassNotFoundException {
        if (str != null && (str.startsWith("java.") || str.startsWith("javax.") || ((str.startsWith("android.") && !str.startsWith("android.support.") && !str.startsWith("android.arch.")) || str.startsWith("dalvik.") || str.startsWith("com.android.internal.")))) {
            return super.loadClass(str, z);
        }
        if (str != null && (str.startsWith("com.virtualapppubg.") || str.startsWith("io.virtualapppubg.") || str.startsWith("com.google.") || str.startsWith("io.virtualapp."))) {
            return super.loadClass(str, z);
        }
        Class<?> clsFindLoadedClass = findLoadedClass(str);
        if (clsFindLoadedClass != null) {
            return clsFindLoadedClass;
        }
        try {
            try {
                return findClass(str);
            } catch (ClassNotFoundException e) {
                if (str != null && str.startsWith("com.google.android.gms.")) {
                    try {
                        for (StackTraceElement stackTraceElement : Thread.currentThread().getStackTrace()) {
                            if ("instantiateService".equals(stackTraceElement.getMethodName()) && "android.app.AppComponentFactory".equals(stackTraceElement.getClassName())) {
                                return g.class;
                            }
                        }
                    } catch (Throwable unused) {
                    }
                }
                throw e;
            }
        } catch (ClassNotFoundException unused2) {
            return super.loadClass(str, z);
        }
    }
}
