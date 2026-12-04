package com.virtualapppubg.internal.q2;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;
import android.os.DropBoxManager;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.base.PatchObject;
import com.virtualapppubg.client.hook.binders.HookDropBoxBinder;
import com.virtualapppubg.client.hook.patchs.dropbox.DropBoxManagerPatch;
import com.virtualapppubg.client.hook.patchs.graphics.GraphicsStatsPatch;
import com.virtualapppubg.client.hook.providers.ProviderHook;
import com.virtualapppubg.internal.w2.l;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public abstract class c {
    public static final Class a;

    static {
        Class contextImpl = null;
        try {
            contextImpl = Class.forName("android.app.ContextImpl");
        } catch (ClassNotFoundException unused) {
        }
        a = contextImpl;
        try {
            Method declaredMethod = a.getDeclaredMethod("setOuterContext", Context.class);
            if (!declaredMethod.isAccessible()) {
                declaredMethod.setAccessible(true);
            }
        } catch (Throwable unused2) {
        }
    }

    public static void a(Context context) {
        if (context == null) {
            return;
        }
        if (context instanceof ContextWrapper) {
            ContextWrapper contextWrapper = (ContextWrapper) context;
            if (contextWrapper.getBaseContext() == null && VirtualCore.getCore().getContext() != null) {
                try {
                    Field declaredField = ContextWrapper.class.getDeclaredField("mBase");
                    declaredField.setAccessible(true);
                    declaredField.set(contextWrapper, VirtualCore.getCore().getContext());
                } catch (Throwable unused) {
                }
            }
            try {
                Context baseContext = contextWrapper.getBaseContext();
                if (baseContext != null && !(baseContext instanceof l)) {
                    Field declaredField2 = ContextWrapper.class.getDeclaredField("mBase");
                    declaredField2.setAccessible(true);
                    declaredField2.set(contextWrapper, new l(baseContext));
                }
            } catch (Throwable unused2) {
            }
        }
        try {
            com.virtualapppubg.helper.compat.b.d();
            ProviderHook.fixExistingProviders();
        } catch (Throwable unused3) {
        }
        com.virtualapppubg.internal.t2.b bVar = (com.virtualapppubg.internal.t2.b) com.virtualapppubg.internal.o2.c.a.a.get(GraphicsStatsPatch.class);
        if (bVar != null && bVar.isEnvBad()) {
            try {
                bVar.inject();
            } catch (Throwable unused4) {
            }
        }
        int i = 0;
        while (context instanceof ContextWrapper) {
            context = ((ContextWrapper) context).getBaseContext();
            i++;
            if (i >= 10 || context == null) {
                break;
            }
        }
        if (context == null) {
            return;
        }
        com.virtualapppubg.internal.t2.a hookObject = null;
        try {
            new com.virtualapppubg.internal.z2.b(context).m("mPackageManager", null);
            context.getPackageManager();
        } catch (Throwable unused5) {
        }
        if (VirtualCore.getCore().isVAppProcess()) {
            DropBoxManager dropBoxManager = (DropBoxManager) context.getSystemService("dropbox");
            com.virtualapppubg.internal.t2.b bVar2 = (com.virtualapppubg.internal.t2.b) com.virtualapppubg.internal.o2.c.a.a.get(DropBoxManagerPatch.class);
            if (bVar2 != null && (bVar2 instanceof PatchObject)) {
                hookObject = ((PatchObject) bVar2).getHookObject();
            }
            HookDropBoxBinder hookDropBoxBinder = (HookDropBoxBinder) hookObject;
            if (hookDropBoxBinder != null) {
                try {
                    new com.virtualapppubg.internal.z2.b(dropBoxManager).m("mService", hookDropBoxBinder.getProxyObject());
                } catch (com.virtualapppubg.internal.z2.c unused6) {
                }
            }
            String hostPkg = VirtualCore.getCore().getHostPkg();
            com.virtualapppubg.internal.z2.b bVar3 = new com.virtualapppubg.internal.z2.b(context);
            try {
                bVar3.m("mBasePackageName", hostPkg);
            } catch (Throwable unused7) {
            }
            try {
                bVar3.m("mOpPackageName", hostPkg);
            } catch (Throwable unused8) {
            }
            try {
                new com.virtualapppubg.internal.z2.b(context.getContentResolver()).m("mPackageName", hostPkg);
            } catch (Throwable unused9) {
            }
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    com.virtualapppubg.internal.z2.a.L(context);
                } catch (Throwable unused10) {
                }
            }
        }
    }
}
