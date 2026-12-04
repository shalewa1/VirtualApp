package com.virtualapppubg.client.hook.base;

import android.text.TextUtils;
import com.virtualapppubg.internal.t2.a;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public class HookObject<T> implements a {
    private static final String TAG = "HookObject";
    private Map<String, Hook> internalHookMapping;
    private T mBaseObject;
    private T mProxyObject;

    public class HookHandler implements InvocationHandler {
        private HookHandler() {
        }

        @Override // java.lang.reflect.InvocationHandler
        public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
            try {
                return HookObject.this.onInvoke(obj, method, objArr);
            } catch (Throwable th) {
                if (th instanceof InvocationTargetException) {
                    throw th.getCause();
                }
                throw th;
            }
        }
    }

    public HookObject(ClassLoader classLoader, T t, Class<?>... clsArr) {
        this.internalHookMapping = new HashMap();
        this.mBaseObject = t;
        if (t != null) {
            this.mProxyObject = (T) Proxy.newProxyInstance(classLoader, clsArr == null ? t.getClass().getInterfaces() : clsArr, new HookHandler());
        }
    }

    @Override // com.virtualapppubg.internal.t2.a
    public void addHook(Hook hook) {
        if (hook == null || TextUtils.isEmpty(hook.getName()) || this.internalHookMapping.containsKey(hook.getName())) {
            return;
        }
        this.internalHookMapping.put(hook.getName(), hook);
    }

    @Override // com.virtualapppubg.internal.t2.a
    public T getBaseObject() {
        return this.mBaseObject;
    }

    public <H extends Hook> H getHook(String str) {
        return (H) this.internalHookMapping.get(str);
    }

    public int getHookCount() {
        return this.internalHookMapping.size();
    }

    @Override // com.virtualapppubg.internal.t2.a
    public T getProxyObject() {
        return this.mProxyObject;
    }

    public Object onInvoke(Object obj, Method method, Object[] objArr) throws Throwable {
        Hook hook = getHook(method.getName());
        if (hook == null || !hook.isEnable() || !hook.beforeHook(this.mBaseObject, method, objArr)) {
            return method.invoke(this.mBaseObject, objArr);
        }
        return hook.afterHook(this.mBaseObject, method, objArr, hook.onHook(this.mBaseObject, method, objArr));
    }

    public void removeAllHook() {
        this.internalHookMapping.clear();
    }

    public Hook removeHook(String str) {
        return this.internalHookMapping.remove(str);
    }

    public HookObject(T t) {
        this(t, (Class<?>[]) null);
    }

    public void removeHook(Hook hook) {
        if (hook != null) {
            removeHook(hook.getName());
        }
    }

    public HookObject(T t, Class<?>... clsArr) {
        this(t == null ? null : t.getClass().getClassLoader(), t, clsArr);
    }
}
