package com.virtualapppubg.internal.o2;

import android.os.Build;
import android.os.Process;
import android.util.Log;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.delegate.AppInstrumentation;
import com.virtualapppubg.client.hook.patchs.account.AccountManagerPatch;
import com.virtualapppubg.client.hook.patchs.advancedprotection.AdvancedProtectionManagerPatch;
import com.virtualapppubg.client.hook.patchs.alerm.AlarmManagerPatch;
import com.virtualapppubg.client.hook.patchs.am.ActivityClientPatch;
import com.virtualapppubg.client.hook.patchs.am.ActivityManagerPatch;
import com.virtualapppubg.client.hook.patchs.am.ActivityTaskManagerPatch;
import com.virtualapppubg.client.hook.patchs.am.HCallbackHook;
import com.virtualapppubg.client.hook.patchs.appops.AppOpsManagerPatch;
import com.virtualapppubg.client.hook.patchs.appwidget.AppWidgetManagerPatch;
import com.virtualapppubg.client.hook.patchs.audio.AudioManagerPatch;
import com.virtualapppubg.client.hook.patchs.autofill.AutoFillManagerPatch;
import com.virtualapppubg.client.hook.patchs.backup.BackupManagerPatch;
import com.virtualapppubg.client.hook.patchs.biometric.BiometricManagerPatch;
import com.virtualapppubg.client.hook.patchs.camera.CameraPatch;
import com.virtualapppubg.client.hook.patchs.clipboard.ClipBoardPatch;
import com.virtualapppubg.client.hook.patchs.content.ContentServicePatch;
import com.virtualapppubg.client.hook.patchs.crossprofile.CrossProfileAppsPatch;
import com.virtualapppubg.client.hook.patchs.deviceidentifiers.DeviceIdentifiersPatch;
import com.virtualapppubg.client.hook.patchs.devicepolicy.DevicePolicyManagerPatch;
import com.virtualapppubg.client.hook.patchs.display.DisplayManagerPatch;
import com.virtualapppubg.client.hook.patchs.dropbox.DropBoxManagerPatch;
import com.virtualapppubg.client.hook.patchs.graphics.GraphicsStatsPatch;
import com.virtualapppubg.client.hook.patchs.imms.MmsPatch;
import com.virtualapppubg.client.hook.patchs.input.InputMethodManagerPatch;
import com.virtualapppubg.client.hook.patchs.isub.SubPatch;
import com.virtualapppubg.client.hook.patchs.job.JobPatch;
import com.virtualapppubg.client.hook.patchs.location.LocationManagerPatch;
import com.virtualapppubg.client.hook.patchs.media.MediaRouterPatch;
import com.virtualapppubg.client.hook.patchs.media.MediaSessionPatch;
import com.virtualapppubg.client.hook.patchs.mount.MountServicePatch;
import com.virtualapppubg.client.hook.patchs.notification.NotificationManagerPatch;
import com.virtualapppubg.client.hook.patchs.phonesubinfo.PhoneSubInfoPatch;
import com.virtualapppubg.client.hook.patchs.pm.PackageManagerPatch;
import com.virtualapppubg.client.hook.patchs.pm.PermissionManagerPatch;
import com.virtualapppubg.client.hook.patchs.power.PowerManagerPatch;
import com.virtualapppubg.client.hook.patchs.restriction.RestrictionPatch;
import com.virtualapppubg.client.hook.patchs.safetycenter.SafetyCenterManagerPatch;
import com.virtualapppubg.client.hook.patchs.search.SearchManagerPatch;
import com.virtualapppubg.client.hook.patchs.shortcut.ShortcutManagerPatch;
import com.virtualapppubg.client.hook.patchs.supervision.SupervisionManagerPatch;
import com.virtualapppubg.client.hook.patchs.telephony.TelephonyPatch;
import com.virtualapppubg.client.hook.patchs.telephony_registry.TelephonyRegistryPatch;
import com.virtualapppubg.client.hook.patchs.user.UserManagerPatch;
import com.virtualapppubg.client.hook.patchs.vibrator.VibratorPatch;
import com.virtualapppubg.client.hook.patchs.wifi.WifiManagerPatch;
import com.virtualapppubg.client.hook.patchs.window.WindowManagerPatch;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public final class d {
    public static final /* synthetic */ int b = 0;
    public HashMap<Class<?>, com.virtualapppubg.internal.t2.b> a;

    public static d d() {
        return c.a;
    }

    public final void a(com.virtualapppubg.internal.t2.b bVar) {
        this.a.put(bVar.getClass(), bVar);
    }

    public final void b(com.virtualapppubg.internal.t2.b bVar) {
        if (bVar == null) {
            return;
        }
        try {
            a(bVar);
        } catch (Throwable th) {
            Log.e("PatchManager", "Failed to add patch: ".concat(bVar.getClass().getName()), th);
        }
    }

    public final void c() {
        for (com.virtualapppubg.internal.t2.b bVar : this.a.values()) {
            try {
                if (bVar.isEnvBad()) {
                    bVar.inject();
                }
            } catch (Throwable th) {
                Log.w("d", "checkEnv failed for ".concat(bVar.getClass().getSimpleName()), th);
            }
        }
    }

    public final void e() {
        if (c.b) {
            return;
        }
        try {
            b(new ActivityManagerPatch());
        } catch (Throwable th) {
            Log.e("PatchManager", "Error init ActivityManagerPatch", th);
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                b(new ActivityTaskManagerPatch());
            } catch (Throwable th2) {
                Log.e("PatchManager", "Error init ActivityTaskManagerPatch", th2);
            }
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                b(ActivityClientPatch.getDefault());
            } catch (Throwable th3) {
                Log.e("PatchManager", "Error init ActivityClientPatch", th3);
            }
        }
        try {
            b(new PackageManagerPatch());
        } catch (Throwable th4) {
            Log.e("PatchManager", "Error init PackageManagerPatch", th4);
        }
        if (VirtualCore.getCore().isVAppProcess()) {
            a(HCallbackHook.getDefault());
            a(AppInstrumentation.getDefault());
            this.a.put(DropBoxManagerPatch.class, new DropBoxManagerPatch());
            this.a.put(NotificationManagerPatch.class, new NotificationManagerPatch());
            this.a.put(LocationManagerPatch.class, new LocationManagerPatch());
            this.a.put(WindowManagerPatch.class, new WindowManagerPatch());
            this.a.put(ClipBoardPatch.class, new ClipBoardPatch());
            this.a.put(MountServicePatch.class, new MountServicePatch());
            this.a.put(BackupManagerPatch.class, new BackupManagerPatch());
            this.a.put(TelephonyPatch.class, new TelephonyPatch());
            this.a.put(PhoneSubInfoPatch.class, new PhoneSubInfoPatch());
            this.a.put(PowerManagerPatch.class, new PowerManagerPatch());
            this.a.put(TelephonyRegistryPatch.class, new TelephonyRegistryPatch());
            this.a.put(AppWidgetManagerPatch.class, new AppWidgetManagerPatch());
            this.a.put(AccountManagerPatch.class, new AccountManagerPatch());
            this.a.put(AudioManagerPatch.class, new AudioManagerPatch());
            this.a.put(SearchManagerPatch.class, new SearchManagerPatch());
            this.a.put(AlarmManagerPatch.class, new AlarmManagerPatch());
            this.a.put(MediaRouterPatch.class, new MediaRouterPatch());
            int i = Build.VERSION.SDK_INT;
            this.a.put(MediaSessionPatch.class, new MediaSessionPatch());
            this.a.put(VibratorPatch.class, new VibratorPatch());
            this.a.put(WifiManagerPatch.class, new WifiManagerPatch());
            this.a.put(UserManagerPatch.class, new UserManagerPatch());
            this.a.put(DisplayManagerPatch.class, new DisplayManagerPatch());
            this.a.put(InputMethodManagerPatch.class, new InputMethodManagerPatch());
            this.a.put(MmsPatch.class, new MmsPatch());
            this.a.put(JobPatch.class, new JobPatch());
            this.a.put(RestrictionPatch.class, new RestrictionPatch());
            this.a.put(CameraPatch.class, new CameraPatch());
            this.a.put(DevicePolicyManagerPatch.class, new DevicePolicyManagerPatch());
            this.a.put(AppOpsManagerPatch.class, new AppOpsManagerPatch());
            this.a.put(GraphicsStatsPatch.class, new GraphicsStatsPatch());
            this.a.put(SubPatch.class, new SubPatch());
            if (i >= 25) {
                this.a.put(ShortcutManagerPatch.class, new ShortcutManagerPatch());
            }
            if (i >= 30) {
                a(PermissionManagerPatch.getDefault());
            }
            if (i >= 31) {
                a(ActivityClientPatch.getDefault());
            }
            if (i >= 26) {
                a(AutoFillManagerPatch.getDefault());
            }
            if (i >= 28) {
                a(CrossProfileAppsPatch.getDefault());
            }
            if (i >= 29) {
                a(DeviceIdentifiersPatch.getDefault());
            }
            a(ContentServicePatch.getDefault());
            this.a.put(BiometricManagerPatch.class, new BiometricManagerPatch());
            if (i >= 33) {
                try {
                    new a().injectService("locale");
                } catch (Throwable unused) {
                }
            }
            int i2 = Build.VERSION.SDK_INT;
            if (i2 >= 33) {
                this.a.put(SafetyCenterManagerPatch.class, new SafetyCenterManagerPatch());
            }
            if (i2 >= 34) {
                this.a.put(SupervisionManagerPatch.class, new SupervisionManagerPatch());
                this.a.put(AdvancedProtectionManagerPatch.class, new AdvancedProtectionManagerPatch());
                try {
                    Field declaredField = Class.forName("android.app.SystemServiceRegistry").getDeclaredField("SYSTEM_SERVICE_FETCHERS");
                    declaredField.setAccessible(true);
                    Map map = (Map) declaredField.get(null);
                    if (map != null) {
                        Class<?> cls = Class.forName("android.app.SystemServiceRegistry$ServiceFetcher");
                        map.put("credential", Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, new b()));
                    }
                } catch (Throwable unused2) {
                }
            }
        }
        for (com.virtualapppubg.internal.t2.b bVar : this.a.values()) {
            try {
                Log.e("VIRTUALAPPPUBG_ACC", "PatchManager: injecting " + bVar.getClass().getSimpleName());
                bVar.inject();
            } catch (Throwable th5) {
                Log.e("VIRTUALAPPPUBG_ACC", "PatchManager: error injecting ".concat(bVar.getClass().getSimpleName()), th5);
            }
        }
        c.b = true;
    }
}
