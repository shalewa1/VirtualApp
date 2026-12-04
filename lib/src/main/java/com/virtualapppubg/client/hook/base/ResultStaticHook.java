package com.virtualapppubg.client.hook.base;

import java.lang.reflect.Method;

public class ResultStaticHook extends StaticHook {
    public final Object a;

    public ResultStaticHook(String str, Object obj) {
        super(str);
        this.a = obj;
    }

    public Object getResult() {
        return this.a;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        return this.a;
    }
}
