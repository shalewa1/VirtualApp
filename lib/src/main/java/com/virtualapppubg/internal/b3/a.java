package com.virtualapppubg.internal.b3;

import com.virtualapppubg.client.core.VirtualCore;
import java.io.File;

public final class a {
    public static final a a;

    static {
        a aVar = new a();
        File dir = VirtualCore.getCore().getContext().getDir("VApps", 0);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        a = aVar;
    }

    public static File a(String str) {
        File file = new File(VirtualCore.getCore().getContext().getDir("VApps", 0), str);
        if (!file.exists()) {
            file.mkdirs();
        }
        return file;
    }
}
