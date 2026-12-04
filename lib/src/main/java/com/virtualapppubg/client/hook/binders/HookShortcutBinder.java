package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.HookBinder;
import com.virtualapppubg.internal.w2.j;
import com.virtualapppubg.internal.z2.b;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

public class HookShortcutBinder extends HookBinder<IInterface> {
    private IInterface mProxy;

    public static class ShortcutHandler implements InvocationHandler {
        private final IInterface mBase;

        public ShortcutHandler(IInterface iInterface) {
            this.mBase = iInterface;
        }

        private Object getSafeDefault(Class<?> cls) {
            if (cls == Boolean.TYPE || cls == Boolean.class) {
                return Boolean.TRUE;
            }
            if (cls == Integer.TYPE || cls == Integer.class) {
                return 0;
            }
            if (cls == Long.TYPE || cls == Long.class) {
                return 0L;
            }
            if (cls != null && cls.getName().contains("ParceledListSlice")) {
                return j.b(new ArrayList());
            }
            if (cls == List.class) {
                return new ArrayList();
            }
            return null;
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
            String hostPkg = VirtualCore.getCore().getHostPkg();
            if (objArr != null && objArr.length > 0) {
                for (int i = 0; i < objArr.length; i++) {
                    Object obj2 = objArr[i];
                    if (obj2 instanceof String) {
                        String str = (String) obj2;
                        if (VirtualCore.getCore().isAppInstalled(str) && !hostPkg.equals(str)) {
                            objArr[i] = hostPkg;
                        }
                    }
                }
            }
            try {
                return method.invoke(this.mBase, objArr);
            } catch (SecurityException unused) {
                return getSafeDefault(method.getReturnType());
            } catch (InvocationTargetException e) {
                if (!(e.getCause() instanceof SecurityException)) {
                    throw e.getCause();
                }
                return getSafeDefault(method.getReturnType());
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    
    public IInterface mo0createInterface(IBinder iBinder) {
        try {
            IInterface iInterface = (IInterface) new b((Class) Class.forName("android.content.pm.IShortcutService$Stub")).b("asInterface", iBinder).a;
            if (iInterface != null) {
                this.mProxy = (IInterface) Proxy.newProxyInstance(iInterface.getClass().getClassLoader(), iInterface.getClass().getInterfaces(), new ShortcutHandler(iInterface));
            }
            return iInterface;
        } catch (Throwable unused) {
            return null;
        }
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder, com.virtualapppubg.internal.t2.a
    public IInterface getProxyObject() {
        IInterface iInterface = this.mProxy;
        return iInterface != null ? iInterface : super.getProxyObject();
    }

    @Override // com.virtualapppubg.client.hook.base.HookBinder
    public IBinder queryBaseBinder() {
        return ServiceManager.getService("shortcut");
    }
}
