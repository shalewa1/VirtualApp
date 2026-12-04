package com.virtualapppubg.client.hook.delegate;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.ActivityThread;
import android.app.Application;
import android.app.Instrumentation;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PersistableBundle;
import android.os.PowerManager;
import android.os.Process;
import android.os.SystemClock;
import android.os.UserHandle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import com.virtualapppubg.client.VClientImpl;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.client.hook.patchs.am.ActivityClientPatch;
import com.virtualapppubg.client.hook.providers.ProviderHook;
import com.virtualapppubg.helper.proto.VActRedirectResult;
import com.virtualapppubg.helper.proto.VRedirectActRequest;
import com.virtualapppubg.internal.t2.b;
import com.virtualapppubg.internal.u2.a;
import com.virtualapppubg.internal.w2.c;
import com.virtualapppubg.internal.w2.h;
import com.virtualapppubg.internal.w2.k;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

public final class AppInstrumentation extends InstrumentationDelegate implements b {
    private static final String TAG = "AppInstrumentation";
    private static AppInstrumentation gDefault;
    private static long sLastPlayStoreForwardTime;

    private AppInstrumentation(Instrumentation instrumentation) {
        super(instrumentation);
    }

    private void checkAndForwardPlayStore(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        try {
            Account[] accountsByType = AccountManager.get(activity).getAccountsByType("com.google");
            if (accountsByType == null || accountsByType.length <= 0) {
                return;
            }
            syncPlayStoreAccountPrefs(activity, accountsByType[0].name);
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            if (jElapsedRealtime - sLastPlayStoreForwardTime > 1000) {
                sLastPlayStoreForwardTime = jElapsedRealtime;
                Intent intent = new Intent("android.intent.action.MAIN");
                intent.setClassName("com.android.vending", "com.google.android.finsky.activities.MainActivity");
                intent.addFlags(335609856);
                activity.startActivity(intent);
                activity.finish();
                activity.overridePendingTransition(0, 0);
            }
        } catch (Throwable unused) {
        }
    }

    private void clearScreenCaptureCallbacks(Activity activity) {
        if (activity != null && Build.VERSION.SDK_INT >= 34) {
            try {
                Field declaredField = Activity.class.getDeclaredField("mScreenCaptureCallbackHandler");
                declaredField.setAccessible(true);
                Object obj = declaredField.get(activity);
                if (obj != null) {
                    try {
                        Field declaredField2 = obj.getClass().getDeclaredField("mObserverMap");
                        declaredField2.setAccessible(true);
                        Object obj2 = declaredField2.get(obj);
                        if (obj2 instanceof Map) {
                            ((Map) obj2).clear();
                        }
                    } catch (Throwable unused) {
                    }
                    declaredField.set(activity, null);
                }
            } catch (Throwable unused2) {
            }
        }
    }

    private static AppInstrumentation create() {
        Instrumentation currentInstrumentation = getCurrentInstrumentation();
        return currentInstrumentation instanceof AppInstrumentation ? (AppInstrumentation) currentInstrumentation : new AppInstrumentation(currentInstrumentation);
    }

    private void forwardPlayStoreTrampoline(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (hasGoogleAccount(activity)) {
            checkAndForwardPlayStore(activity);
        } else {
            try {
                activity.setVisible(true);
            } catch (Throwable unused) {
            }
        }
    }

    public static Instrumentation getCurrentInstrumentation() {
        return VirtualCore.mainThread().getInstrumentation();
    }

    public static AppInstrumentation getDefault() {
        if (gDefault == null) {
            synchronized (AppInstrumentation.class) {
                try {
                    if (gDefault == null) {
                        gDefault = create();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return gDefault;
    }

    private void handleSpecialActivities(Activity activity) {
        if (activity == null) {
            return;
        }
        String name = activity.getClass().getName();
        if (name.contains("UnauthenticatedMainActivity") && "com.android.vending".equals(activity.getPackageName())) {
            forwardPlayStoreTrampoline(activity);
        }
        if (name.contains("finsky.activities.MainActivity") && "com.android.vending".equals(activity.getPackageName())) {
            try {
                if (activity.isFinishing() || (Resources.getSystem().getConfiguration().uiMode & 48) != 32) {
                    return;
                }
                ViewGroup viewGroup = (ViewGroup) activity.getWindow().getDecorView();
                View view = new View(activity);
                view.setBackgroundColor(-15527148);
                view.setClickable(false);
                viewGroup.addView(view, new FrameLayout.LayoutParams(-1, -1));
                long jElapsedRealtime = SystemClock.elapsedRealtime();
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(new k(activity, viewGroup, view, jElapsedRealtime, handler), 50L);
            } catch (Throwable unused) {
            }
        }
    }

    private static boolean hasGoogleAccount(Context context) {
        try {
            Account[] accountsByType = AccountManager.get(context).getAccountsByType("com.google");
            return accountsByType != null && accountsByType.length > 0;
        } catch (Throwable unused) {
            return false;
        }
    }

    private static boolean isGoogleSignInActivity(Activity activity) {
        if (activity == null || !"com.google.android.gms".equals(activity.getPackageName())) {
            return false;
        }
        String name = activity.getClass().getName();
        return name.contains("GoogleServicesActivity") || name.contains("ConsentActivity") || name.contains("MinuteMaid") || name.contains("ControllerActivity") || name.contains("AddAccount") || name.contains("AccountIntro");
    }

    private void preCallActivityOnCreate(Activity activity) {
        int i;
        try {
            String packageName = activity.getPackageName();
            Intent intent = activity.getIntent();
            if (intent != null && activity.getClass().getName().contains("AccountIntro")) {
                if (!intent.hasExtra("accountType") || intent.getStringExtra("accountType") == null) {
                    intent.putExtra("accountType", "com.google");
                }
                if (!intent.hasExtra("authTokenType") || intent.getStringExtra("authTokenType") == null) {
                    intent.putExtra("authTokenType", "androidmarket");
                }
            }
            boolean z = true;
            boolean z2 = intent != null && intent.hasExtra("V.Extra.TargetActivityInfo");
            if (!VirtualCore.getCore().isVAppProcess() && !z2 && !VirtualCore.getCore().isAppInstalled(packageName)) {
                z = false;
            }
            if ("com.android.vending".equals(packageName)) {
                prepareSeamlessPlayStoreWindow(activity);
                c.u();
                try {
                    Account[] accountsByType = AccountManager.get(activity).getAccountsByType("com.google");
                    if (accountsByType != null && accountsByType.length > 0) {
                        syncPlayStoreAccountPrefs(activity, accountsByType[0].name);
                    }
                } catch (Throwable unused) {
                }
                new Thread(new Runnable() { // from class: com.virtualapppubg.client.hook.delegate.AppInstrumentation.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Intent intent2 = new Intent();
                            intent2.setClassName("com.google.android.gms", "com.google.android.gms.auth.AccountDataService");
                            com.virtualapppubg.internal.u2.c.c.p(null, intent2, null);
                        } catch (Throwable unused2) {
                        }
                    }
                }, "GmsPreWarm").start();
            }
            if ("com.google.android.gms".equals(packageName)) {
                String name = activity.getClass().getName();
                if (name.contains("addaccount") || name.contains("minutemaid") || name.contains("setupservices") || name.contains("AccountIntro")) {
                    "sign-in flow reached ".concat(name);
                    c.u();
                }
            }
            if (z) {
                a aVarJ = com.virtualapppubg.internal.u2.c.c.j(activity);
                com.virtualapppubg.internal.q2.c.a(activity);
                com.virtualapppubg.internal.q2.a.a(activity);
                ActivityInfo activityInfo = aVarJ != null ? aVarJ.a : null;
                if (activityInfo != null) {
                    int i2 = activityInfo.theme;
                    if (i2 != 0) {
                        try {
                            activity.setTheme(i2);
                        } catch (Throwable unused2) {
                        }
                    }
                    if (activity.getRequestedOrientation() != -1 || (i = activityInfo.screenOrientation) == -1) {
                        return;
                    }
                    activity.setRequestedOrientation(i);
                }
            }
        } catch (Throwable unused3) {
        }
    }

    private static void prepareSeamlessPlayStoreWindow(Activity activity) {
        try {
            String name = activity.getClass().getName();
            boolean zContains = name.contains("UnauthenticatedMainActivity");
            boolean zContains2 = name.contains("finsky.activities.MainActivity");
            if (zContains || zContains2) {
                activity.getWindow().setBackgroundDrawable(new ColorDrawable(-15527148));
                if (zContains) {
                    if (hasGoogleAccount(activity)) {
                        activity.setVisible(false);
                        activity.overridePendingTransition(0, 0);
                    } else {
                        activity.setVisible(true);
                    }
                }
            }
        } catch (Throwable unused) {
        }
    }

    private Intent redirectIntent(Context context, Intent intent, IBinder iBinder) {
        boolean zIsAppInstalled;
        ActivityInfo activityInfoX;
        a aVarD;
        String strGeCurrentPackage;
        if (intent == null) {
            return null;
        }
        try {
            com.virtualapppubg.internal.z2.a.W0(intent);
        } catch (Throwable unused) {
        }
        if (intent.getComponent() != null && intent.getComponent().getClassName().contains("StubActivity")) {
            return intent;
        }
        try {
            intent.removeExtra("V.Extra.TargetActivityInfo");
            intent.removeExtra("V.Extra.TargetIntent");
            intent.removeExtra("V.Extra.StubActivityInfo");
            intent.removeExtra("V.Extra.Caller");
        } catch (Throwable unused2) {
        }
        try {
            ActivityInfo activityInfoResolveActivityInfo = VirtualCore.getCore().resolveActivityInfo(intent);
            if (activityInfoResolveActivityInfo == null) {
                return intent;
            }
            if (intent.getComponent() == null) {
                intent.setClassName(activityInfoResolveActivityInfo.packageName, activityInfoResolveActivityInfo.name);
            }
            String str = activityInfoResolveActivityInfo.packageName;
            int intExtra = 0;
            try {
                zIsAppInstalled = VirtualCore.getCore().isAppInstalled(str);
            } catch (Throwable unused3) {
                zIsAppInstalled = false;
            }
            if ((zIsAppInstalled || (strGeCurrentPackage = VClientImpl.getClient().geCurrentPackage()) == null || !strGeCurrentPackage.equals(str)) && !zIsAppInstalled) {
                return intent;
            }
            try {
                intExtra = intent.getIntExtra("virtualapppubg_clone_id", 0);
            } catch (Throwable unused4) {
            }
            VRedirectActRequest vRedirectActRequest = new VRedirectActRequest(activityInfoResolveActivityInfo, intent.getFlags());
            vRedirectActRequest.fromHost = !VirtualCore.getCore().isVAppProcess();
            vRedirectActRequest.resultTo = iBinder;
            vRedirectActRequest.cloneId = intExtra;
            com.virtualapppubg.internal.u2.c cVar = com.virtualapppubg.internal.u2.c.c;
            VActRedirectResult vActRedirectResultN = cVar.n(vRedirectActRequest);
            if (vActRedirectResultN != null && vActRedirectResultN.stubActInfo != null) {
                Intent intent2 = new Intent();
                ActivityInfo activityInfo = vActRedirectResultN.stubActInfo;
                intent2.setClassName(activityInfo.packageName, activityInfo.name);
                intent2.setFlags(vActRedirectResultN.flags);
                intent2.putExtra("virtualapppubg_clone_id", intExtra);
                intent2.putExtra("V.Extra.TargetIntent", intent);
                intent2.putExtra("V.Extra.StubActivityInfo", vActRedirectResultN.stubActInfo);
                intent2.putExtra("V.Extra.TargetActivityInfo", activityInfoResolveActivityInfo);
                if (iBinder != null) {
                    activityInfoX = cVar.c(iBinder);
                    if (activityInfoX == null && (aVarD = cVar.d(iBinder)) != null) {
                        activityInfoX = aVarD.a;
                    }
                } else {
                    activityInfoX = null;
                }
                if (activityInfoX == null && VClientImpl.getClient().geCurrentPackage() != null) {
                    activityInfoX = com.virtualapppubg.internal.z2.a.x(VClientImpl.getClient().geCurrentPackage());
                }
                if (activityInfoX != null) {
                    intent2.putExtra("V.Extra.Caller", activityInfoX);
                }
                Log.e("VIRTUALAPPPUBG_ACT", "AppInstrumentation redirected " + activityInfoResolveActivityInfo.name + " -> " + vActRedirectResultN.stubActInfo.name);
                return intent2;
            }
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_ACT", "AppInstrumentation.redirectIntent error: ", th);
        }
        return intent;
    }

    public static void syncPlayStoreAccountPrefs(Context context, String str) {
        if (context == null || str == null || str.isEmpty()) {
            return;
        }
        try {
            SharedPreferences sharedPreferences = context.getSharedPreferences("account_shared_prefs", 0);
            if (!str.equals(sharedPreferences.getString("current_account_name", null))) {
                sharedPreferences.edit().putString("current_account_name", str).apply();
            }
            SharedPreferences sharedPreferences2 = context.getSharedPreferences("lastAccount", 0);
            if (!str.equals(sharedPreferences2.getString("lastAccountStr", null))) {
                sharedPreferences2.edit().putString("lastAccountStr", str).apply();
            }
            SharedPreferences sharedPreferences3 = context.getSharedPreferences("InstantAppFlagUpdated.storedCurrentAccount", 0);
            if (!str.equals(sharedPreferences3.getString("storedCurrentAccount", null))) {
                sharedPreferences3.edit().putString("storedCurrentAccount", str).apply();
            }
            SharedPreferences sharedPreferences4 = context.getSharedPreferences("vending_preferences", 0);
            if (sharedPreferences4.getBoolean("account_exists_".concat(str), false)) {
                return;
            }
            sharedPreferences4.edit().putBoolean("account_exists_".concat(str), true).apply();
        } catch (Throwable unused) {
        }
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public void callActivityOnCreate(Activity activity, Bundle bundle) {
        Intent intent;
        if (activity != null && (intent = activity.getIntent()) != null) {
            com.virtualapppubg.internal.z2.a.W0(intent);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                ActivityClientPatch.getDefault().inject();
            } catch (Throwable unused) {
            }
        }
        StringBuilder sb = new StringBuilder("AppInstrumentation.callActivityOnCreate: ");
        sb.append(activity != null ? activity.getClass().getName() : "null");
        sb.append(" intent=");
        sb.append(activity != null ? activity.getIntent() : "null");
        Log.e("VIRTUALAPPPUBG_ACC", sb.toString());
        if (activity != null && "com.google.android.gms".equals(activity.getPackageName()) && activity.getClass().getName().contains("GoogleServicesActivity")) {
            try {
                activity.setResult(-1);
                activity.finish();
                activity.overridePendingTransition(0, 0);
                c.q(activity);
                return;
            } catch (Throwable unused2) {
            }
        }
        preCallActivityOnCreate(activity);
        try {
            super.callActivityOnCreate(activity, bundle);
            if (activity == null || !"com.google.android.gms".equals(activity.getPackageName()) || !activity.getClass().getName().contains("PreAddAccountActivity")) {
                handleSpecialActivities(activity);
                return;
            }
            Log.e("VIRTUALAPPPUBG_ACC", "Finishing PreAddAccountActivity after super.onCreate with RESULT_OK");
            try {
                activity.setResult(-1);
                activity.finish();
                activity.overridePendingTransition(0, 0);
            } catch (Throwable unused3) {
            }
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_ACC", "AppInstrumentation.callActivityOnCreate EXCEPTION for ".concat(activity != null ? activity.getClass().getName() : "null"), th);
            if (activity != null && activity.getClass().getName().contains("GoogleServicesActivity")) {
                try {
                    activity.setResult(-1);
                    activity.finish();
                } catch (Throwable unused4) {
                }
            } else {
                if (c.s(th) || (th instanceof SecurityException) || (th instanceof IllegalStateException)) {
                    return;
                }
                if (th.getMessage() == null || !th.getMessage().toLowerCase().contains("not implemented")) {
                    throw th;
                }
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public void callActivityOnDestroy(Activity activity) {
        String packageName = activity.getPackageName();
        Intent intent = activity.getIntent();
        if ((intent != null && intent.hasExtra("V.Extra.TargetActivityInfo")) || VirtualCore.getCore().isAppInstalled(packageName)) {
            com.virtualapppubg.internal.u2.c.c.k(activity);
        }
        try {
            if (activity.isFinishing() && isGoogleSignInActivity(activity)) {
                c.q(activity);
            }
        } catch (Throwable unused) {
        }
        super.callActivityOnDestroy(activity);
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public void callActivityOnPause(Activity activity) {
        super.callActivityOnPause(activity);
        if (activity != null) {
            try {
                if (activity.isFinishing() && isGoogleSignInActivity(activity)) {
                    c.q(activity);
                }
            } catch (Throwable unused) {
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public void callActivityOnRestart(Activity activity) {
        clearScreenCaptureCallbacks(activity);
        try {
            super.callActivityOnRestart(activity);
        } catch (Throwable th) {
            Log.w("VIRTUALAPPPUBG_SHIELD", "Shielded exception in callActivityOnRestart for ".concat(activity != null ? activity.getClass().getName() : "null"), th);
            if (!c.s(th) && !c.n(th) && !(th instanceof IllegalStateException) && !(th instanceof SecurityException)) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public void callActivityOnResume(Activity activity) {
        PowerManager powerManager;
        Bundle bundleExtra;
        File fileP;
        Log.e("VIRTUALAPPPUBG_ACC", "AppInstrumentation.callActivityOnResume: ".concat(activity != null ? activity.getClass().getName() : "null"));
        String packageName = activity.getPackageName();
        Intent intent = activity.getIntent();
        boolean z = (intent != null && intent.hasExtra("V.Extra.TargetActivityInfo")) || VirtualCore.getCore().isAppInstalled(packageName);
        if (z) {
            com.virtualapppubg.internal.u2.c.c.l(activity);
        }
        try {
            if ("com.android.vending".equals(packageName)) {
                File fileP2 = c.p();
                if (fileP2 != null && (fileP2.exists() || fileP2.createNewFile())) {
                    fileP2.setLastModified(System.currentTimeMillis());
                }
            } else if (z && !"com.google.android.gms".equals(packageName) && !"com.google.android.gsf".equals(packageName) && !"com.google.android.gsf.login".equals(packageName) && (fileP = c.p()) != null && fileP.exists()) {
                fileP.delete();
            }
        } catch (Throwable unused) {
        }
        try {
            super.callActivityOnResume(activity);
            if (z) {
                try {
                    Process.setThreadPriority(Process.myTid(), -8);
                } catch (Throwable unused2) {
                }
                try {
                    Window window = activity.getWindow();
                    if (window != null && (powerManager = (PowerManager) activity.getSystemService("power")) != null) {
                        Method method = powerManager.getClass().getMethod("isSustainedPerformanceModeSupported", new Class[0]);
                        Boolean bool = Boolean.TRUE;
                        if (bool.equals(method.invoke(powerManager, new Object[0]))) {
                            window.getClass().getMethod("setSustainedPerformanceMode", Boolean.TYPE).invoke(window, bool);
                        }
                    }
                } catch (Throwable unused3) {
                }
            }
            if ("com.android.vending".equals(activity.getPackageName()) && activity.getClass().getName().contains("UnauthenticatedMainActivity") && !activity.isFinishing()) {
                forwardPlayStoreTrampoline(activity);
            }
            if (intent == null || (bundleExtra = intent.getBundleExtra("V.Extra.Sender")) == null) {
                return;
            }
            com.virtualapppubg.internal.w2.a.a(c.h(bundleExtra));
        } catch (Throwable th) {
            if (!c.s(th) && !(th instanceof SecurityException)) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public void callActivityOnStart(Activity activity) {
        clearScreenCaptureCallbacks(activity);
        try {
            super.callActivityOnStart(activity);
        } catch (Throwable th) {
            Log.w("VIRTUALAPPPUBG_SHIELD", "Shielded exception in callActivityOnStart for ".concat(activity != null ? activity.getClass().getName() : "null"), th);
            if (!c.s(th) && !c.n(th) && !(th instanceof IllegalStateException) && !(th instanceof SecurityException)) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public void callApplicationOnCreate(Application application) {
        try {
            com.virtualapppubg.internal.q2.c.a(application);
            ProviderHook.fixExistingProviders();
        } catch (Throwable unused) {
        }
        try {
            String packageName = application.getPackageName();
            if (h.t(packageName)) {
                h.l(application, packageName);
            }
        } catch (Throwable unused2) {
        }
        try {
            super.callApplicationOnCreate(application);
        } catch (Throwable th) {
            String lowerCase = th.getMessage() != null ? th.getMessage().toLowerCase() : "";
            if (c.s(th) || (th instanceof SecurityException)) {
                return;
            }
            if ((!(th instanceof RuntimeException) || (!lowerCase.contains("permission denial") && !lowerCase.contains("dagger") && !lowerCase.contains("tasks before dagger") && !lowerCase.contains("not implemented"))) && !VirtualCore.getCore().isVAppProcess()) {
                throw th;
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate
    public void execStartActivities(Context context, IBinder iBinder, IBinder iBinder2, Activity activity, Intent[] intentArr, Bundle bundle) {
        if (intentArr != null) {
            for (int i = 0; i < intentArr.length; i++) {
                intentArr[i] = redirectIntent(context, intentArr[i], iBinder2);
            }
        }
        super.execStartActivities(context, iBinder, iBinder2, activity, intentArr, bundle);
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate
    public void execStartActivitiesAsUser(Context context, IBinder iBinder, IBinder iBinder2, Activity activity, Intent[] intentArr, Bundle bundle, int i) {
        if (intentArr != null) {
            for (int i2 = 0; i2 < intentArr.length; i2++) {
                intentArr[i2] = redirectIntent(context, intentArr[i2], iBinder2);
            }
        }
        super.execStartActivitiesAsUser(context, iBinder, iBinder2, activity, intentArr, bundle, i);
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate
    public Instrumentation.ActivityResult execStartActivity(Context context, IBinder iBinder, IBinder iBinder2, Activity activity, Intent intent, int i, Bundle bundle) {
        return super.execStartActivity(context, iBinder, iBinder2, activity, redirectIntent(context, intent, iBinder2), i, bundle);
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate
    public Instrumentation.ActivityResult execStartActivityAsCaller(Context context, IBinder iBinder, IBinder iBinder2, Activity activity, Intent intent, int i, Bundle bundle, boolean z, int i2) {
        return super.execStartActivityAsCaller(context, iBinder, iBinder2, activity, redirectIntent(context, intent, iBinder2), i, bundle, z, i2);
    }

    @Override // com.virtualapppubg.internal.t2.b
    public void inject() throws IllegalAccessException, NoSuchFieldException {
        Field declaredField = ActivityThread.class.getDeclaredField("mInstrumentation");
        if (!declaredField.isAccessible()) {
            declaredField.setAccessible(true);
        }
        declaredField.set(VirtualCore.mainThread(), this);
    }

    @Override // com.virtualapppubg.internal.t2.b
    public boolean isEnvBad() {
        return getCurrentInstrumentation() != this;
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public Activity newActivity(ClassLoader classLoader, String str, Intent intent) throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if ("com.android.vending.AssetBrowserActivity".equals(str)) {
            str = "com.google.android.finsky.activities.MainActivity";
        }
        return super.newActivity(classLoader, str, intent);
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public Application newApplication(ClassLoader classLoader, String str, Context context) throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if (context != null) {
            com.virtualapppubg.internal.q2.c.a(context);
        }
        return super.newApplication(classLoader, str, context);
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    public boolean onException(Object obj, Throwable th) {
        Log.e("VIRTUALAPPPUBG_ACC", "AppInstrumentation.onException: obj=" + obj + " err=" + th, th);
        if (c.s(th) || (th instanceof SecurityException) || (th instanceof IllegalStateException) || (th.getMessage() != null && th.getMessage().toLowerCase().contains("not implemented"))) {
            return true;
        }
        if (obj instanceof Service) {
            String name = obj.getClass().getName();
            if (name.contains("Chimera") || name.contains("PersistentDirectBootAwareApiService") || name.contains("GmsIntentOperationService") || name.contains("Location") || name.contains("GoogleLocation")) {
                return true;
            }
        }
        return super.onException(obj, th);
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate, android.app.Instrumentation
    @TargetApi(21)
    public void callActivityOnCreate(Activity activity, Bundle bundle, PersistableBundle persistableBundle) {
        Intent intent;
        if (activity != null && (intent = activity.getIntent()) != null) {
            com.virtualapppubg.internal.z2.a.W0(intent);
        }
        StringBuilder sb = new StringBuilder("AppInstrumentation.callActivityOnCreate(pers): ");
        sb.append(activity != null ? activity.getClass().getName() : "null");
        sb.append(" intent=");
        sb.append(activity != null ? activity.getIntent() : "null");
        Log.e("VIRTUALAPPPUBG_ACC", sb.toString());
        if (activity != null && "com.google.android.gms".equals(activity.getPackageName()) && activity.getClass().getName().contains("GoogleServicesActivity")) {
            try {
                activity.setResult(-1);
                activity.finish();
                activity.overridePendingTransition(0, 0);
                c.q(activity);
                return;
            } catch (Throwable unused) {
            }
        }
        preCallActivityOnCreate(activity);
        try {
            super.callActivityOnCreate(activity, bundle, persistableBundle);
            if (activity == null || !"com.google.android.gms".equals(activity.getPackageName()) || !activity.getClass().getName().contains("PreAddAccountActivity")) {
                handleSpecialActivities(activity);
                return;
            }
            Log.e("VIRTUALAPPPUBG_ACC", "Finishing PreAddAccountActivity after super.onCreate(pers) with RESULT_OK");
            try {
                activity.setResult(-1);
                activity.finish();
                activity.overridePendingTransition(0, 0);
            } catch (Throwable unused2) {
            }
        } catch (Throwable th) {
            Log.e("VIRTUALAPPPUBG_ACC", "AppInstrumentation.callActivityOnCreate(pers) EXCEPTION for ".concat(activity != null ? activity.getClass().getName() : "null"), th);
            if (activity != null && activity.getClass().getName().contains("GoogleServicesActivity")) {
                try {
                    activity.setResult(-1);
                    activity.finish();
                } catch (Throwable unused3) {
                }
            } else {
                if (c.s(th) || (th instanceof SecurityException) || (th instanceof IllegalStateException)) {
                    return;
                }
                if (th.getMessage() == null || !th.getMessage().toLowerCase().contains("not implemented")) {
                    throw th;
                }
            }
        }
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate
    public Instrumentation.ActivityResult execStartActivity(Context context, IBinder iBinder, IBinder iBinder2, Activity activity, Intent intent, int i, Bundle bundle, UserHandle userHandle) {
        return super.execStartActivity(context, iBinder, iBinder2, activity, redirectIntent(context, intent, iBinder2), i, bundle, userHandle);
    }

    @Override // com.virtualapppubg.client.hook.delegate.InstrumentationDelegate
    public Instrumentation.ActivityResult execStartActivity(Context context, IBinder iBinder, IBinder iBinder2, String str, Intent intent, int i, Bundle bundle) {
        return super.execStartActivity(context, iBinder, iBinder2, str, redirectIntent(context, intent, iBinder2), i, bundle);
    }
}
