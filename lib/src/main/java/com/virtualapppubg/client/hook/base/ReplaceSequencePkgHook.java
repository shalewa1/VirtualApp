package com.virtualapppubg.client.hook.base;

import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.Method;

public class ReplaceSequencePkgHook extends StaticHook {
    private int sequence;

    public ReplaceSequencePkgHook(String str, int i) {
        super(str);
        this.sequence = i;
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        HookUtils.replaceSequenceAppPkg(objArr, this.sequence);
        return super.beforeHook(obj, method, objArr);
    }
}
