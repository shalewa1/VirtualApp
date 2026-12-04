package com.virtualapppubg.internal.m1;

import android.content.pm.PackageInfo;
import android.os.Environment;
import android.util.Log;
import com.virtualapppubg.app.MainActivity;
import com.virtualapppubg.helper.storage.VirtualStorage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

/**
 * ObbCopyUtil: copies a game's OBB files from /sdcard/Android/obb/&lt;pkg&gt; into the virtual
 * OBB directory (NIO copy, then a root "cp" fallback, then a buffered copy).
 *
 * <p>The APK interpolates file names into "su -c" command lines inside double quotes, so a crafted
 * OBB file name could inject shell commands that run as root. Arguments are single-quoted here
 * ({@link #shellQuote(String)}); the copy strategy is otherwise unchanged.
 */

public abstract class o {
    /** Games whose OBB data is always copied when they are added. */
    public static final HashSet<String> a = new HashSet<>(Arrays.asList("com.tencent.ig", "com.pubg.krmobile", "com.vng.pubgmobile", "com.rekoo.pubgm", "com.pubg.imobile", "com.tencent.iglite", "com.tencent.tmgp.pubgmhd", "com.tencent.igbeta", "com.proximabeta.mf.uamo", "com.epicgames.portal", "com.riotgames.league.wildrift", "com.activision.callofduty.shooter", "com.garena.game.codm", "com.dts.freefireth", "com.dts.freefiremax"));

    private static final String TAG = "ObbCopyUtil";

    /** Copies all OBB files of {@code str}; reports progress through {@code dVar}. */
    public static n a(MainActivity mainActivity, String str, d dVar) {
        try {
            d(str);
            File obbDir = VirtualStorage.getObbDir(str);
            ArrayList<File> files = c(mainActivity, str);
            if (files.isEmpty()) {
                return new n("No OBB files found to copy", 0);
            }
            if (!obbDir.exists()) {
                obbDir.mkdirs();
            }
            int copied = 0;
            for (int i = 0; i < files.size(); i++) {
                File source = files.get(i);
                File target = new File(obbDir, source.getName());
                boolean upToDate = target.exists() && target.length() > 0 && (source.length() <= 0 || target.length() == source.length());
                if (upToDate || b(source, target)) {
                    copied++;
                }
                dVar.a(copied, files.size(), source.getName());
            }
            return new n("Copied " + copied + " / " + files.size() + " OBB files", copied);
        } catch (Throwable th) {
            Log.e(TAG, "Error copying OBB files: " + th.getMessage(), th);
            return new n("OBB copy failed: " + th.getMessage(), 0);
        }
    }

    private static boolean isComplete(File source, File target) {
        return target.exists() && target.length() > 0 && (source.length() <= 0 || target.length() == source.length());
    }

    private static void closeQuietly(java.io.Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Throwable unused) {
            }
        }
    }

    /** Copies one file: NIO transfer, then root cp, then a plain buffered copy. */
    public static boolean b(File file, File file2) {
        File parentFile = file2.getParentFile();
        if (parentFile != null && !parentFile.exists()) {
            parentFile.mkdirs();
        }
        FileInputStream in = null;
        FileOutputStream out = null;
        FileChannel inChannel = null;
        FileChannel outChannel = null;
        try {
            in = new FileInputStream(file);
            out = new FileOutputStream(file2);
            inChannel = in.getChannel();
            outChannel = out.getChannel();
            long size = inChannel.size();
            long position = 0;
            while (position < size) {
                long transferred = inChannel.transferTo(position, 33554432L, outChannel);
                if (transferred <= 0) {
                    break;
                }
                position += transferred;
            }
            if (isComplete(file, file2)) {
                return true;
            }
        } catch (Throwable th) {
            Log.w(TAG, "Java copy failed (" + th.getMessage() + "), trying root copy...");
        } finally {
            closeQuietly(inChannel);
            closeQuietly(outChannel);
            closeQuietly(in);
            closeQuietly(out);
        }
        try {
            String source = shellQuote(file.getAbsolutePath());
            String target = shellQuote(file2.getAbsolutePath());
            if (Runtime.getRuntime().exec(new String[]{"su", "-c", "cp " + source + " " + target + " && chmod 666 " + target}).waitFor() == 0 && file2.exists() && file2.length() > 0) {
                return true;
            }
        } catch (Throwable th2) {
            Log.w(TAG, "Root copy error: " + th2.getMessage());
        }
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                try {
                    byte[] buffer = new byte[65536];
                    while (true) {
                        int read = fileInputStream.read(buffer);
                        if (read == -1) {
                            break;
                        }
                        fileOutputStream.write(buffer, 0, read);
                    }
                    fileOutputStream.flush();
                    return file2.exists() && file2.length() > 0;
                } finally {
                    fileOutputStream.close();
                }
            } finally {
                fileInputStream.close();
            }
        } catch (Throwable th3) {
            Log.e(TAG, "Buffered copy failed: " + th3.getMessage());
            return false;
        }
    }

    /** Finds the OBB files of {@code str}: listFiles, list(), well-known names, then root ls. */
    public static ArrayList<File> c(MainActivity mainActivity, String str) {
        ArrayList<File> arrayList = new ArrayList<>();
        File obbDir = d(str);
        try {
            File[] listFiles = obbDir.listFiles(new m());
            if (listFiles != null) {
                for (File file : listFiles) {
                    if (file.isFile() && file.length() > 0) {
                        arrayList.add(file);
                    }
                }
            }
        } catch (Throwable th) {
            Log.w(TAG, "listFiles failed for " + obbDir.getPath() + ": " + th.getMessage());
        }
        if (!arrayList.isEmpty()) {
            return arrayList;
        }
        try {
            String[] list = obbDir.list();
            if (list != null) {
                for (String name : list) {
                    if (name != null && name.toLowerCase().endsWith(".obb")) {
                        File file2 = new File(obbDir, name);
                        if (file2.exists() && file2.isFile() && file2.length() > 0) {
                            arrayList.add(file2);
                        }
                    }
                }
            }
        } catch (Throwable th2) {
            Log.w(TAG, "File.list() failed: " + th2.getMessage());
        }
        if (!arrayList.isEmpty()) {
            return arrayList;
        }
        HashSet<String> names = new HashSet<>();
        int versionCode = -1;
        try {
            PackageInfo packageInfo = mainActivity.getPackageManager().getPackageInfo(str, 0);
            if (packageInfo != null) {
                versionCode = packageInfo.versionCode;
            }
        } catch (Throwable unused) {
        }
        if (versionCode > 0) {
            addObbNames(names, versionCode, str);
            for (int delta = -20; delta <= 20; delta++) {
                addObbNames(names, versionCode + delta, str);
            }
        }
        for (int v = 18000; v <= 25000; v += 5) {
            addObbNames(names, v, str);
        }
        for (int v2 = 1; v2 <= 1000; v2++) {
            addObbNames(names, v2, str);
        }
        for (int v3 : new int[]{21525, 21735, 21740, 20525, 21783, 21780, 203897, 824, 188}) {
            addObbNames(names, v3, str);
        }
        for (String name2 : names) {
            File file3 = new File(obbDir, name2);
            if (file3.exists() && file3.isFile() && file3.length() > 0 && !arrayList.contains(file3)) {
                arrayList.add(file3);
            }
        }
        if (!arrayList.isEmpty()) {
            return arrayList;
        }
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"su", "-c", "ls " + shellQuote(obbDir.getAbsolutePath())});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                String name3 = line.trim();
                if (name3.toLowerCase().endsWith(".obb") && name3.indexOf('/') < 0) {
                    File file4 = new File(obbDir, name3);
                    if (!arrayList.contains(file4)) {
                        arrayList.add(file4);
                    }
                }
            }
            process.waitFor();
        } catch (Throwable th3) {
            Log.w(TAG, "Root ls fallback failed: " + th3.getMessage());
        }
        return arrayList;
    }

    private static void addObbNames(HashSet<String> names, int version, String packageName) {
        names.add("main." + version + "." + packageName + ".obb");
        names.add("patch." + version + "." + packageName + ".obb");
    }

    /** /sdcard/Android/obb/&lt;pkg&gt;. */
    public static File d(String str) {
        return new File(Environment.getExternalStorageDirectory(), "Android/obb/" + str);
    }

    /** POSIX single-quote escaping for "su -c" command lines. */
    static String shellQuote(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }
}
