package com.virtualapppubg.internal.m1;

import java.io.File;
import java.io.FilenameFilter;

public final /* synthetic */ class m implements FilenameFilter {
    @Override // java.io.FilenameFilter
    public final boolean accept(File file, String str) {
        return str != null && str.toLowerCase().endsWith(".obb");
    }
}
