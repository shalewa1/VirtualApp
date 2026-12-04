package com.virtualapppubg.client.hook.patchs.am;

import android.content.ComponentName;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Parcelable;
import android.text.TextUtils;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.Hook;
import com.virtualapppubg.internal.p2.a;
import java.lang.reflect.Method;

class Hook_BroadcastIntent extends Hook {
    private static final String TAG = "Hook_BroadcastIntent";

    private void handleInstallShortcutIntent(Intent intent) {
        ComponentName componentNameResolveActivity;
        int identifier;
        Parcelable parcelableF;
        Intent intent2 = (Intent) intent.getParcelableExtra("android.intent.extra.shortcut.INTENT");
        if (intent2 == null || (componentNameResolveActivity = intent2.resolveActivity(VirtualCore.getPM())) == null) {
            return;
        }
        String packageName = componentNameResolveActivity.getPackageName();
        if (isAppPkg(packageName)) {
            Intent intent3 = new Intent();
            intent3.setClassName(getHostPkg(), a.a);
            intent3.addCategory("android.intent.category.DEFAULT");
            intent3.putExtra("V.Extra.TargetIntent", intent2);
            intent3.putExtra("V.Extra.TargetUri", intent2.toUri(0));
            intent.removeExtra("android.intent.extra.shortcut.INTENT");
            intent.putExtra("android.intent.extra.shortcut.INTENT", intent3);
            Intent.ShortcutIconResource shortcutIconResource = (Intent.ShortcutIconResource) intent.getParcelableExtra("android.intent.extra.shortcut.ICON_RESOURCE");
            if (shortcutIconResource == null || TextUtils.equals(shortcutIconResource.packageName, getHostPkg())) {
                return;
            }
            try {
                Resources resources = VirtualCore.getCore().getResources(packageName);
                if (resources == null || (identifier = resources.getIdentifier(shortcutIconResource.resourceName, "drawable", packageName)) <= 0 || (parcelableF = com.virtualapppubg.internal.z2.a.F(resources.getDrawable(identifier))) == null) {
                    return;
                }
                intent.removeExtra("android.intent.extra.shortcut.ICON_RESOURCE");
                intent.putExtra("android.intent.extra.shortcut.ICON", parcelableF);
            } catch (Throwable unused) {
            }
        }
    }

    private void handleIntent(Intent intent) {
        String action = intent.getAction();
        if ("com.android.launcher.action.INSTALL_SHORTCUT".equals(action)) {
            handleInstallShortcutIntent(intent);
            return;
        }
        if ("com.android.launcher.action.UNINSTALL_SHORTCUT".equals(action)) {
            handleUninstallShortcutIntent(intent);
            return;
        }
        ComponentName component = intent.getComponent();
        if (component == null || !VirtualCore.getCore().isAppInstalled(component.getPackageName()) || TextUtils.isEmpty(component.getClassName()) || TextUtils.isEmpty(component.getPackageName()) || !TextUtils.isEmpty(intent.getAction())) {
            return;
        }
        String className = component.getClassName();
        if (className.startsWith(".")) {
            className = component.getPackageName() + component.getClassName();
        }
        intent.setComponent(null);
        intent.setAction(VirtualCore.getReceiverAction(component.getPackageName(), className));
    }

    private void handleUninstallShortcutIntent(Intent intent) {
        ComponentName componentNameResolveActivity;
        Intent intent2 = (Intent) intent.getParcelableExtra("android.intent.extra.shortcut.INTENT");
        if (intent2 == null || (componentNameResolveActivity = intent2.resolveActivity(getPM())) == null || !isAppPkg(componentNameResolveActivity.getPackageName())) {
            return;
        }
        Intent intent3 = new Intent();
        intent3.putExtra("V.Extra.TargetUri", intent2);
        intent3.setClassName(getHostPkg(), a.a);
        intent3.removeExtra("android.intent.extra.shortcut.INTENT");
        intent.putExtra("android.intent.extra.shortcut.INTENT", intent3);
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public String getName() {
        return "broadcastIntent";
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public boolean isEnable() {
        return isAppProcess();
    }

    @Override // com.virtualapppubg.client.hook.base.Hook
    public Object onHook(Object obj, Method method, Object... objArr) throws Throwable {
        Object obj2 = objArr[1];
        if (obj2 instanceof Intent) {
            handleIntent((Intent) obj2);
        }
        Class<?> cls = method.getParameterTypes()[7];
        if (cls == String.class) {
            objArr[7] = VirtualCore.getPermissionBroadcast();
        } else if (cls == String[].class) {
            objArr[7] = new String[]{VirtualCore.getPermissionBroadcast()};
        }
        return method.invoke(obj, objArr);
    }
}
