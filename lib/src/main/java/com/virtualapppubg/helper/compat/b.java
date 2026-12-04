package com.virtualapppubg.helper.compat;

import android.content.Context;
import android.os.Build;
import android.os.ServiceManager;
import android.text.TextUtils;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.binders.HookMIUISecurityBinder;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;

public abstract class b {
    public static final String[] a = {"xiaomi", "redmi", "poco", "blackshark", "black shark", "mi"};
    public static final String[] b = {"oppo", "oneplus", "realme"};
    public static final String[] c = {"samsung"};
    public static final String[] d = {"motorola", "moto", "lenovo"};
    public static final String[] e = {"vivo", "iqoo"};
    public static Boolean f = null;
    public static Boolean g = null;
    public static Boolean h = null;
    public static Boolean i = null;
    public static Boolean j = null;

    public static boolean a(String str) {
        try {
            return !TextUtils.isEmpty((String) Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, str));
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void b() {
        try {
            Field declaredField = Class.forName("android.os.ServiceManager").getDeclaredField("sCache");
            declaredField.setAccessible(true);
            Map map = (Map) declaredField.get(null);
            if (map != null) {
                String[] strArr = {"oplus_permission_service", "oplus_perf_service", "oplus_feature_service", "oplus_notification_service", "oplus_theme_service", "oplus_gesture_service", "oplus_app_switch", "oplus_app_optimizer", "oplus_direct", "oplus_compat", "oplus_ui_first", "oplus_touch_service", "oplus_perf_manager", "oplus_athena", "oplus_hypnus", "oplus_deep_thinker", "oplus_wallpaper_service", "oplus_audio_service", "oplus_engine"};
                OEMCompat$1 oEMCompat$1 = new OEMCompat$1();
                for (int i2 = 0; i2 < 19; i2++) {
                    String str = strArr[i2];
                    try {
                        if (ServiceManager.checkService(str) != null) {
                            continue;
                        } else if (map.containsKey(str)) {
                            continue;
                        } else {
                            map.put(str, oEMCompat$1);
                        }
                    } catch (Throwable unused) {
                    }
                }
            }
        } catch (Throwable unused2) {
        }
    }

    public static void c() {
        try {
            Field declaredField = Class.forName("android.os.ServiceManager").getDeclaredField("sCache");
            declaredField.setAccessible(true);
            Map map = (Map) declaredField.get(null);
            if (map != null) {
                String[] strArr = {"vivo_permission_service", "vivopermission", "vivo_permission", "vivo_theme_service", "vivotheme", "vivo_nightmode", "vivo_perf"};
                OEMCompat$1 oEMCompat$1 = new OEMCompat$1();
                for (int i2 = 0; i2 < 7; i2++) {
                    String str = strArr[i2];
                    try {
                        if (ServiceManager.checkService(str) != null) {
                            continue;
                        } else if (map.containsKey(str)) {
                            continue;
                        } else {
                            map.put(str, oEMCompat$1);
                        }
                    } catch (Throwable unused) {
                    }
                }
            }
        } catch (Throwable unused2) {
        }
    }

    public static void d() {
        Context context = null;
        Context context2 = null;
        if (f == null) {
            f = Boolean.valueOf(g(a) || a("ro.miui.ui.version.name") || a("ro.miui.version.code") || a("ro.mi.os.version.name") || a("ro.mi.os.version.code") || a("ro.hyperos.version"));
        }
        if (f.booleanValue()) {
            try {
                Constructor<?> declaredConstructor = Class.forName("android.provider.MiuiSettings$SettingsCloudData$CloudData").getDeclaredConstructor(new Class[0]);
                declaredConstructor.setAccessible(true);
                declaredConstructor.newInstance(new Object[0]);
            } catch (Throwable unused) {
            }
            try {
                Class.forName("android.view.MiuiForceDarkConfig").getDeclaredField("sInstance").setAccessible(true);
            } catch (Throwable unused2) {
            }
            try {
                Field declaredField = Class.forName("android.os.ServiceManager").getDeclaredField("sCache");
                declaredField.setAccessible(true);
                Map map = (Map) declaredField.get(null);
                if (map != null) {
                    String[] strArr = {HookMIUISecurityBinder.SECURITY_SERVICE, "miui.os.servicemanager", "miui.security.service", "miui.app.extra", "miui.whetstone", "miui.perf.service", "miui.theme.service", "miui.splitwindow", "miui.freeze", "miui.autostart", "miui.cloud", "miui.pad", "perfshielder"};
                    OEMCompat$1 oEMCompat$1 = new OEMCompat$1();
                    int i2 = 0;
                    for (int i3 = 13; i2 < i3; i3 = 13) {
                        String str = strArr[i2];
                        if (!map.containsKey(str)) {
                            map.put(str, oEMCompat$1);
                        }
                        i2++;
                    }
                }
            } catch (Throwable unused3) {
            }
        }
        if (g == null) {
            String str2 = Build.BRAND;
            String str3 = "";
            if (str2 == null) {
                str2 = "";
            }
            String lowerCase = str2.toLowerCase();
            String str4 = Build.MANUFACTURER;
            if (str4 == null) {
                str4 = "";
            }
            String lowerCase2 = str4.toLowerCase();
            try {
                str3 = (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, "ro.build.display.id", "");
            } catch (Throwable unused4) {
            }
            String lowerCase3 = str3.toLowerCase();
            g = Boolean.valueOf(g(b) || lowerCase.contains("oneplus") || lowerCase2.contains("oneplus") || lowerCase.contains("oppo") || lowerCase2.contains("oppo") || lowerCase.contains("realme") || lowerCase2.contains("realme") || a("ro.build.version.opporom") || a("ro.build.version.oplusrom") || a("ro.oxygen.version") || a("ro.oplus.version") || a("ro.oneplus.version") || a("ro.build.version.ota") || lowerCase3.contains("oxygen") || lowerCase3.contains("oplus") || lowerCase3.contains("coloros"));
        }
        if (g.booleanValue()) {
            try {
                Class.forName("android.view.OplusScrollToTopManager").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            } catch (Throwable unused5) {
            }
            try {
                Class.forName("com.oplus.view.OplusWindowManager").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            } catch (Throwable unused6) {
            }
            try {
                Class.forName("android.app.OplusActivityManager").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            } catch (Throwable unused7) {
            }
            try {
                Class.forName("android.app.OplusGameManager").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            } catch (Throwable unused8) {
            }
            try {
                Class.forName("android.view.OplusDirectUtils").getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            } catch (Throwable unused9) {
            }
            try {
                Class.forName("android.common.OplusFeatureCache").getMethod("getOrCreate", Class.class);
            } catch (Throwable unused10) {
            }
            b();
        }
        if (h == null) {
            h = Boolean.valueOf(g(c) || a("ro.build.version.oneui"));
        }
        if (h.booleanValue()) {
            try {
                Class.forName("com.samsung.android.knox.SemPersonaManager");
            } catch (Throwable unused11) {
            }
        }
        if (i == null) {
            i = Boolean.valueOf(g(d) || a("ro.mot.build.customer.id") || a("ro.vendor.build.mot.id"));
        }
        if (i.booleanValue()) {
            try {
                context = VirtualCore.getCore() != null ? VirtualCore.getCore().getContext() : null;
            } catch (Throwable unused12) {
            }
            e(context, "com.motorola.android.app.MotoSplitWindowManager");
            e(context, "com.motorola.android.view.MotoWindowManager");
            e(context, "com.motorola.android.internal.CliStatusManager");
            e(context, "com.motorola.multidisplay.MotoMultiDisplayManager");
            e(context, "com.motorola.android.provider.MotorolaSettings");
            try {
                Field declaredField2 = Class.forName("android.os.ServiceManager").getDeclaredField("sCache");
                declaredField2.setAccessible(true);
                Map map2 = (Map) declaredField2.get(null);
                if (map2 != null) {
                    String[] strArr2 = {"mot_splitwindow", "cli_status", "mot_desktop", "mot_virtual_display", "motorola.app.splitwindow", "mot_window"};
                    OEMCompat$1 oEMCompat$2 = new OEMCompat$1();
                    for (int i4 = 0; i4 < 6; i4++) {
                        String str5 = strArr2[i4];
                        if (!map2.containsKey(str5)) {
                            map2.put(str5, oEMCompat$2);
                        }
                    }
                }
            } catch (Throwable unused13) {
            }
        }
        if (j == null) {
            j = Boolean.valueOf(g(e) || a("ro.vivo.os.version"));
        }
        if (j.booleanValue()) {
            try {
                context2 = VirtualCore.getCore() != null ? VirtualCore.getCore().getContext() : null;
            } catch (Throwable unused14) {
            }
            f(context2, "com.vivo.framework.security.VivoPermissionManager");
            f(context2, "android.app.VivoActivityManager");
            f(context2, "com.vivo.app.VivoThemeManager");
            f(context2, "com.vivo.framework.nightmode.VivoNightModeManager");
            f(context2, "com.vivo.services.superresolution.VivoSuperResolutionManager");
            c();
        }
        if (!a("ro.mediatek.version.release") && !a("ro.vendor.mediatek.version.release") && !a("ro.mediatek.platform") && !a("ro.hardware.mediatek")) {
            String str6 = Build.HARDWARE;
            if (str6 == null) {
                return;
            }
            if (!str6.toLowerCase().contains("mt") && !str6.toLowerCase().contains("helio")) {
                return;
            }
        }
        f(null, "com.mediatek.perfservice.PerfService");
        f(null, "com.mediatek.boost.PerfBoost");
        try {
            Field declaredField3 = Class.forName("android.os.ServiceManager").getDeclaredField("sCache");
            declaredField3.setAccessible(true);
            Map map3 = (Map) declaredField3.get(null);
            if (map3 != null) {
                String[] strArr3 = {"mtk_perf_service", "perfservice", "mtk_ams", "mediatek.apm", "mediatek.dplanner", "mediatek.powerhal", "mtk_display", "mtk_perf", "moms", "mtk_msg_service", "mtk_app_service"};
                OEMCompat$1 oEMCompat$3 = new OEMCompat$1();
                for (int i5 = 0; i5 < 11; i5++) {
                    String str7 = strArr3[i5];
                    if (!map3.containsKey(str7)) {
                        map3.put(str7, oEMCompat$3);
                    }
                }
            }
        } catch (Throwable unused15) {
        }
    }

    public static void e(Context context, String str) {
        try {
            Class<?> cls = Class.forName(str);
            if (context != null) {
                try {
                    cls.getMethod("getInstance", Context.class).invoke(null, context);
                    return;
                } catch (Throwable unused) {
                }
            }
            cls.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
        } catch (Throwable unused2) {
        }
    }

    public static void f(Context context, String str) {
        try {
            Class<?> cls = Class.forName(str);
            if (context != null) {
                try {
                    cls.getMethod("getInstance", Context.class).invoke(null, context);
                    return;
                } catch (Throwable unused) {
                }
            }
            try {
                try {
                    cls.getMethod("getVivoPermissionManager", new Class[0]).invoke(null, new Object[0]);
                } catch (Throwable unused2) {
                    cls.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                }
            } catch (Throwable unused3) {
                cls.getMethod("getDefault", new Class[0]).invoke(null, new Object[0]);
            }
        } catch (Throwable unused4) {
        }
    }

    public static boolean g(String[] strArr) {
        String str = Build.MANUFACTURER;
        String lowerCase = str != null ? str.toLowerCase() : "";
        String str2 = Build.BRAND;
        String lowerCase2 = str2 != null ? str2.toLowerCase() : "";
        for (String str3 : strArr) {
            if (lowerCase.contains(str3) || lowerCase2.contains(str3)) {
                return true;
            }
        }
        return false;
    }
}
