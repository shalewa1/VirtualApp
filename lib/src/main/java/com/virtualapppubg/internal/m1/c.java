package com.virtualapppubg.internal.m1;

import android.app.ProgressDialog;
import android.widget.Toast;
import com.virtualapppubg.app.MainActivity;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.InstallResult;
import com.virtualapppubg.helper.storage.VirtualStorage;
import com.virtualapppubg.internal.g.l0;
import java.io.File;

/**
 * storage, copy OBB files of known OBB games, install with flags 36), case 1 = result on the UI
 * thread (the progress dialog is dismissed quietly and the result is always reported).
 */

public final /* synthetic */ class c implements Runnable {
    public final /* synthetic */ int a;
    public final /* synthetic */ MainActivity b;
    public final /* synthetic */ ProgressDialog c;
    public final /* synthetic */ String d;
    public final /* synthetic */ Object e;

    public /* synthetic */ c(MainActivity mainActivity, ProgressDialog progressDialog, String str, InstallResult installResult) {
        this.a = 1;
        this.b = mainActivity;
        this.c = progressDialog;
        this.d = str;
        this.e = installResult;
    }

    public /* synthetic */ c(MainActivity mainActivity, String str, ProgressDialog progressDialog, String str2) {
        this.a = 0;
        this.b = mainActivity;
        this.d = str;
        this.c = progressDialog;
        this.e = str2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        String packageName = this.d;
        MainActivity mainActivity = this.b;
        ProgressDialog progressDialog = this.c;
        if (this.a == 0) {
            String apkPath = (String) this.e;
            try {
                VirtualStorage.ensureTree(packageName);
                if (packageName != null) {
                    boolean hasObb = o.a.contains(packageName);
                    if (!hasObb) {
                        File obbDir = o.d(packageName);
                        hasObb = obbDir.exists() && obbDir.isDirectory();
                    }
                    if (hasObb) {
                        mainActivity.runOnUiThread(new l0(progressDialog, 3, packageName));
                        n result = o.a(mainActivity, packageName, new d(mainActivity, progressDialog, 1));
                        if (result.b > 0) {
                            mainActivity.runOnUiThread(new l0(mainActivity, 4, result));
                        }
                    }
                }
                mainActivity.runOnUiThread(new com.virtualapppubg.internal.b.d(6, progressDialog));
                mainActivity.runOnUiThread(new c(mainActivity, progressDialog, packageName, VirtualCore.getCore().installApp(apkPath, 36)));
            } catch (Throwable th) {
                mainActivity.runOnUiThread(new e(mainActivity, progressDialog, th, 1));
            }
            return;
        }
        InstallResult installResult = (InstallResult) this.e;
        try {
            if (progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
        } catch (Throwable unused) {
        }
        boolean installed = VirtualCore.getCore().isAppInstalled(packageName);
        if ((installResult != null && installResult.isSuccess) || installed) {
            mainActivity.o();
            Toast.makeText(mainActivity, "Application added successfully!", Toast.LENGTH_SHORT).show();
            return;
        }
        String error = (installResult == null || installResult.error == null) ? "Unable to install application" : installResult.error;
        mainActivity.runOnUiThread(new b(mainActivity, error, 1));
    }
}
