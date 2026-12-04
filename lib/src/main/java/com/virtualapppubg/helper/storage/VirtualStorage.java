package com.virtualapppubg.helper.storage;

import android.content.Context;
import android.os.Process;
import com.virtualapppubg.client.core.VirtualCore;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public final class VirtualStorage {
    public static final boolean NATIVE_REDIRECT_ENABLED = false;
    private static final String[] STANDARD_DIRS = {"Alarms", "Android/data", "Android/obb", "Android/media", "DCIM", "Documents", "Download", "Movies", "Music", "Notifications", "Pictures", "Podcasts", "Ringtones"};
    private static volatile File sRoot;

    private VirtualStorage() {
    }

    private static File computeRoot() {
        String hostPkg = VirtualCore.getCore().getHostPkg();
        File file = new File(getRealExternalRoot(), "Android/data/" + hostPkg + "/files/Storage/0");
        if (prepareDir(file)) {
            return file;
        }
        Context context = VirtualCore.getCore().getContext();
        File file2 = new File(context != null ? context.getFilesDir() : new File("/data/user/0/" + hostPkg + "/files"), "Storage/0");
        prepareDir(file2);
        return file2;
    }

    public static void ensureTree(String str) {
        File root = getRoot();
        for (String str2 : STANDARD_DIRS) {
            new File(root, str2).mkdirs();
        }
        if (str == null || !isSafeName(str)) {
            return;
        }
        new File(root, "Android/data/" + str + "/files").mkdirs();
        new File(root, "Android/data/" + str + "/cache").mkdirs();
        new File(root, "Android/obb/".concat(str)).mkdirs();
        new File(root, "Android/media/".concat(str)).mkdirs();
    }

    public static File getDataDir(String str) {
        return new File(getRoot(), "Android/data/" + str);
    }

    public static File getObbDir(String str) {
        return new File(getRoot(), "Android/obb/" + str);
    }

    public static File getRealExternalRoot() {
        return new File("/storage/emulated/" + (Process.myUid() / 100000));
    }

    public static List<String> getRealStorageAliases() {
        int iMyUid = Process.myUid() / 100000;
        ArrayList arrayList = new ArrayList();
        arrayList.add("/storage/emulated/" + iMyUid);
        arrayList.add("/storage/self/primary");
        arrayList.add("/sdcard");
        arrayList.add("/mnt/sdcard");
        arrayList.add("/storage/emulated/legacy");
        arrayList.add("/mnt/runtime/default/emulated/" + iMyUid);
        arrayList.add("/mnt/runtime/read/emulated/" + iMyUid);
        arrayList.add("/mnt/runtime/write/emulated/" + iMyUid);
        arrayList.add("/mnt/user/" + iMyUid + "/primary");
        arrayList.add("/mnt/pass_through/" + iMyUid + "/emulated/" + iMyUid);
        return arrayList;
    }

    public static File getRoot() {
        File fileComputeRoot = sRoot;
        if (fileComputeRoot == null) {
            synchronized (VirtualStorage.class) {
                try {
                    fileComputeRoot = sRoot;
                    if (fileComputeRoot == null) {
                        fileComputeRoot = computeRoot();
                        sRoot = fileComputeRoot;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return fileComputeRoot;
    }

    public static boolean isInsideRoot(String str) {
        if (str == null) {
            return false;
        }
        String path = getRoot().getPath();
        if (str.startsWith(path)) {
            return str.length() == path.length() || str.charAt(path.length()) == '/';
        }
        return false;
    }

    private static boolean isSafeName(String str) {
        return (str == null || str.length() <= 0 || str.contains("/") || str.equals(".") || str.equals("..")) ? false : true;
    }

    private static boolean prepareDir(File file) {
        try {
            if (!file.exists()) {
                file.mkdirs();
            }
            return file.exists() && file.isDirectory();
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void prepareForApp(String str) {
        ensureTree(str);
    }

    public static void prepareHost(Context context) {
        try {
            context.getExternalFilesDir(null);
        } catch (Throwable unused) {
        }
        try {
            getRoot();
        } catch (Throwable unused2) {
        }
    }

    public static void rewriteVolumes(Object obj) {
        if (obj instanceof Object[]) {
            File root = getRoot();
            for (Object obj2 : (Object[]) obj) {
                if (obj2 != null) {
                    try {
                        if (Boolean.TRUE.equals(obj2.getClass().getMethod("isPrimary", new Class[0]).invoke(obj2, new Object[0]))) {
                            setFileField(obj2, "mPath", root);
                            setFileField(obj2, "mInternalPath", root);
                        }
                    } catch (Throwable unused) {
                    }
                }
            }
        }
    }

    private static void setFileField(Object obj, String str, File file) {
        try {
            Field declaredField = obj.getClass().getDeclaredField(str);
            declaredField.setAccessible(true);
            declaredField.set(obj, file);
        } catch (Throwable unused) {
        }
    }
}
