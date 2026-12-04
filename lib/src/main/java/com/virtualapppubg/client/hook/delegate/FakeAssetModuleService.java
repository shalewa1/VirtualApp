package com.virtualapppubg.client.hook.delegate;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Process;
import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.helper.proto.AppInfo;
import java.util.ArrayList;
import java.util.Iterator;

public class FakeAssetModuleService extends Binder {
    private static final String TAG = "FakeAssetModuleService";
    private final IBinder mBase;

    public FakeAssetModuleService(IBinder iBinder) {
        this.mBase = iBinder;
    }

    private long getCallingIdentity(String pkg) {
        int uid = getCallingUid(pkg);
        if (uid <= 0) return 0;
        return (((long) uid) << 32) | (((long) Process.myPid()) & 4294967295L);
    }

    private int getCallingUid(String pkg) {
        if (pkg == null) return 0;
        AppInfo appInfo = VirtualCore.getCore().findApp(pkg);
        if (appInfo == null) return 0;
        ApplicationInfo appInf = appInfo.getApplicationInfo();
        if (appInf == null) return 0;
        int uid = appInf.uid;
        if (uid <= 0) return 0;
        return uid;
    }

    private boolean handleAssetModuleRequest(int code, String pkg, Parcel in, Parcel out) {
        ArrayList<String> packNames = new ArrayList<>();
        IBinder callback = null;
        Bundle extraBundle = null;
        try {
            if (code == 5) {
                if (in.readInt() != 0) {
                    extraBundle = (Bundle) Bundle.CREATOR.createFromParcel(in);
                }
                callback = in.readStrongBinder();
            } else {
                // codes 2 and 12
                int savedPos = in.dataPosition();
                try {
                    ArrayList<Bundle> bundleList = in.createTypedArrayList(Bundle.CREATOR);
                    if (bundleList != null) {
                        for (Bundle b : bundleList) {
                            if (b == null) continue;
                            String name = b.getString("module_name");
                            if (name == null) name = b.getString("pack_name");
                            if (name != null && !packNames.contains(name)) {
                                packNames.add(name);
                            }
                        }
                    }
                } catch (Throwable unused) {
                }
                try {
                    if (in.readInt() != 0) {
                        extraBundle = (Bundle) Bundle.CREATOR.createFromParcel(in);
                    }
                } catch (Throwable unused) {
                }
                in.setDataPosition(savedPos);
                try {
                    ArrayList<String> names = in.createStringArrayList();
                    if (names != null) packNames.addAll(names);
                } catch (Throwable unused) {
                }
            }
        } catch (Throwable unused) {
            return false;
        }

        ArrayList<String> allPacks = new ArrayList<>();
        if (!packNames.isEmpty()) allPacks.addAll(packNames);
        if (extraBundle != null) {
            ArrayList<String> bundlePacks = extraBundle.getStringArrayList("pack_names");
            if (bundlePacks != null) {
                for (String s : bundlePacks) {
                    if (!allPacks.contains(s)) allPacks.add(s);
                }
            }
        }
        try {
            PackageInfo pi = VirtualCore.getCore().getContext()
                    .getPackageManager().getPackageInfo(pkg, 0);
            if (pi != null && pi.splitNames != null) {
                for (String split : pi.splitNames) {
                    if (split != null && !allPacks.contains(split)) allPacks.add(split);
                }
            }
        } catch (Throwable unused) {
        }
        if (allPacks.isEmpty()) allPacks.add("Android");

        Bundle response = new Bundle();
        response.putStringArrayList("pack_names", allPacks);
        response.putLong("total_bytes_to_download", 0);
        Iterator<String> it = allPacks.iterator();
        while (it.hasNext()) {
            String pack = it.next();
            response.putInt("status:" + pack, 4);
            response.putInt("error_code:" + pack, 0);
            response.putLong("bytes_downloaded:" + pack, 1048576);
            response.putLong("total_bytes_to_download:" + pack, 1048576);
            response.putLong("pack_version:" + pack, 1);
            response.putLong("pack_base_version:" + pack, 1);
            response.putString("pack_version_tag:" + pack, "");
            response.putInt("status#" + pack, 4);
            response.putInt("error_code#" + pack, 0);
            response.putLong("bytes_downloaded#" + pack, 1048576);
            response.putLong("total_bytes_to_download#" + pack, 1048576);
            response.putInt("status", 4);
            response.putInt("error_code", 0);
            response.putLong("bytes_downloaded", 1048576);
        }
        response.putInt("app_version_code", 1);

        if (callback != null && callback.isBinderAlive()) {
            Parcel cb = Parcel.obtain();
            try {
                cb.writeInterfaceToken("com.google.android.play.core.assetpacks.protocol.IAssetModuleServiceCallback");
                if (code == 2) {
                    cb.writeInt(1);
                    cb.writeInt(1);
                    response.writeToParcel(cb, 0);
                    callback.transact(2, cb, null, 1);
                }
                ArrayList<Bundle> resultList = new ArrayList<>();
                resultList.add(response);
                cb.writeTypedList(resultList);
                callback.transact(5, cb, null, 1);
            } catch (Throwable unused) {
            } finally {
                cb.recycle();
            }
        }
        if (out != null) {
            try {
                out.writeNoException();
            } catch (Throwable unused) {
            }
        }
        return true;
    }

    @Override // android.os.Binder
    public void attachInterface(IInterface iInterface, String str) {
        IBinder base = this.mBase;
        if (base instanceof Binder) {
            ((Binder) base).attachInterface(iInterface, str);
            return;
        }
        super.attachInterface(iInterface, str);
    }

    @Override // android.os.Binder, android.os.IBinder
    public String getInterfaceDescriptor() {
        try {
            return this.mBase.getInterfaceDescriptor();
        } catch (Throwable unused) {
            return "com.google.android.play.core.assetpacks.protocol.IAssetModuleService";
        }
    }

    @Override // android.os.Binder
    public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws android.os.RemoteException {
        long identity = Binder.clearCallingIdentity();
        int savedPos = (data != null) ? data.dataPosition() : 0;
        try {
            if (code <= 20 && data != null) {
                data.enforceInterface("com.google.android.play.core.assetpacks.protocol.IAssetModuleService");
                String pkg = data.readString();
                long callingId = getCallingIdentity(pkg);
                if (callingId > 0) {
                    Binder.restoreCallingIdentity(callingId);
                }
                if (code == 12 || code == 5 || code == 2) {
                    if (handleAssetModuleRequest(code, pkg, data, reply)) {
                        data.setDataPosition(savedPos);
                        return true;
                    }
                }
                data.setDataPosition(savedPos);
            }
            boolean result = this.mBase.transact(code, data, reply, flags);
            Binder.restoreCallingIdentity(identity);
            return result;
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(identity);
            throw th;
        }
    }

    @Override // android.os.Binder, android.os.IBinder
    public IInterface queryLocalInterface(String str) {
        return this.mBase.queryLocalInterface(str);
    }

    @Override // android.os.Binder, android.os.IBinder
    public boolean isBinderAlive() {
        return this.mBase.isBinderAlive();
    }

    @Override // android.os.Binder, android.os.IBinder
    public boolean pingBinder() {
        return this.mBase.pingBinder();
    }
}
