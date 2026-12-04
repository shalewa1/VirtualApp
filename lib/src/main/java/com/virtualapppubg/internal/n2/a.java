package com.virtualapppubg.internal.n2;

import com.virtualapppubg.client.VClientImpl;

public final class a extends ClassLoader {
    public final /* synthetic */ ClassLoader a;

    
    public a(ClassLoader classLoader, ClassLoader classLoader2) {
        super(classLoader);
        this.a = classLoader2;
    }

    @Override // java.lang.ClassLoader
    public final Class<?> findClass(String str) throws ClassNotFoundException {
        try {
            ClassLoader classLoader = this.a;
            if (classLoader != null) {
                return classLoader.loadClass(str);
            }
        } catch (ClassNotFoundException unused) {
        }
        return VClientImpl.class.getClassLoader().loadClass(str);
    }
}
