package com.virtualapppubg.client.hook.patchs.am;

import android.content.ComponentName;
import android.content.IIntentReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.IBinder;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.client.hook.utils.HookUtils;
import com.virtualapppubg.internal.p2.f;
import com.virtualapppubg.internal.z2.b;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.WeakHashMap;

class Hook_RegisterReceiver extends Hook {
    public final WeakHashMap a = new WeakHashMap();
    private static final int IDX_IIntentReceiver = 2;
    private static final int IDX_RequiredPermission = 4;
    private static final int IDX_IntentFilter = 3;

    public static class ProxyIIntentReceiver extends IIntentReceiver.Stub {
        public final IIntentReceiver a;

        public ProxyIIntentReceiver(IIntentReceiver iIntentReceiver) {
            this.a = iIntentReceiver;
        }

        public void performReceive(Intent intent, int i, String str, Bundle bundle, boolean z, boolean z2) {
            performReceive(intent, i, str, bundle, z, z2, 0);
        }

        public void performReceive(Intent intent, int i, String str, Bundle bundle, boolean z, boolean z2, int i2) {
            try {
                String action = intent.getAction();
                String strA = f.a(action);
                if (strA != null) {
                    intent.setAction(strA);
                }
                ComponentName originComponentName = VirtualCore.getOriginComponentName(action);
                if (originComponentName != null) {
                    intent.setComponent(originComponentName);
                    intent.setAction(null);
                }
                this.a.performReceive(intent, i, str, bundle, z, z2, i2);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void a(IntentFilter intentFilter) {
        if (intentFilter != null) {
            List list = (List) new b(intentFilter).f("mActions");
            ArrayList arrayList = new ArrayList();
            ListIterator listIterator = list.listIterator();
            while (listIterator.hasNext()) {
                String str = (String) listIterator.next();
                if (f.a.contains(str)) {
                    listIterator.remove();
                }
                String str2 = (String) f.b.get(str);
                if (str2 != null) {
                    listIterator.remove();
                    arrayList.add(str2);
                }
            }
            list.addAll(arrayList);
        }
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "registerReceiver";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Object obj2;
        if (objArr == null || objArr.length <= 1 || !(objArr[1] instanceof String)) {
            HookUtils.replaceFirstAppPkg(objArr);
        } else {
            objArr[1] = VirtualCore.getCore().getHostPkg();
        }
        String permissionBroadcast = VirtualCore.getPermissionBroadcast();
        Class<?>[] parameterTypes = method.getParameterTypes();
        int i = IDX_RequiredPermission;
        Class<?> cls = parameterTypes[i];
        if (cls == String.class) {
            objArr[i] = permissionBroadcast;
        } else if (cls == String[].class) {
            objArr[i] = new String[]{permissionBroadcast};
        }
        a((IntentFilter) objArr[IDX_IntentFilter]);
        int length = objArr.length;
        int i2 = IDX_IIntentReceiver;
        if (length > i2 && IIntentReceiver.class.isInstance(objArr[i2])) {
            IIntentReceiver iIntentReceiver = (IIntentReceiver) objArr[i2];
            if (!ProxyIIntentReceiver.class.isInstance(iIntentReceiver)) {
                IBinder iBinderAsBinder = iIntentReceiver.asBinder();
                WeakHashMap weakHashMap = this.a;
                Object proxyIIntentReceiver = (IIntentReceiver.Stub) weakHashMap.get(iBinderAsBinder);
                if (proxyIIntentReceiver == null) {
                    proxyIIntentReceiver = new ProxyIIntentReceiver(iIntentReceiver);
                    weakHashMap.put(iBinderAsBinder, proxyIIntentReceiver);
                }
                objArr[i2] = proxyIIntentReceiver;
                try {
                    WeakReference weakReference = (WeakReference) b.i(iIntentReceiver).f("mDispatcher");
                    if (weakReference != null && (obj2 = weakReference.get()) != null) {
                        b.i(obj2).m("mIIntentReceiver", proxyIIntentReceiver);
                    }
                } catch (Throwable unused) {
                }
            }
        }
        try {
            return method.invoke(obj, objArr);
        } catch (SecurityException unused2) {
            return null;
        }
    }
}
