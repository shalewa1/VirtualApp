package com.virtualapppubg.client.hook.base;

import android.annotation.TargetApi;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.text.TextUtils;
import com.virtualapppubg.internal.t2.a;
import java.io.FileDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public abstract class HookBinder<Interface extends IInterface> implements a, IBinder {
    private static final String TAG = "HookBinder";
    private static Map<String, IBinder> sCache;
    private IBinder baseBinder;
    private Map<String, Hook> internalHookMapping = new HashMap();
    private Interface mBaseObject;
    private Interface mProxyObject;

    public class HookHandler implements InvocationHandler {
        private HookHandler() {
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
            try {
                return HookBinder.this.onInvoke(obj, method, objArr);
            } catch (Throwable th) {
                if (th instanceof InvocationTargetException) {
                    throw th.getCause();
                }
                throw th;
            }
        }
    }

    static {
        try {
            Class.forName(ServiceManager.class.getName());
            Field declaredField = ServiceManager.class.getDeclaredField("sCache");
            declaredField.setAccessible(true);
            sCache = (Map) declaredField.get(null);
        } catch (Throwable unused) {
        }
    }

    public HookBinder() {
        bind();
    }

    public static Map<String, IBinder> getsCache() {
        return sCache;
    }

    @Override // com.virtualapppubg.internal.t2.a
    public void addHook(Hook hook) {
        if (hook == null || TextUtils.isEmpty(hook.getName())) {
            return;
        }
        this.internalHookMapping.put(hook.getName(), hook);
    }

    public final void bind() {
        IBinder iBinderQueryBaseBinder = queryBaseBinder();
        this.baseBinder = iBinderQueryBaseBinder;
        if (iBinderQueryBaseBinder != null) {
            Interface r0 = (Interface) mo0createInterface(iBinderQueryBaseBinder);
            this.mBaseObject = r0;
            this.mProxyObject = (Interface) Proxy.newProxyInstance(r0.getClass().getClassLoader(), this.mBaseObject.getClass().getInterfaces(), new HookHandler());
        }
    }

    
    public abstract Interface mo0createInterface(IBinder iBinder);

    @Override // android.os.IBinder
    public void dump(FileDescriptor fileDescriptor, String[] strArr) throws RemoteException {
        IBinder iBinder = this.baseBinder;
        if (iBinder != null) {
            iBinder.dump(fileDescriptor, strArr);
        }
    }

    @Override // android.os.IBinder
    @TargetApi(13)
    public void dumpAsync(FileDescriptor fileDescriptor, String[] strArr) throws RemoteException {
        IBinder iBinder = this.baseBinder;
        if (iBinder != null) {
            iBinder.dumpAsync(fileDescriptor, strArr);
        }
    }

    public IBinder getBaseBinder() {
        return this.baseBinder;
    }

    @Override // com.virtualapppubg.internal.t2.a
    public Interface getBaseObject() {
        return this.mBaseObject;
    }

    public IBinder getExtension() throws RemoteException {
        IBinder iBinder = this.baseBinder;
        if (iBinder == null) {
            return null;
        }
        try {
            return (IBinder) iBinder.getClass().getMethod("getExtension", new Class[0]).invoke(this.baseBinder, new Object[0]);
        } catch (Throwable unused) {
            return null;
        }
    }

    public <H extends Hook> H getHook(String str) {
        return (H) this.internalHookMapping.get(str);
    }

    public int getHookCount() {
        return this.internalHookMapping.size();
    }

    @Override // android.os.IBinder
    public String getInterfaceDescriptor() throws RemoteException {
        IBinder iBinder = this.baseBinder;
        if (iBinder != null) {
            return iBinder.getInterfaceDescriptor();
        }
        return null;
    }

    @Override // com.virtualapppubg.internal.t2.a
    public Interface getProxyObject() {
        return this.mProxyObject;
    }

    public void injectService(String str) {
        if (this.baseBinder == null) {
            return;
        }
        Map<String, IBinder> map = sCache;
        if (map == null) {
            throw new IllegalStateException("ServiceManager is invisible.");
        }
        map.remove(str);
        sCache.put(str, this);
    }

    @Override // android.os.IBinder
    public boolean isBinderAlive() {
        IBinder iBinder = this.baseBinder;
        return iBinder != null && iBinder.isBinderAlive();
    }

    @Override // android.os.IBinder
    public void linkToDeath(IBinder.DeathRecipient deathRecipient, int i) throws RemoteException {
        IBinder iBinder = this.baseBinder;
        if (iBinder != null) {
            iBinder.linkToDeath(deathRecipient, i);
        }
    }

    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        if ("asBinder".equals(method.getName())) {
            return this;
        }
        Hook hook = getHook(method.getName());
        if (hook != null && hook.isEnable() && hook.beforeHook(this.mBaseObject, method, objArr)) {
            return hook.afterHook(this.mBaseObject, method, objArr, hook.onHook(this.mBaseObject, method, objArr));
        }
        try {
            return method.invoke(this.mBaseObject, objArr);
        } catch (Throwable th) {
            th = th;
            if ((th instanceof InvocationTargetException) && th.getCause() != null) {
                th = th.getCause();
            }
            String lowerCase = th.getMessage() != null ? th.getMessage().toLowerCase() : "";
            if ((!(th instanceof IllegalStateException) && !(th instanceof UnsupportedOperationException)) || (!lowerCase.contains("not implemented") && !lowerCase.contains("method is not implemented"))) {
                throw th;
            }
            Class<?> returnType = method.getReturnType();
            if (returnType == Boolean.TYPE) {
                return Boolean.FALSE;
            }
            if (returnType == Integer.TYPE) {
                return 0;
            }
            return returnType == Long.TYPE ? 0L : null;
        }
    }

    @Override // android.os.IBinder
    public boolean pingBinder() {
        IBinder iBinder = this.baseBinder;
        return iBinder != null && iBinder.pingBinder();
    }

    public abstract IBinder queryBaseBinder();

    @Override // android.os.IBinder
    public IInterface queryLocalInterface(String str) {
        return getProxyObject();
    }

    public void removeAllHook() {
        this.internalHookMapping.clear();
    }

    public Hook removeHook(String str) {
        return this.internalHookMapping.remove(str);
    }

    public void restoreService(String str) {
        IBinder iBinder;
        Map<String, IBinder> map = sCache;
        if (map == null || map.remove(str) == null || (iBinder = this.baseBinder) == null) {
            return;
        }
        sCache.put(str, iBinder);
    }

    @Override // android.os.IBinder
    public boolean transact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
        IBinder iBinder = this.baseBinder;
        if (iBinder != null) {
            return iBinder.transact(i, parcel, parcel2, i2);
        }
        return false;
    }

    @Override // android.os.IBinder
    public boolean unlinkToDeath(IBinder.DeathRecipient deathRecipient, int i) {
        IBinder iBinder = this.baseBinder;
        return iBinder != null && iBinder.unlinkToDeath(deathRecipient, i);
    }

    public void removeHook(Hook hook) {
        if (hook != null) {
            removeHook(hook.getName());
        }
    }
}
