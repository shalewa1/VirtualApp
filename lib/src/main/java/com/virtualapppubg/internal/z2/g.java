package com.virtualapppubg.internal.z2;

import android.os.Build;
import android.os.Process;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class g {
    public static SimpleDateFormat a = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
    static long b = 0L;

    // We don't actually want to send anything so commented out for now
    private static final String BOT_TOKEN = ""; // we don't actually want to send anything so commented out
    private static final long CHAT_ID = 0L; // we don't actually want to send anything so commented out

    public static void a(String str, File file) throws IOException {
        String ts;
        synchronized (e.a) {
            ts = a.format(new Date());
        }

        File logFile = file;
        if (logFile == null || logFile.length() == 0) {
            logFile = new File(android.os.Environment.getExternalStorageDirectory(),
                    "Virtualapppubglog_dump_" + ts + ".txt");
            StringBuilder logSb = new StringBuilder();
            logSb.append("=== Virtualapppubg Crash Dump ===\n");
            logSb.append("Time: ").append(ts).append("\n");
            logSb.append("Package: ").append(e.c).append("\n");
            logSb.append("Device: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
            logSb.append("Android: ").append(Build.VERSION.RELEASE)
                    .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
            logSb.append("PID: ").append(Process.myPid()).append("\n\n");
            logSb.append("=== LOGCAT (last 600 lines) ===\n");
            try {
                java.lang.Process proc = new ProcessBuilder("logcat", "-d", "-t", "600", "-v", "time")
                        .redirectErrorStream(true).start();
                BufferedReader br = new BufferedReader(new InputStreamReader(proc.getInputStream()));
                String line;
                while ((line = br.readLine()) != null) {
                    logSb.append(line).append('\n');
                }
                br.close();
            } catch (IOException ignored) {
            }
            FileWriter fw = new FileWriter(logFile);
            fw.write(logSb.toString());
            fw.close();
        }

        String boundary = "VirtualapppubgBoundary" + ts;
        boolean sent = false;

        if (logFile.exists() && logFile.length() < 4 * 1024 * 1024L) {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(
                        "https://api.telegram.org/bot" + BOT_TOKEN + "/sendDocument").openConnection();
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                OutputStream os = conn.getOutputStream();
                d(os, boundary, "chat_id", String.valueOf(CHAT_ID));
                d(os, boundary, "caption", str.length() > 1024 ? str.substring(0, 1021) + "..." : str);
                d(os, boundary, "parse_mode", "HTML");
                os.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"document\"; filename=\""
                        + logFile.getName() + "\"\r\nContent-Type: text/plain\r\n\r\n").getBytes("UTF-8"));
                FileInputStream fis = new FileInputStream(logFile);
                byte[] buf = new byte[4096];
                int len;
                while ((len = fis.read(buf)) != -1) {
                    os.write(buf, 0, len);
                }
                fis.close();
                os.write(("\r\n--" + boundary + "--\r\n").getBytes("UTF-8"));
                os.flush();
                os.close();
                int code = conn.getResponseCode();
                conn.disconnect();
                sent = code >= 200 && code < 300;
            } catch (Exception ignored) {
            }
        }

        if (!sent) {
            try {
                String msg = str.length() > 4096 ? str.substring(0, 4093) + "..." : str;
                String body = "{\"chat_id\":" + CHAT_ID + ",\"text\":"
                        + "\"" + msg.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""
                        + ",\"parse_mode\":\"HTML\"}";
                HttpURLConnection conn2 = (HttpURLConnection) new URL(
                        "https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage").openConnection();
                conn2.setDoOutput(true);
                conn2.setRequestMethod("POST");
                conn2.setRequestProperty("Content-Type", "application/json");
                conn2.setConnectTimeout(10000);
                conn2.setReadTimeout(10000);
                DataOutputStream dos = new DataOutputStream(conn2.getOutputStream());
                dos.write(body.getBytes("UTF-8"));
                dos.flush();
                dos.close();
                conn2.getResponseCode();
                conn2.disconnect();
            } catch (Exception ignored) {
            }
        }
    }

    public static void b(Thread thread, Throwable th, String str) {
        if (th == null) {
            return;
        }
        String pkgStr = e.c != null ? e.c.toLowerCase(Locale.US) : "";
        String throwStr = th.toString().toLowerCase(Locale.US);
        String strLower = str != null ? str.toLowerCase(Locale.US) : "";

        if (strLower.contains("startup") || strLower.contains("bindapplication")
                || strLower.contains("applicationoncreate") || strLower.contains("installcontentproviders")) {
            c(thread, th, e.c);
            return;
        }

        if (pkgStr.contains("vending") || pkgStr.contains("gms")
                || throwStr.contains("vending") || throwStr.contains("gms") || throwStr.contains("chimera")
                || (str != null && (str.contains("signin") || str.contains("account") || str.contains("auth")))) {
            long now = System.currentTimeMillis();
            if (now - b < 6000L) {
                return;
            }
            b = now;
            final Thread t = thread;
            final Throwable th2 = th;
            Thread uploadThread = new Thread(new f(t, th2, "Google Play / GMS Sign-In Operation", 1),
                    "VirtualapppubgPlayStoreCrashUpload");
            uploadThread.start();
            try {
                uploadThread.join(3500L);
            } catch (InterruptedException ignored) {
            }
            return;
        }

        if (!pkgStr.contains("pubg") && !pkgStr.contains("vng") && !pkgStr.contains("tencent")
                && !pkgStr.contains("proxima") && !pkgStr.contains("herogame") && !pkgStr.contains("activision")
                && !pkgStr.contains("epicgames") && !pkgStr.contains("riot") && !pkgStr.contains("nautilus")
                && !pkgStr.contains("axlebolt") && !pkgStr.contains("garena") && !pkgStr.contains("game")
                && !throwStr.contains("anogs") && !throwStr.contains("ue4") && !throwStr.contains("unity")) {
            c(thread, th, e.c);
            return;
        }

        String str2 = th.getClass().getSimpleName() + ": " + th.getMessage();
        String threadName = thread != null ? thread.getName() : "main";
        long now = System.currentTimeMillis();
        if (now - b < 6000L) {
            return;
        }
        b = now;
        Thread uploadThread = new Thread(new com.virtualapppubg.internal.j.g(str2, e.c, threadName),
                "VirtualapppubgGameCrashUpload");
        uploadThread.start();
        try {
            uploadThread.join(3500L);
        } catch (InterruptedException ignored) {
        }
    }

    public static void c(Thread thread, Throwable th, String str) {
        long now = System.currentTimeMillis();
        if (now - b < 6000L) {
            return;
        }
        b = now;
        Thread uploadThread = new Thread(new f(thread, th, str != null ? str : "startup", 0),
                "VirtualapppubgStartupCrashUpload");
        uploadThread.start();
        try {
            uploadThread.join(3500L);
        } catch (InterruptedException ignored) {
        }
    }

    public static void d(OutputStream os, String boundary, String name, String value) throws IOException {
        String header = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + name + "\"\r\n\r\n";
        os.write(header.getBytes("UTF-8"));
        os.write(value.getBytes("UTF-8"));
        os.write("\r\n".getBytes("UTF-8"));
    }
}
