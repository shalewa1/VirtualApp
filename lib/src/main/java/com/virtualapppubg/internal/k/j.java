package com.virtualapppubg.internal.k;

import android.app.Application;
import android.util.Log;
import android.view.View;
import com.virtualapppubg.client.VClientImpl;
import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class j implements Runnable {
    int a;
    Object b;
    Object c;

    public j(Object obj, int i, Object obj2) {
        this.a = i;
        this.c = obj;
        this.b = obj2;
    }

    public j(Object obj, Object obj2, int i) {
        this.b = obj;
        this.c = obj2;
        this.a = i;
    }

    @Override
    public final void run() {
        com.virtualapppubg.internal.j.m mVar;
        Object obj = this.b;
        int i = this.a;
        Object obj2 = this.c;
        switch (i) {
            case 0:
                com.virtualapppubg.internal.j.m mVar2 = (com.virtualapppubg.internal.j.m) obj2;
                com.virtualapppubg.internal.j.o oVar = mVar2.c;
                if (oVar != null && (mVar = oVar.e) != null) {
                    mVar.b(oVar);
                }
                View view = (View) mVar2.h;
                if (view != null && view.getWindowToken() != null) {
                    com.virtualapppubg.internal.j.h hVar = (com.virtualapppubg.internal.j.h) obj;
                    if (hVar.b()) {
                        mVar2.s = hVar;
                    } else if (hVar.f != null) {
                        hVar.d(0, 0, false, false);
                        mVar2.s = hVar;
                    }
                }
                mVar2.u = null;
                return;
            case 1:
                ((com.virtualapppubg.internal.a0.c) obj).a = obj2;
                return;
            case 2:
                ((Application) obj).unregisterActivityLifecycleCallbacks((com.virtualapppubg.internal.a0.c) obj2);
                return;
            case 3:
                try {
                    Method method = com.virtualapppubg.internal.a0.d.d;
                    if (method != null) {
                        method.invoke(obj, obj2, Boolean.FALSE, "AppCompat recreation");
                    } else {
                        com.virtualapppubg.internal.a0.d.e.invoke(obj, obj2, Boolean.FALSE);
                    }
                    return;
                } catch (RuntimeException e) {
                    if (e.getClass() == RuntimeException.class && e.getMessage() != null && e.getMessage().startsWith("Unable to stop")) {
                        throw e;
                    }
                    return;
                } catch (Throwable th) {
                    Log.e("ActivityRecreator", "Exception while invoking performStopActivity", th);
                    return;
                }
            case 4:
                com.virtualapppubg.internal.x0.m0.b((ArrayList) obj, 4);
                return;
            case 5:
                ((com.virtualapppubg.internal.x0.f) obj).b();
                return;
            case 6:
                ((com.virtualapppubg.internal.x0.y0) obj).c();
                return;
        }
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(250L);
                if (((File) obj).exists() && ((File) obj).length() < 100) {
                    VClientImpl.writeFile((File) obj, "app_launch=true\nloading_completed=true\npatch_check=true\npatch_start=true\npatch_completed=true\nprivatepolicy_start=true\nprivatepolicy_acceptall=true\n");
                }
            } catch (Throwable unused) {
                return;
            }
        }
    }
}
