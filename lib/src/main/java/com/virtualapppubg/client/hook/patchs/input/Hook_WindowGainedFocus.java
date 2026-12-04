package com.virtualapppubg.client.hook.patchs.input;

import android.view.inputmethod.EditorInfo;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.z2.a;
import java.lang.reflect.Method;

class Hook_WindowGainedFocus extends Hook {
    private Boolean noEditorInfo = null;
    private int editorInfoIndex = -1;

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "windowGainedFocus";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        EditorInfo editorInfo;
        if (this.noEditorInfo == null) {
            int iM0 = a.m0(EditorInfo.class, objArr);
            this.editorInfoIndex = iM0;
            this.noEditorInfo = Boolean.valueOf(iM0 == -1);
        }
        if (!this.noEditorInfo.booleanValue() && (editorInfo = (EditorInfo) objArr[this.editorInfoIndex]) != null && isAppPkg(editorInfo.packageName)) {
            editorInfo.packageName = getHostPkg();
        }
        return method.invoke(obj, objArr);
    }
}
