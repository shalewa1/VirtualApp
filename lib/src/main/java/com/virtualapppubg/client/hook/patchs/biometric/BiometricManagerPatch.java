package com.virtualapppubg.client.hook.patchs.biometric;

import android.os.IInterface;
import android.os.ServiceManager;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookBiometricBinder;

public class BiometricManagerPatch extends PatchObject<IInterface, HookBiometricBinder> {
    private final HookBiometricBinder mAuthBinder = new HookBiometricBinder("auth", "android.hardware.biometrics.IAuthService$Stub");
    private final HookBiometricBinder mBiometricBinder = new HookBiometricBinder("biometric", "android.hardware.biometrics.IBiometricService$Stub");
    private final HookBiometricBinder mFingerprintBinder = new HookBiometricBinder("fingerprint", "android.hardware.fingerprint.IFingerprintService$Stub");

    @Override // com.virtualapppubg.client.hook.base.PatchObject
    public HookBiometricBinder initHookObject() {
        return this.mAuthBinder;
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public void inject() {
        try {
            this.mAuthBinder.injectService("auth");
        } catch (Throwable unused) {
        }
        try {
            this.mBiometricBinder.injectService("biometric");
        } catch (Throwable unused2) {
        }
        try {
            this.mFingerprintBinder.injectService("fingerprint");
        } catch (Throwable unused3) {
        }
    }

    @Override // com.virtualapppubg.client.hook.base.PatchObject, com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return (this.mAuthBinder.getBaseBinder() == null || ServiceManager.getService("auth") == this.mAuthBinder) ? false : true;
    }
}
