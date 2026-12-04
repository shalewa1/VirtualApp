package com.virtualapppubg.internal.m1;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import com.virtualapppubg.app.MainActivity;
import java.util.ArrayList;
import java.util.List;

/**
 * Click listener of the "add" tile: lists user-installed host apps (plus a few system apps whose
 * package contains chrome/pubg/weather) in a "Select App to Add" dialog. In the APK this R8
 * switch-lambda class also carries four Material-components listeners (cases 1-4) that do not
 * belong to the app and are not reproduced.
 */

public final /* synthetic */ class g implements View.OnClickListener {
    public final /* synthetic */ int a;
    public final /* synthetic */ Object b;

    public /* synthetic */ g(int i, Object obj) {
        this.a = i;
        this.b = obj;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        MainActivity mainActivity = ((k) this.b).d;
        PackageManager packageManager = mainActivity.getPackageManager();
        List<ApplicationInfo> installedApplications = packageManager.getInstalledApplications(PackageManager.GET_META_DATA);
        ArrayList<ApplicationInfo> arrayList = new ArrayList<>();
        for (ApplicationInfo applicationInfo : installedApplications) {
            if ((applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0 || applicationInfo.packageName.contains("chrome") || applicationInfo.packageName.contains("pubg") || applicationInfo.packageName.contains("weather")) {
                arrayList.add(applicationInfo);
            }
        }
        if (arrayList.isEmpty()) {
            arrayList.addAll(installedApplications.subList(0, Math.min(15, installedApplications.size())));
        }
        com.virtualapppubg.internal.g.c adapter = new com.virtualapppubg.internal.g.c(mainActivity, arrayList, packageManager);
        new AlertDialog.Builder(mainActivity)
                .setTitle("Select App to Add")
                .setAdapter(adapter, new a(mainActivity, arrayList, 1))
                .setNegativeButton("Cancel", null)
                .create()
                .show();
    }
}
