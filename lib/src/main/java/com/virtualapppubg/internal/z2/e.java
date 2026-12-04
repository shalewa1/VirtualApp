package com.virtualapppubg.internal.z2;

import android.os.Build;
import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public abstract class e {
    public static final Object a = new Object();
    public static final SimpleDateFormat b = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
    public static volatile String c = "";

    public static String a() {
        try {
            java.lang.Process process = new ProcessBuilder("logcat", "-d", "-t", "80", "-v", "time")
                    .redirectErrorStream(true)
                    .start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            reader.close();
            return sb.toString();
        } catch (Exception e2) {
            return "";
        }
    }

    public static void b(Thread thread, Throwable th, String str) {
        if (th == null) {
            return;
        }
        try {
            StringWriter trace = new StringWriter();
            th.printStackTrace(new PrintWriter(trace));
            String time;
            synchronized (a) {
                time = b.format(new Date());
            }
            Log.e("VirtualapppubgLogger", "Crash [" + str + "] at " + time
                    + " pkg=" + c
                    + " pid=" + android.os.Process.myPid()
                    + " uid=" + android.os.Process.myUid()
                    + " thread=" + (thread != null ? thread.getName() + "(" + thread.getId() + ")" : "?")
                    + " device=" + Build.MANUFACTURER + " " + Build.MODEL
                    + " (" + Build.PRODUCT + ") android=" + Build.VERSION.RELEASE
                    + "\n" + trace);
        } catch (Throwable th2) {
            Log.e("VirtualapppubgLogger", "Error while formatting crash report", th2);
        }
        g.b(thread, th, str);
    }

    public static void c(String str, String str2) {
        c = str != null ? str : "";
    }
}
