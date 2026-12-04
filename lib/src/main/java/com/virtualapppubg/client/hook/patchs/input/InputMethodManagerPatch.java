package com.virtualapppubg.client.hook.patchs.input;

import android.view.inputmethod.InputMethodManager;
import com.android.internal.view.IInputMethodManager;
import com.virtualapppubg.client.hook.base.Patch;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookIMMBinder;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Patch({Hook_StartInput.class, Hook_WindowGainedFocus.class})
public class InputMethodManagerPatch extends PatchObject<IInputMethodManager, HookIMMBinder> {
    /**
     * InputMethodManager.getInstance() is a hidden static method; the APK calls it directly and
     * falls back to the static sInstance field when the method is missing.
     */
    private static InputMethodManager getInstance() {
        try {
            Method method = InputMethodManager.class.getDeclaredMethod("getInstance", new Class[0]);
            method.setAccessible(true);
            return (InputMethodManager) method.invoke(null, new Object[0]);
        } catch (Throwable unused) {
            try {
                Field declaredField = InputMethodManager.class.getDeclaredField("sInstance");
                declaredField.setAccessible(true);
                return (InputMethodManager) declaredField.get(null);
            } catch (Throwable unused2) {
                return null;
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookIMMBinder initHookObject() {
        return new HookIMMBinder();
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() throws IllegalAccessException, NoSuchFieldException {
        InputMethodManager inputMethodManagerPatch = getInstance();
        if (inputMethodManagerPatch != null) {
            Field declaredField = InputMethodManager.class.getDeclaredField("mService");
            declaredField.setAccessible(true);
            declaredField.set(inputMethodManagerPatch, getHookObject().getProxyObject());
        }
        getHookObject().injectService("input_method");
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        try {
            Field declaredField = InputMethodManager.class.getDeclaredField("mService");
            declaredField.setAccessible(true);
            return ((IInputMethodManager) declaredField.get(getInstance())) != getHookObject().getProxyObject();
        } catch (Throwable unused) {
            return false;
        }
    }
}
