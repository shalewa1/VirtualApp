package com.virtualapppubg.internal.z2;

/** Class loader that delegates to several loaders in order (the first one is also the parent). */
/** Real name: multi-parent (combined) ClassLoader. */

public final class d extends ClassLoader {
    public final ClassLoader[] a;

    public d(ClassLoader... classLoaderArr) {
        super((classLoaderArr.length <= 0 || classLoaderArr[0] == null) ? ClassLoader.getSystemClassLoader() : classLoaderArr[0]);
        this.a = classLoaderArr;
    }

    @Override // java.lang.ClassLoader
    public final Class<?> loadClass(String str) throws ClassNotFoundException {
        return loadClass(str, false);
    }

    @Override // java.lang.ClassLoader
    public final Class<?> loadClass(String str, boolean z) throws ClassNotFoundException {
        ClassLoader[] classLoaderArr = this.a;
        if (classLoaderArr != null) {
            for (ClassLoader classLoader : classLoaderArr) {
                if (classLoader != null) {
                    try {
                        return classLoader.loadClass(str);
                    } catch (ClassNotFoundException unused) {
                    }
                }
            }
        }
        return super.loadClass(str, z);
    }
}
