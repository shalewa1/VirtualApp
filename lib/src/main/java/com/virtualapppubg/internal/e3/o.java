package com.virtualapppubg.internal.e3;

import java.io.File;
import java.io.FilenameFilter;

public final class o implements FilenameFilter {
    public final /* synthetic */ String a;

    public o(String str) {
        this.a = str;
    }

    @Override // java.io.FilenameFilter
    public final boolean accept(File file, String str) {
        return str.endsWith(".apk") && !str.equals(this.a);
    }
}
