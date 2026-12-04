package com.virtualapppubg.internal.e3;

import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.service.pm.VPackageManagerService;
import java.util.concurrent.ConcurrentHashMap;

public abstract class c {
    public static final ConcurrentHashMap a = new ConcurrentHashMap();
    public static final ConcurrentHashMap b = new ConcurrentHashMap();

    public static void a(AppInfo appInfo, g gVar) {
        synchronized (c.class) {
            a.put(gVar.k, gVar);
            b.put(gVar.k, appInfo);
            VPackageManagerService.getService().analyzePackageLocked(appInfo, gVar);
        }
    }

    public static void b(String str) {
        synchronized (c.class) {
            a.remove(str);
            b.remove(str);
            VPackageManagerService.getService().deletePackageLocked(str);
        }
    }
}
