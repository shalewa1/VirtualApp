package com.virtualapppubg.app;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.AppInfo;
import com.virtualapppubg.internal.m1.k;
import com.virtualapppubg.internal.m1.l;
import java.util.ArrayList;
import java.util.List;

/**
 * Launcher activity: a 4-column grid of the apps installed in the virtual space plus an "add"
 * tile. The APK extends the R8-renamed AppCompatActivity (g.l) whose constructor inlines
 * AppCompat's delegate setup; the real AppCompatActivity is used here.
 */

public class MainActivity extends AppCompatActivity {
    public static final /* synthetic */ int y = 0;
    public RecyclerView v;
    public k w;
    public final ArrayList<l> x = new ArrayList<>();

    /** Reloads the grid from VirtualCore.getAllApps(). */
    public final void o() {
        ArrayList<l> arrayList = this.x;
        arrayList.clear();
        try {
            List<AppInfo> allApps = VirtualCore.getCore().getAllApps();
            if (allApps != null) {
                PackageManager packageManager = getPackageManager();
                for (AppInfo appInfo : allApps) {
                    String str;
                    if (appInfo == null || (str = appInfo.packageName) == null) {
                        continue;
                    }
                    l lVar = new l();
                    lVar.a = str;
                    lVar.b = str;
                    try {
                        try {
                            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(str, 0);
                            lVar.b = packageManager.getApplicationLabel(applicationInfo).toString();
                            lVar.c = packageManager.getApplicationIcon(applicationInfo);
                        } catch (Throwable unused) {
                            PackageInfo packageArchiveInfo;
                            ApplicationInfo applicationInfo2;
                            String apkPath = appInfo.apkPath;
                            if (apkPath != null && (packageArchiveInfo = packageManager.getPackageArchiveInfo(apkPath, 0)) != null && (applicationInfo2 = packageArchiveInfo.applicationInfo) != null) {
                                applicationInfo2.sourceDir = apkPath;
                                applicationInfo2.publicSourceDir = apkPath;
                                lVar.b = packageManager.getApplicationLabel(applicationInfo2).toString();
                                lVar.c = packageManager.getApplicationIcon(applicationInfo2);
                            }
                        }
                    } catch (Throwable unused2) {
                    }
                    if (lVar.c == null) {
                        lVar.c = getDrawable(android.R.drawable.sym_def_app_icon);
                    }
                    arrayList.add(lVar);
                }
            }
        } catch (Throwable unused3) {
        }
        this.w.notifyDataSetChanged();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_main);
        RecyclerView recyclerView = (RecyclerView) findViewById(R.id.rvAppGrid);
        this.v = recyclerView;
        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));
        k kVar = new k(this);
        this.w = kVar;
        this.v.setAdapter(kVar);
        if (Build.VERSION.SDK_INT >= 30) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    Intent intent = new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION");
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Throwable unused) {
                    startActivity(new Intent("android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"));
                }
            }
        } else if (checkSelfPermission("android.permission.READ_EXTERNAL_STORAGE") != 0) {
            requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE", "android.permission.WRITE_EXTERNAL_STORAGE"}, 101);
        }
        o();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        o();
    }
}
