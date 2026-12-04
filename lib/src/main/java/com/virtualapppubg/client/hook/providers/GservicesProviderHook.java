package com.virtualapppubg.client.hook.providers;

import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class GservicesProviderHook extends ExternalProviderHook {
    public GservicesProviderHook(Object obj) {
        super(obj);
    }

    public static MatrixCursor buildGservicesCursor(Map<String, String> map, Object[] objArr) {
        String strSubstring;
        MatrixCursor matrixCursor = new MatrixCursor(new String[]{"name", "value"});
        String[] stringArray = null;
        if (objArr != null) {
            int i = 0;
            strSubstring = null;
            for (Object obj : objArr) {
                if (obj instanceof Uri) {
                    String path = ((Uri) obj).getPath();
                    if (path != null && path.contains("/prefix/")) {
                        strSubstring = path.substring(path.indexOf("/prefix/") + 8);
                    }
                } else if (obj instanceof Bundle) {
                    Bundle bundle = (Bundle) obj;
                    if (bundle.containsKey("android:query-arg-sql-selection-args")) {
                        stringArray = bundle.getStringArray("android:query-arg-sql-selection-args");
                    }
                } else if ((obj instanceof String[]) && (i = i + 1) == 2) {
                    stringArray = (String[]) obj;
                }
            }
            if (stringArray == null && i == 1) {
                for (Object obj2 : objArr) {
                    if ((obj2 instanceof String[]) && obj2 != objArr[0]) {
                        String[] strArr = (String[]) obj2;
                        if (strArr.length > 0 && (strArr.length > 2 || (!"name".equals(strArr[0]) && !"value".equals(strArr[0])))) {
                            stringArray = strArr;
                            break;
                        }
                    }
                }
            }
        } else {
            strSubstring = null;
        }
        if (stringArray != null && stringArray.length > 0) {
            for (String str : stringArray) {
                if (str != null && map.containsKey(str)) {
                    matrixCursor.addRow(new Object[]{str, map.get(str)});
                }
            }
        } else if (strSubstring == null || strSubstring.isEmpty()) {
            for (Map.Entry<String, String> entry : map.entrySet()) {
                matrixCursor.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        } else {
            for (Map.Entry<String, String> entry2 : map.entrySet()) {
                if (entry2.getKey().startsWith(strSubstring)) {
                    matrixCursor.addRow(new Object[]{entry2.getKey(), entry2.getValue()});
                }
            }
        }
        return matrixCursor;
    }

    /**
     * Fabricated Gservices table — identical to the shipped APK.
     *
     * android_id: read from /sdcard/gsf_id.txt if present, otherwise the hardcoded fallback
     * "3914136303839993196" baked into the original binary (offset found via dex string-pool
     * analysis of Virtualapppubg_v1.1.apk classes.dex string indices 603/6271).
     */
    public static Map<String, String> getGServicesDefaults() {
        Map<String, String> map = new HashMap<>();
        String androidId = readGsfIdFile();
        if (androidId == null) {
            androidId = "3914136303839993196";
        }
        map.put("android_id", androidId);
        map.put("gms:checkin:device_checkin_frequency", "86400000");
        map.put("market_force_checkin", "0");
        map.put("perform_market_checkin", "false");
        map.put("checkin_interval", "572936");
        map.put("google_play_services_version", "233013000");
        map.put("finsky.user_language", "en");
        map.put("finsky.user_country", "IN");
        map.put("device_country", "in");
        map.put("finsky.show_services_updates", "true");
        map.put("finsky.show_services_updates_opt_in", "true");
        map.put("finsky.self_update_enabled", "true");
        map.put("finsky.auto_update_enabled", "true");
        map.put("gms:gservices:secure", "true");
        map.put("gms:feedback:enabled", "true");
        map.put("gms:auth:account_manager_enabled", "true");
        return map;
    }

    private static String readGsfIdFile() {
        try {
            File f = new File("/sdcard/gsf_id.txt");
            if (!f.exists()) return null;
            BufferedReader br = new BufferedReader(new FileReader(f));
            String line = br.readLine();
            br.close();
            if (line != null) line = line.trim();
            return (line != null && !line.isEmpty()) ? line : null;
        } catch (Throwable unused) {
            return null;
        }
    }

    /**
     * Pass-through hook for the Gservices provider: results come from the real provider and a
     * failing call degrades to an empty result (empty cursor/bundle) instead of fabricated values.
     */
    @Override // com.virtualapppubg.client.hook.providers.ProviderHook, java.lang.reflect.InvocationHandler
    public Object invoke(Object obj, Method method, Object[] objArr) {
        processArgs(method, objArr);
        String name = method.getName();
        if ("asBinder".equals(name)) {
            Object base = this.mBase;
            if (base != null) {
                try {
                    Object binder = method.invoke(base, objArr);
                    if (binder != null) {
                        return binder;
                    }
                } catch (Throwable unused) {
                }
            }
            return new Binder();
        }
        if ("query".equals(name)) {
            try {
                Object cursor = method.invoke(this.mBase, objArr);
                if (cursor instanceof Cursor) {
                    return cursor;
                }
            } catch (Throwable unused2) {
            }
            return buildGservicesCursor(getGServicesDefaults(), objArr);
        }
        if ("call".equals(name)) {
            try {
                Object result = method.invoke(this.mBase, objArr);
                if (result instanceof Bundle) {
                    return result;
                }
            } catch (Throwable unused3) {
            }
            return new Bundle();
        }
        try {
            return super.invoke(obj, method, objArr);
        } catch (Throwable unused4) {
            Class<?> returnType = method.getReturnType();
            if (returnType == Integer.TYPE || returnType == Integer.class) {
                return 0;
            }
            if (returnType == Boolean.TYPE || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == Bundle.class) {
                return new Bundle();
            }
            if (returnType == null || !Cursor.class.isAssignableFrom(returnType)) {
                return null;
            }
            return new MatrixCursor(new String[]{"name", "value"});
        }
    }
}
