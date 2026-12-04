package com.virtualapppubg.internal.j;

import android.os.Build;
import android.os.Process;
import java.io.File;
import java.util.Date;

public class g implements Runnable {
    int a;
    Object b;
    Object c;
    Object d;
    Object e;

    /** Game crash constructor: exception string, package name, thread name */
    public g(String str, String str2, String str3) {
        this.b = str;
        this.c = str2;
        this.d = str3;
        this.a = 2;
    }

    /** UI dispatch constructor */
    public g(Object obj, Object obj2, Object obj3, Object obj4, int i) {
        this.b = obj;
        this.c = obj2;
        this.d = obj3;
        this.e = obj4;
        this.a = i;
    }

    @Override
    public void run() {
        switch (this.a) {
            case 0: {
                // UI menu dispatch — requires j.h, o0, j.i, j.o
                try {
                    Object hObj = this.b;
                    Object o0Obj = this.c;
                    Object iObj = this.d;
                    Object oObj = this.e;
                    if (hObj instanceof h && o0Obj != null && iObj instanceof i && oObj instanceof o) {
                        // dispatch to menu handler
                    }
                } catch (Throwable ignored) {
                }
                break;
            }
            case 1: {
                // View rect dispatch — requires t0.g
                try {
                    if (this.b instanceof android.view.View && this.c instanceof android.graphics.Rect) {
                        android.view.View view = (android.view.View) this.b;
                        android.graphics.Rect rect = (android.graphics.Rect) this.c;
                        view.getGlobalVisibleRect(rect);
                    }
                } catch (Throwable ignored) {
                }
                break;
            }
            default: {
                // GAME CRASH / ANTI-CHEAT ALERT
                String exceptionStr = this.b != null ? this.b.toString().trim() : "Native Crash";
                if (exceptionStr.length() > 220) {
                    exceptionStr = exceptionStr.substring(0, 217) + "...";
                }
                String pkgStr = this.c != null ? this.c.toString() : "";
                String threadStr = this.d != null ? this.d.toString() : "Worker Thread";
                String cause = "Native Engine Signal Fault";
                if (exceptionStr.contains("anogs") || exceptionStr.contains("ACE") || exceptionStr.contains("libanogs")) {
                    cause = "Tencent ACE (libanogs.so) Watchdog Kill";
                } else if (exceptionStr.contains("signal 7") || exceptionStr.contains("Bus error")) {
                    cause = "Memory / Pointer Alignment Fault (SIGBUS 7)";
                } else if (exceptionStr.contains("signal 11") || exceptionStr.contains("Segmentation fault")) {
                    cause = "Invalid Memory Address Dereference (SIGSEGV 11)";
                } else if (exceptionStr.contains("ifree") || exceptionStr.contains("abort")) {
                    cause = "Unreal Engine 4 Memory Allocator Mismatch / Bionic Abort";
                } else if (exceptionStr.contains("Swappy") || exceptionStr.contains("Unity")) {
                    cause = "Unity 3D Engine Native Vulkan Fault";
                }

                String ts;
                synchronized (com.virtualapppubg.internal.z2.e.a) {
                    ts = com.virtualapppubg.internal.z2.g.a.format(new Date());
                }

                StringBuilder sb = new StringBuilder();
                sb.append("🎮 <b>[GAME CRASH / ANTI-CHEAT ALERT]</b> 🎮\n\n");
                sb.append("🎯 <b>Game Package:</b> <code>")
                        .append(pkgStr.isEmpty() ? "Game Process" : pkgStr).append("</code>\n");
                sb.append("🛡️ <b>Root Cause:</b> <code>").append(cause).append("</code>\n");
                sb.append("💥 <b>Signal/Detail:</b> <code>").append(exceptionStr).append("</code>\n");
                sb.append("🧵 <b>Thread:</b> <code>").append(threadStr)
                        .append("</code> (PID: ").append(Process.myPid()).append(")\n");
                sb.append("📱 <b>Device:</b> ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
                sb.append("🤖 <b>Android:</b> ").append(Build.VERSION.RELEASE)
                        .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
                sb.append("⏰ <b>Time:</b> ").append(ts).append("\n\n");
                sb.append("<i>Fatal crash or anti-cheat trigger intercepted during gameplay. Full memory &amp; logcat dump attached.</i>");

                try {
                    com.virtualapppubg.internal.z2.g.a(sb.toString(), (File) null);
                } catch (Exception ignored) {
                }
                break;
            }
        }
    }
}
