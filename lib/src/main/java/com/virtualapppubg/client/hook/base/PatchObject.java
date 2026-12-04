package com.virtualapppubg.client.hook.base;

import android.os.Build;
import com.virtualapppubg.internal.t2.a;
import com.virtualapppubg.internal.t2.b;
import java.lang.reflect.Constructor;

public abstract class PatchObject<T, H extends a> implements b {
    protected T baseObject;
    protected H hookObject;

    public PatchObject() {
        this(null);
    }

    public void addHook(Hook hook) {
        this.hookObject.addHook(hook);
    }

    public void afterHookApply(H h) {
    }

    
    public void applyHooks() {
        if (this.hookObject == null) {
            return;
        }
        Patch patch = (Patch) getClass().getAnnotation(Patch.class);
        int i = Build.VERSION.SDK_INT;
        if (patch != null) {
            for (Class<? extends Hook> cls : patch.value()) {
                ApiLimit apiLimit = (ApiLimit) cls.getAnnotation(ApiLimit.class);
                if (apiLimit != null) {
                    int iStart = apiLimit.start();
                    int iEnd = apiLimit.end();
                    boolean z = true;
                    boolean z2 = iStart == -1 || i > iStart;
                    if (iEnd != -1 && i >= iEnd) {
                        z = false;
                    }
                    if (z2 && z) {
                        addHook(cls);
                    }
                } else {
                    addHook(cls);
                }
            }
        }
    }

    public H getHookObject() {
        return this.hookObject;
    }

    public abstract H initHookObject();

    @Override // com.virtualapppubg.internal.t2.b
    public abstract void inject() throws Throwable;

    @Override // com.virtualapppubg.internal.t2.b
    public abstract /* synthetic */ boolean isEnvBad();

    public PatchObject(T t) {
        this.baseObject = t;
        this.hookObject = (H) initHookObject();
        applyHooks();
        afterHookApply(this.hookObject);
    }

    private void addHook(Class<? extends Hook> cls) {
        try {
            Constructor<?> constructor = cls.getDeclaredConstructors()[0];
            if (!constructor.isAccessible()) {
                constructor.setAccessible(true);
            }
            this.hookObject.addHook((Hook) (constructor.getParameterTypes().length == 0 ? constructor.newInstance(new Object[0]) : constructor.newInstance(this)));
        } catch (Throwable th) {
            throw new RuntimeException("Unable to instance Hook : " + cls + " : " + th.getMessage());
        }
    }
}
