package com.virtualapppubg.internal.y2;

import dalvik.system.PathClassLoader;

/** Class loader used by VirtualCore.preOpt to warm up (dexopt) a virtual app's APK. */
public final class a extends PathClassLoader {
    public a(String dexPath, String librarySearchPath, ClassLoader parent) {
        super(dexPath, librarySearchPath, parent);
    }
}
