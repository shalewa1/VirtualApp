package com.virtualapppubg.internal.m1;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.pm.ApplicationInfo;
import com.virtualapppubg.app.MainActivity;
import com.virtualapppubg.client.core.VirtualCore;
import java.util.List;

/**
 * Dialog item listener (R8 switch-lambda): case 0 = long-press menu of an installed app
 * (launch / sync OBB / delete), case 1 = an app picked in the "Select App to Add" dialog.
 */

public final /* synthetic */ class a implements DialogInterface.OnClickListener {
    public final /* synthetic */ int a;
    public final /* synthetic */ MainActivity b;
    public final /* synthetic */ Object c;

    public /* synthetic */ a(MainActivity mainActivity, Object obj, int i) {
        this.a = i;
        this.b = mainActivity;
        this.c = obj;
    }

    @Override // android.content.DialogInterface.OnClickListener
    public final void onClick(DialogInterface dialogInterface, int i) {
        MainActivity mainActivity = this.b;
        Object obj = this.c;
        if (this.a == 0) {
            l lVar = (l) obj;
            if (i == 0) {
                new Thread(new b(mainActivity, lVar.a, 0)).start();
            } else if (i == 1) {
                ProgressDialog progressDialog = new ProgressDialog(mainActivity);
                progressDialog.setTitle("Syncing OBB");
                progressDialog.setMessage("Checking and copying OBB files...");
                progressDialog.setCancelable(false);
                progressDialog.show();
                new Thread(new com.virtualapppubg.internal.t0.m(mainActivity, lVar.a, progressDialog, 1)).start();
            } else if (i == 2) {
                VirtualCore.getCore().uninstallApp(lVar.a);
                mainActivity.o();
            }
            return;
        }
        ApplicationInfo applicationInfo = (ApplicationInfo) ((List<?>) obj).get(i);
        String sourceDir = applicationInfo.sourceDir;
        String packageName = applicationInfo.packageName;
        ProgressDialog progressDialog2 = new ProgressDialog(mainActivity);
        progressDialog2.setTitle("Adding App");
        progressDialog2.setMessage("Preparing application and copying OBB files...");
        progressDialog2.setCancelable(false);
        progressDialog2.show();
        new Thread(new c(mainActivity, packageName, progressDialog2, sourceDir)).start();
    }
}
