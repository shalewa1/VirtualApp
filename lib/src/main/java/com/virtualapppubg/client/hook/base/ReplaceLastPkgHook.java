package com.virtualapppubg.client.hook.base;

import com.virtualapppubg.client.hook.utils.HookUtils;
import java.lang.reflect.Method;

public class ReplaceLastPkgHook extends StaticHook {
    public ReplaceLastPkgHook(String str) {
        super(str);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean beforeHook(Object obj, Method method, Object... objArr) {
        HookUtils.replaceLastAppPkg(objArr);
        return super.beforeHook(obj, method, objArr);
    }
}
