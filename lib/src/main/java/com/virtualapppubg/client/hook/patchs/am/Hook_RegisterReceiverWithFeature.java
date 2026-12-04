package com.virtualapppubg.client.hook.patchs.am;

import android.content.IIntentReceiver;
import android.content.IntentFilter;
import android.os.IBinder;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.utils.HookUtils;
import com.virtualapppubg.internal.z2.b;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

class Hook_RegisterReceiverWithFeature extends Hook_RegisterReceiver {
    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_RegisterReceiver, com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "registerReceiverWithFeature";
    }

    @Override // com.virtualapppubg.client.hook.patchs.am.Hook_RegisterReceiver, com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Object obj2;
        if (objArr == null || objArr.length <= 1 || !(objArr[1] instanceof String)) {
            HookUtils.replaceFirstAppPkg(objArr);
        } else {
            objArr[1] = VirtualCore.getCore().getHostPkg();
        }
        String permissionBroadcast = VirtualCore.getPermissionBroadcast();
        if (objArr != null && objArr.length > 5 && objArr[5] != null) {
            Class<?> cls = method.getParameterTypes()[5];
            if (cls == String.class) {
                objArr[5] = permissionBroadcast;
            } else if (cls == String[].class) {
                objArr[5] = new String[]{permissionBroadcast};
            }
        }
        if (objArr != null && objArr.length > 4) {
            Object obj3 = objArr[4];
            if (obj3 instanceof IntentFilter) {
                Hook_RegisterReceiver.a((IntentFilter) obj3);
            }
        }
        if (objArr != null && objArr.length > 3) {
            Object obj4 = objArr[3];
            if (obj4 instanceof IIntentReceiver) {
                IIntentReceiver iIntentReceiver = (IIntentReceiver) obj4;
                if (!Hook_RegisterReceiver.ProxyIIntentReceiver.class.isInstance(iIntentReceiver)) {
                    IBinder iBinderAsBinder = iIntentReceiver.asBinder();
                    WeakHashMap weakHashMap = this.a;
                    Object proxyIIntentReceiver = (IIntentReceiver.Stub) weakHashMap.get(iBinderAsBinder);
                    if (proxyIIntentReceiver == null) {
                        proxyIIntentReceiver = new Hook_RegisterReceiver.ProxyIIntentReceiver(iIntentReceiver);
                        weakHashMap.put(iBinderAsBinder, proxyIIntentReceiver);
                    }
                    objArr[3] = proxyIIntentReceiver;
                    try {
                        WeakReference weakReference = (WeakReference) b.i(iIntentReceiver).f("mDispatcher");
                        if (weakReference != null && (obj2 = weakReference.get()) != null) {
                            b.i(obj2).m("mIIntentReceiver", proxyIIntentReceiver);
                        }
                    } catch (Throwable unused) {
                    }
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
