package com.virtualapppubg.internal.w2;

import android.app.Activity;
import android.os.Handler;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

public final class k implements Runnable {
    public final /* synthetic */ Activity a;
    public final /* synthetic */ ViewGroup b;
    public final /* synthetic */ View c;
    public final /* synthetic */ long d;
    public final /* synthetic */ Handler e;

    public k(Activity activity, ViewGroup viewGroup, View view, long j, Handler handler) {
        this.a = activity;
        this.b = viewGroup;
        this.c = view;
        this.d = j;
        this.e = handler;
    }

    @Override // java.lang.Runnable
    public final void run() {
        Activity activity = this.a;
        View view = this.c;
        ViewGroup viewGroup = this.b;
        try {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                long jElapsedRealtime = SystemClock.elapsedRealtime() - this.d;
                if (jElapsedRealtime >= 250) {
                    try {
                        viewGroup.removeView(view);
                        return;
                    } catch (Throwable unused) {
                        return;
                    }
                } else if (jElapsedRealtime < 50 || !com.virtualapppubg.internal.w2.c.a(viewGroup, view)) {
                    this.e.postDelayed(this, 50L);
                    return;
                } else {
                    try {
                        viewGroup.removeView(view);
                        return;
                    } catch (Throwable unused2) {
                        return;
                    }
                }
            }
            try {
                viewGroup.removeView(view);
            } catch (Throwable unused3) {
            }
        } catch (Throwable th) {
            th.toString();
            try {
                viewGroup.removeView(view);
            } catch (Throwable unused4) {
            }
        }
    }
}
