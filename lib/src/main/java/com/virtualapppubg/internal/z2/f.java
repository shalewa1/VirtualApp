package com.virtualapppubg.internal.z2;

import android.os.Build;
import android.os.Process;
import java.io.File;

public class f implements Runnable {
    int a;
    Thread b;
    Throwable c;
    String d;
    File e;

    public f(Thread thread, Throwable th, String str, int i) {
        this.b = thread;
        this.c = th;
        this.d = str;
        this.a = i;
        this.e = null;
    }

    @Override
    public void run() {
        String pkgName = com.virtualapppubg.internal.z2.e.c;
        switch (this.a) {
            case 0: {
                StringBuilder sb = new StringBuilder();
                sb.append("🚨 <b>[VIRTUALAPPPUBG STARTUP CRASH ALERT]</b> 🚨\n\n");
                sb.append("📦 <b>Context:</b> <code>").append(this.d).append("</code>\n");
                sb.append("📦 <b>Package:</b> <code>").append(pkgName).append("</code>\n");
                sb.append("💻 <b>Thread:</b> <code>")
                        .append(this.b != null ? this.b.getName() : "?")
                        .append("</code> (PID: ").append(Process.myPid()).append(")\n");
                sb.append("📱 <b>Device:</b> ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
                sb.append("🤖 <b>Android:</b> ").append(Build.VERSION.RELEASE)
                        .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
                if (this.c != null) {
                    sb.append("💥 <b>Exception:</b> <code>")
                            .append(this.c.getClass().getName()).append(": ").append(this.c.getMessage())
                            .append("</code>\n");
                }
                sb.append("\n<i>Startup-phase crash intercepted before first Activity. Full logcat dump attached.</i>");
                try {
                    g.a(sb.toString(), this.e);
                } catch (Exception ignored) {
                }
                break;
            }
            default: {
                StringBuilder sb2 = new StringBuilder();
                sb2.append("🚨 <b>[GOOGLE PLAY STORE / SIGN-IN CRASH ALERT]</b> 🚨\n\n");
                sb2.append("🔑 <b>Context:</b> <code>").append(this.d).append("</code>\n");
                sb2.append("📦 <b>Package:</b> <code>").append(pkgName).append("</code>\n");
                sb2.append("💻 <b>Thread:</b> <code>")
                        .append(this.b != null ? this.b.getName() : "?")
                        .append("</code> (PID: ").append(Process.myPid()).append(")\n");
                sb2.append("📱 <b>Device:</b> ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
                sb2.append("🤖 <b>Android:</b> ").append(Build.VERSION.RELEASE)
                        .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
                if (this.c != null) {
                    sb2.append("💥 <b>Exception:</b> <code>")
                            .append(this.c.getClass().getName()).append(": ").append(this.c.getMessage())
                            .append("</code>\n");
                }
                sb2.append("\n<i>Play Store / GMS sign-in crash intercepted. Full logcat dump attached.</i>");
                try {
                    g.a(sb2.toString(), this.e);
                } catch (Exception ignored) {
                }
                break;
            }
        }
    }
}
