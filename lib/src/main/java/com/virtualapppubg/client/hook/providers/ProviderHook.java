package com.virtualapppubg.client.hook.providers;

import android.app.ActivityThread;
import android.content.ContentProvider;
import android.content.Context;
import android.content.IContentProvider;
import android.content.pm.ProviderInfo;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.w2.l;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public class ProviderHook implements InvocationHandler {
    private static final Map<String, HookFetcher> PROVIDER_MAP;
    protected final Object mBase;

    public interface HookFetcher {
        ProviderHook fetch(IContentProvider iContentProvider);
    }

    static {
        HashMap map = new HashMap();
        PROVIDER_MAP = map;
        map.put("settings", new HookFetcher() { // from class: com.virtualapppubg.client.hook.providers.ProviderHook.1
            @Override // com.virtualapppubg.client.hook.providers.ProviderHook.HookFetcher
            public ProviderHook fetch(IContentProvider iContentProvider) {
                return new SettingsProviderHook(iContentProvider);
            }
        });
        map.put("downloads", new HookFetcher() { // from class: com.virtualapppubg.client.hook.providers.ProviderHook.2
            @Override // com.virtualapppubg.client.hook.providers.ProviderHook.HookFetcher
            public ProviderHook fetch(IContentProvider iContentProvider) {
                return new DownloadProviderHook(iContentProvider);
            }
        });
        HookFetcher hookFetcher = new HookFetcher() { // from class: com.virtualapppubg.client.hook.providers.ProviderHook.3
            @Override // com.virtualapppubg.client.hook.providers.ProviderHook.HookFetcher
            public ProviderHook fetch(IContentProvider iContentProvider) {
                return new GservicesProviderHook(iContentProvider);
            }
        };
        map.put("gservices", hookFetcher);
        map.put("com.google.android.gsf.gservices", hookFetcher);
    }

    public ProviderHook(Object obj) {
        this.mBase = obj;
    }

    public static HookFetcher fetchHook(String str) {
        HookFetcher hookFetcher = PROVIDER_MAP.get(str);
        return hookFetcher == null ? new HookFetcher() { // from class: com.virtualapppubg.client.hook.providers.ProviderHook.4
            @Override // com.virtualapppubg.client.hook.providers.ProviderHook.HookFetcher
            public ProviderHook fetch(IContentProvider iContentProvider) {
                return new ExternalProviderHook(iContentProvider);
            }
        } : hookFetcher;
    }

    public static void fixExistingProviders() {
        Field declaredField;
        String str;
        String str2;
        String str3;
        try {
            ActivityThread activityThreadMainThread = VirtualCore.mainThread();
            if (activityThreadMainThread == null) {
                return;
            }
            try {
                declaredField = ActivityThread.class.getDeclaredField("mProviderMap");
            } catch (NoSuchFieldException unused) {
                declaredField = null;
            }
            if (declaredField != null) {
                declaredField.setAccessible(true);
                Map map = (Map) declaredField.get(activityThreadMainThread);
                if (map != null) {
                    for (Map.Entry<?, ?> entry : ((Map<?, ?>) map).entrySet()) {
                        Object value = entry.getValue();
                        if (value != null) {
                            Field declaredField2 = null;
                            for (Class<?> superclass = value.getClass(); superclass != null && declaredField2 == null; superclass = superclass.getSuperclass()) {
                                try {
                                    declaredField2 = superclass.getDeclaredField("mProvider");
                                } catch (NoSuchFieldException unused2) {
                                }
                            }
                            if (declaredField2 != null) {
                                declaredField2.setAccessible(true);
                                Object obj = declaredField2.get(value);
                                if ((obj instanceof IContentProvider) && !Proxy.isProxyClass(obj.getClass())) {
                                    IContentProvider iContentProvider = (IContentProvider) obj;
                                    Object key = entry.getKey();
                                    if (key instanceof String) {
                                        str = (String) key;
                                    } else if (key != null) {
                                        try {
                                            Field declaredField3 = key.getClass().getDeclaredField("authority");
                                            declaredField3.setAccessible(true);
                                            str = (String) declaredField3.get(key);
                                        } catch (Throwable unused3) {
                                            str = "settings";
                                        }
                                    } else {
                                        str = "settings";
                                    }
                                    if (str == null || "settings".equals(str)) {
                                        try {
                                            Field declaredField4 = value.getClass().getDeclaredField("mNames");
                                            declaredField4.setAccessible(true);
                                            String[] strArr = (String[]) declaredField4.get(value);
                                            if (strArr != null && strArr.length > 0 && (str2 = strArr[0]) != null) {
                                                str = str2;
                                            }
                                        } catch (Throwable unused4) {
                                        }
                                    }
                                    if (str == null || "settings".equals(str)) {
                                        try {
                                            Field declaredField5 = value.getClass().getDeclaredField("mHolder");
                                            declaredField5.setAccessible(true);
                                            Object obj2 = declaredField5.get(value);
                                            if (obj2 != null) {
                                                Field declaredField6 = obj2.getClass().getDeclaredField("info");
                                                declaredField6.setAccessible(true);
                                                ProviderInfo providerInfo = (ProviderInfo) declaredField6.get(obj2);
                                                if (providerInfo != null && (str3 = providerInfo.authority) != null) {
                                                    str = str3;
                                                }
                                            }
                                        } catch (Throwable unused5) {
                                        }
                                    }
                                    ProviderHook providerHookFetch = fetchHook(str).fetch(iContentProvider);
                                    ClassLoader classLoader = iContentProvider.getClass().getClassLoader();
                                    if (classLoader == null) {
                                        classLoader = IContentProvider.class.getClassLoader();
                                    }
                                    if (classLoader == null) {
                                        classLoader = ClassLoader.getSystemClassLoader();
                                    }
                                    IContentProvider iContentProvider2 = (IContentProvider) Proxy.newProxyInstance(classLoader, new Class[]{IContentProvider.class}, providerHookFetch);
                                    declaredField2.set(value, iContentProvider2);
                                    try {
                                        Field declaredField7 = value.getClass().getDeclaredField("mHolder");
                                        declaredField7.setAccessible(true);
                                        Object obj3 = declaredField7.get(value);
                                        if (obj3 != null) {
                                            Field declaredField8 = obj3.getClass().getDeclaredField("provider");
                                            declaredField8.setAccessible(true);
                                            declaredField8.set(obj3, iContentProvider2);
                                        }
                                    } catch (Throwable unused6) {
                                    }
                                }
                            }
                            try {
                                Field declaredField9 = null;
                                for (Class<?> superclass2 = value.getClass(); superclass2 != null && declaredField9 == null; superclass2 = superclass2.getSuperclass()) {
                                    try {
                                        declaredField9 = superclass2.getDeclaredField("mLocalProvider");
                                    } catch (NoSuchFieldException unused7) {
                                    }
                                }
                                if (declaredField9 != null) {
                                    declaredField9.setAccessible(true);
                                    Object obj4 = declaredField9.get(value);
                                    if (obj4 instanceof ContentProvider) {
                                        Field declaredField10 = ContentProvider.class.getDeclaredField("mContext");
                                        declaredField10.setAccessible(true);
                                        Context context = (Context) declaredField10.get(obj4);
                                        if (context != null && !(context instanceof l)) {
                                            declaredField10.set(obj4, new l(context));
                                        }
                                    }
                                }
                            } catch (Throwable unused8) {
                            }
                        }
                    }
                }
            }
        } catch (Throwable unused9) {
        }
        fixSettingsProviderCache();
    }

    public static void fixSettingsProviderCache() {
        try {
            Class[] clsArr = {Settings.Global.class, Settings.System.class, Settings.Secure.class};
            for (int i = 0; i < 3; i++) {
                for (Field field : clsArr[i].getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) {
                        field.setAccessible(true);
                        Object obj = field.get(null);
                        if (obj != null) {
                            patchProviderInObject(obj);
                        } else {
                            continue;
                        }
                    }
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static void patchProviderInObject(Object obj) {
        if (obj == null) {
            return;
        }
        for (Class<?> superclass = obj.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
            for (Field field : superclass.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    Object obj2 = field.get(obj);
                    if (obj2 instanceof IContentProvider) {
                        if (!Proxy.isProxyClass(obj2.getClass())) {
                            IContentProvider iContentProvider = (IContentProvider) obj2;
                            SettingsProviderHook settingsProviderHook = new SettingsProviderHook(iContentProvider);
                            ClassLoader classLoader = iContentProvider.getClass().getClassLoader();
                            if (classLoader == null) {
                                classLoader = IContentProvider.class.getClassLoader();
                            }
                            if (classLoader == null) {
                                classLoader = ClassLoader.getSystemClassLoader();
                            }
                            field.set(obj, (IContentProvider) Proxy.newProxyInstance(classLoader, new Class[]{IContentProvider.class}, settingsProviderHook));
                        }
                    } else if (obj2 != null && !obj2.getClass().isPrimitive() && !obj2.getClass().getName().startsWith("java.") && !obj2.getClass().getName().startsWith("android.net.Uri")) {
                        for (Field field2 : obj2.getClass().getDeclaredFields()) {
                            field2.setAccessible(true);
                            Object obj3 = field2.get(obj2);
                            if ((obj3 instanceof IContentProvider) && !Proxy.isProxyClass(obj3.getClass())) {
                                IContentProvider iContentProvider2 = (IContentProvider) obj3;
                                SettingsProviderHook settingsProviderHook2 = new SettingsProviderHook(iContentProvider2);
                                ClassLoader classLoader2 = iContentProvider2.getClass().getClassLoader();
                                if (classLoader2 == null) {
                                    classLoader2 = IContentProvider.class.getClassLoader();
                                }
                                if (classLoader2 == null) {
                                    classLoader2 = ClassLoader.getSystemClassLoader();
                                }
                                field2.set(obj2, (IContentProvider) Proxy.newProxyInstance(classLoader2, new Class[]{IContentProvider.class}, settingsProviderHook2));
                            }
                        }
                    }
                } catch (Throwable unused) {
                }
            }
        }
    }

    public Bundle call(Method method, Object[] objArr) throws IllegalAccessException, InvocationTargetException {
        try {
            return (Bundle) method.invoke(this.mBase, objArr);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause == null || (!(cause instanceof NullPointerException) && (cause.getMessage() == null || !cause.getMessage().contains("Chimera")))) {
                throw e;
            }
            Log.w("VIRTUALAPPPUBG_GMS", "Suppressed Chimera exception in ProviderHook.call: " + cause);
            return new Bundle();
        } catch (Throwable th) {
            Log.w("VIRTUALAPPPUBG_GMS", "Suppressed exception in ProviderHook.call: " + th);
            return new Bundle();
        }
    }

    public Uri insert(Method method, Object[] objArr) throws IllegalAccessException, InvocationTargetException {
        return (Uri) method.invoke(this.mBase, objArr);
    }

    @Override // java.lang.reflect.InvocationHandler
    public Object invoke(Object obj, Method method, Object[] objArr) {
        try {
            processArgs(method, objArr);
        } catch (Throwable unused) {
        }
        try {
            String name = method.getName();
            if (!"asBinder".equals(name)) {
                if ("call".equals(name)) {
                    return call(method, objArr);
                }
                return "insert".equals(name) ? insert(method, objArr) : method.invoke(this.mBase, objArr);
            }
            Object obj2 = this.mBase;
            if (obj2 != null) {
                try {
                    Object objInvoke = method.invoke(obj2, objArr);
                    if (objInvoke != null) {
                        return objInvoke;
                    }
                } catch (Throwable unused2) {
                }
            }
            return new Binder();
        } catch (Throwable th) {
            if ((th instanceof InvocationTargetException) && th.getCause() != null) {
                th.getCause();
            }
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
            return new MatrixCursor(new String[]{"_id", "file_id", "font_ttc_index", "font_variation_settings", "font_weight", "font_italic", "result_code"});
        }
    }

    public void processArgs(Method method, Object... objArr) {
        if (objArr == null || objArr.length <= 0) {
            return;
        }
        a.J(objArr);
    }
}
