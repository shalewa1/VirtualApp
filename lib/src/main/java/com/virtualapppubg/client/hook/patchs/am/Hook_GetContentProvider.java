package com.virtualapppubg.client.hook.patchs.am;

import android.app.IActivityManager;
import android.content.IContentProvider;
import android.content.pm.ApplicationInfo;
import android.content.pm.ProviderInfo;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Process;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.providers.GservicesProviderHook;
import com.virtualapppubg.client.hook.providers.ProviderHook;
import com.virtualapppubg.internal.u2.c;
import com.virtualapppubg.internal.u2.e;
import com.virtualapppubg.internal.z2.a;
import com.virtualapppubg.internal.z2.b;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

class Hook_GetContentProvider extends Hook {
    public Hook_GetContentProvider() {
    }

    private static Object createMockGsfHolder(final String authority) {
        try {
            ProviderInfo providerInfo = new ProviderInfo();
            providerInfo.authority = authority;
            if (authority != null && authority.startsWith("com.google.android.gms")) {
                providerInfo.packageName = "com.google.android.gms";
            } else {
                providerInfo.packageName = "com.google.android.gsf";
            }
            if (authority != null && authority.startsWith("com.google.android.gms")) {
                providerInfo.name = "com.google.android.gms.chimera.container.DynamiteModuleProvider";
            } else {
                providerInfo.name = "com.google.android.gsf.gservices.GservicesProvider";
            }
            if (VirtualCore.getCore().getContext() != null) {
                try {
                    ApplicationInfo hostInfo = VirtualCore.getCore().getContext().getApplicationInfo();
                    if (hostInfo != null) {
                        ApplicationInfo appInfo = new ApplicationInfo(hostInfo);
                        providerInfo.applicationInfo = appInfo;
                        appInfo.packageName = "com.google.android.gsf";
                    }
                } catch (Throwable unused) {
                }
            }
            if (providerInfo.applicationInfo == null) {
                ApplicationInfo appInfo = new ApplicationInfo();
                providerInfo.applicationInfo = appInfo;
                appInfo.packageName = "com.google.android.gsf";
                appInfo.uid = Process.myUid();
                providerInfo.applicationInfo.enabled = true;
            }
            ClassLoader cl = IContentProvider.class.getClassLoader();
            if (cl == null) {
                cl = Hook_GetContentProvider.class.getClassLoader();
            }
            final Binder fakeBinder = new Binder();
            final String auth = authority;
            IContentProvider innerProxy = (IContentProvider) Proxy.newProxyInstance(
                    cl, new Class[]{IContentProvider.class},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("asBinder".equals(name)) return fakeBinder;
                        if ("getInterfaceDescriptor".equals(name)) return "android.content.IContentProvider";
                        return null;
                    });
            IContentProvider wrappedProvider = (IContentProvider) Proxy.newProxyInstance(
                    cl, new Class[]{IContentProvider.class},
                    new GservicesProviderHook(innerProxy));
            if (Build.VERSION.SDK_INT >= 26) {
                Class<?> holderClass = Class.forName("android.app.ContentProviderHolder");
                Constructor<?> ctor = null;
                try {
                    ctor = holderClass.getDeclaredConstructor(ProviderInfo.class);
                    ctor.setAccessible(true);
                } catch (Throwable unused) {
                }
                Object holder;
                if (ctor != null) {
                    holder = ctor.newInstance(providerInfo);
                } else {
                    holder = b.h(holderClass).c(new Object[]{providerInfo}).e();
                }
                b.i(holder).m("provider", wrappedProvider);
                b.i(holder).m("noReleaseNeeded", Boolean.TRUE);
                return holder;
            } else {
                IActivityManager.ContentProviderHolder holder =
                        new IActivityManager.ContentProviderHolder(providerInfo);
                holder.provider = wrappedProvider;
                holder.noReleaseNeeded = true;
                return holder;
            }
        } catch (Throwable unused) {
            return null;
        }
    }

    private static boolean isGsfOrGoogleProvider(String authority) {
        if (authority == null) return false;
        if (authority.contains("gsf.gservices")) return true;
        if (authority.startsWith("com.google.android.gsf")) return true;
        if (authority.startsWith("com.google.android.gms")) return true;
        if (authority.contains(".chimera")) return true;
        if (authority.contains(".phenotype")) return true;
        if (authority.startsWith("com.google.")) return true;
        if (authority.equals("com.google.settings")) return true;
        if (authority.contains("subscribedfeeds")) return true;
        if (authority.contains("setupwizard")) return true;
        return false;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "getContentProvider";
    }

    public int getProviderNameIndex() {
        return 1;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        int nameIndex = getProviderNameIndex();
        if ("getContentProvider".equals(getName())) {
            if (Build.VERSION.SDK_INT >= 29) {
                if (objArr != null && objArr.length > 1 && (objArr[1] instanceof String)) {
                    objArr[1] = getHostPkg();
                }
                nameIndex = 2;
            }
        } else {
            if (objArr != null) {
                for (int i = 0; i < objArr.length; i++) {
                    if (objArr[i] instanceof String) {
                        String s = (String) objArr[i];
                        if (VirtualCore.getCore().isAppInstalled(s) && !getHostPkg().equals(s)) {
                            objArr[i] = getHostPkg();
                        }
                    }
                }
            }
        }
        if (objArr != null && objArr.length > 0) {
            a.J(objArr);
        }
        String authority = null;
        if (objArr != null && objArr.length > nameIndex && (objArr[nameIndex] instanceof String)) {
            authority = (String) objArr[nameIndex];
        } else if (objArr != null && objArr.length > 1 && (objArr[1] instanceof String)) {
            authority = (String) objArr[1];
        }
        if (authority != null) {
            // Fast path: Google/GSF authority — return mock holder immediately
            if (isGsfOrGoogleProvider(authority)) {
                Object mock = createMockGsfHolder(authority);
                if (mock != null) return mock;
            }
            String hostPkg = getHostPkg();
            if (authority.equals(com.virtualapppubg.internal.v2.b.c())
                    || (hostPkg != null && authority.startsWith(hostPkg))) {
                return method.invoke(obj, objArr);
            }
            ProviderInfo providerInfo;
            try {
                providerInfo = e.a().f(authority, 0);
            } catch (Throwable unused) {
                providerInfo = null;
            }
            if (providerInfo != null) {
                if (hostPkg != null && hostPkg.equals(providerInfo.packageName)) {
                    return method.invoke(obj, objArr);
                }
                IActivityManager.ContentProviderHolder holder;
                try {
                    holder = c.g().f(authority);
                } catch (Throwable unused) {
                    holder = null;
                }
                if (holder == null || holder.provider == null) {
                    if (isGsfOrGoogleProvider(authority)) return createMockGsfHolder(authority);
                    return null;
                }
                ProviderInfo info = holder.info;
                try {
                    if (info != null && info.applicationInfo == null
                            && VirtualCore.getCore().getContext() != null) {
                        ApplicationInfo hostInfo = VirtualCore.getCore().getContext().getApplicationInfo();
                        if (hostInfo != null) {
                            ApplicationInfo ai = new ApplicationInfo(hostInfo);
                            info.applicationInfo = ai;
                            ai.packageName = info.packageName;
                        }
                    }
                } catch (Throwable unused) {
                }
                IContentProvider provider = holder.provider;
                try {
                    ProviderHook.HookFetcher fetcher = ProviderHook.fetchHook(authority);
                    if (fetcher != null) {
                        ProviderHook hook = fetcher.fetch(provider);
                        ClassLoader cl = provider.getClass().getClassLoader();
                        if (cl == null) cl = IContentProvider.class.getClassLoader();
                        if (cl == null) cl = ClassLoader.getSystemClassLoader();
                        provider = (IContentProvider) Proxy.newProxyInstance(
                                cl, new Class[]{IContentProvider.class}, hook);
                    }
                } catch (Throwable unused) {
                }
                if (Build.VERSION.SDK_INT >= 26) {
                    try {
                        Object platformHolder = b.h(Class.forName("android.app.ContentProviderHolder"))
                                .c(info).e();
                        b.i(platformHolder).m("provider", provider);
                        b.i(platformHolder).m("noReleaseNeeded", Boolean.valueOf(holder.noReleaseNeeded));
                        return platformHolder;
                    } catch (Throwable unused) {
                    }
                }
                holder.provider = provider;
                return holder;
            }
        }
        Object result;
        try {
            result = method.invoke(obj, objArr);
        } catch (SecurityException | IllegalArgumentException | IllegalStateException
                | NullPointerException unused) {
            result = null;
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if ((cause instanceof SecurityException)
                    || (cause instanceof IllegalArgumentException)
                    || (cause instanceof IllegalStateException)
                    || (cause instanceof NullPointerException)) {
                result = null;
            } else {
                if (cause != null) throw cause;
                throw e;
            }
        }
        if (result == null) {
            if (authority != null && isGsfOrGoogleProvider(authority)) {
                return createMockGsfHolder(authority);
            }
            return null;
        }
        try {
            b reflect = b.i(result);
            IContentProvider provider2 = (IContentProvider) reflect.f("provider");
            if (provider2 == null) return null;
            if (authority != null && ProviderHook.fetchHook(authority) != null) {
                ProviderHook.HookFetcher fetcher = ProviderHook.fetchHook(authority);
                if (fetcher != null) {
                    ProviderHook hook = fetcher.fetch(provider2);
                    ClassLoader cl = provider2.getClass().getClassLoader();
                    if (cl == null) cl = IContentProvider.class.getClassLoader();
                    if (cl == null) cl = ClassLoader.getSystemClassLoader();
                    reflect.m("provider", (IContentProvider) Proxy.newProxyInstance(
                            cl, new Class[]{IContentProvider.class}, hook));
                }
            }
        } catch (Throwable unused) {
        }
        try {
            ProviderInfo info2 = (ProviderInfo) b.i(result).f("info");
            if (info2 != null && info2.applicationInfo == null
                    && VirtualCore.getCore().getContext() != null) {
                ApplicationInfo hostInfo = VirtualCore.getCore().getContext().getApplicationInfo();
                if (hostInfo != null) {
                    ApplicationInfo ai = new ApplicationInfo(hostInfo);
                    info2.applicationInfo = ai;
                    ai.packageName = info2.packageName;
                }
            }
        } catch (Throwable unused) {
        }
        return result;
    }
}
