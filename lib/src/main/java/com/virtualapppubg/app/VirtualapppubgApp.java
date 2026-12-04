package com.virtualapppubg.app;

import android.app.Application;
import android.content.Context;
import android.util.Log;
import androidx.multidex.MultiDex;
import com.virtualapppubg.client.core.VirtualCore;

/**
 * Host application. The APK inlines androidx MultiDex.install() (R8 class c1.a) at the top of
 * attachBaseContext; the library call is used here instead.
 */

public class VirtualapppubgApp extends Application {
    public static String a = "Not started";

    @Override // android.content.ContextWrapper
    public void attachBaseContext(Context context) {
        super.attachBaseContext(context);
        MultiDex.install(this);
        try {
            VirtualCore.getCore().startup(context);
            a = "VirtualCore initialized successfully!";
        } catch (Throwable th) {
            a = th.getMessage();
            Log.e("VirtualapppubgApp", "VirtualCore Startup: " + a, th);
        }
    }
}
