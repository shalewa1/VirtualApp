package com.virtualapppubg.client.hook.patchs.input;

import android.view.inputmethod.EditorInfo;
import com.virtualapppubg.client.hook.base.Hook;
import java.lang.reflect.Method;

class Hook_StartInput extends Hook {
    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "startInput";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        if (objArr.length > 2) {
            Object obj2 = objArr[2];
            if (obj2 instanceof EditorInfo) {
                EditorInfo editorInfo = (EditorInfo) obj2;
                if (isAppPkg(editorInfo.packageName)) {
                    editorInfo.packageName = getHostPkg();
                }
            }
        }
        return method.invoke(obj, objArr);
    }
}
