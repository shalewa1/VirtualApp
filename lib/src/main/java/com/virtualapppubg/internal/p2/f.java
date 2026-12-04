package com.virtualapppubg.internal.p2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public abstract class f {
    public static final ArrayList<String> a;
    public static final HashMap<String, String> b;

    static {
        ArrayList<String> arrayList = new ArrayList<>(1);
        a = arrayList;
        HashMap<String, String> map = new HashMap<>();
        b = map;
        arrayList.add("android.appwidget.action.APPWIDGET_UPDATE");
        map.put("android.intent.action.PACKAGE_ADDED", "Virtual.android.intent.action.PACKAGE_ADDED");
        map.put("android.intent.action.PACKAGE_REMOVED", "Virtual.android.intent.action.PACKAGE_REMOVED");
        map.put("android.intent.action.PACKAGE_CHANGED", "Virtual.android.intent.action.PACKAGE_CHANGED");
    }

    public static String a(String str) {
        for (Map.Entry<String, String> entry : b.entrySet()) {
            if (entry.getValue().equals(str)) {
                return entry.getKey();
            }
        }
        return null;
    }
}
