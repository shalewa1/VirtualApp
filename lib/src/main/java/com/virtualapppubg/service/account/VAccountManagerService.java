package com.virtualapppubg.service.account;

import android.R;
import android.accounts.Account;
import android.accounts.AccountAuthenticatorResponse;
import android.accounts.AuthenticatorDescription;
import android.accounts.GrantCredentialsPermissionActivity;
import android.accounts.IAccountManagerResponse;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;
import com.virtualapppubg.internal.b.j;
import com.virtualapppubg.internal.c3.b;
import com.virtualapppubg.internal.c3.c;
import com.virtualapppubg.internal.c3.e;
import com.virtualapppubg.internal.c3.f;
import com.virtualapppubg.internal.c3.g;
import com.virtualapppubg.internal.c3.i;
import com.virtualapppubg.internal.c3.k;
import com.virtualapppubg.internal.c3.l;
import com.virtualapppubg.internal.c3.m;
import com.virtualapppubg.internal.c3.n;
import com.virtualapppubg.internal.c3.o;
import com.virtualapppubg.internal.c3.p;
import com.virtualapppubg.internal.c3.q;
import com.virtualapppubg.internal.c3.r;
import com.virtualapppubg.internal.g.b0;
import com.virtualapppubg.service.IAccountManager;
import java.io.File;
import java.io.FileDescriptor;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class VAccountManagerService extends IAccountManager.Stub implements g {
    private static final String ACCOUNTS_ID = "_id";
    private static final String ACCOUNTS_NAME = "name";
    private static final String ACCOUNTS_PASSWORD = "password";
    private static final String ACCOUNTS_TYPE = "type";
    private static final String AUTHTOKENS_ACCOUNTS_ID = "accounts_id";
    private static final String AUTHTOKENS_ID = "_id";
    private static final String AUTHTOKENS_TYPE = "type";
    private static final String COUNT_OF_MATCHING_GRANTS = "SELECT COUNT(*) FROM grants, accounts WHERE accounts_id=_id AND uid=? AND auth_token_type=? AND name=? AND type=?";
    private static final String DATABASE_NAME = "accounts.db";
    private static final int DATABASE_VERSION = 4;
    private static final String EXTRAS_ACCOUNTS_ID = "accounts_id";
    private static final String EXTRAS_ID = "_id";
    private static final String EXTRAS_KEY = "key";
    private static final String EXTRAS_VALUE = "value";
    private static final String GRANTS_ACCOUNTS_ID = "accounts_id";
    private static final String GRANTS_AUTH_TOKEN_TYPE = "auth_token_type";
    private static final String GRANTS_GRANTEE_UID = "uid";
    private static final int MESSAGE_TIMED_OUT = 3;
    private static final String META_KEY = "key";
    private static final String META_VALUE = "value";
    private static final String SELECTION_AUTHTOKENS_BY_ACCOUNT = "accounts_id=(select _id FROM accounts WHERE name=? AND type=?)";
    private static final String SELECTION_USERDATA_BY_ACCOUNT = "accounts_id=(select _id FROM accounts WHERE name=? AND type=?)";
    private static final String TABLE_ACCOUNTS = "accounts";
    private static final String TABLE_AUTHTOKENS = "authtokens";
    private static final String TABLE_EXTRAS = "extras";
    private static final String TABLE_GRANTS = "grants";
    private static final String TABLE_META = "meta";
    private static final String TAG = "VAccountManagerService";
    private static final int TIMEOUT_DELAY_MS = 60000;
    private final HashMap<String, Account[]> mAccountCache;
    private HashMap<Account, HashMap<String, String>> mAuthTokenCache;
    private final c mAuthenticatorCache;
    public final Object mCacheLock;
    public final Context mContext;
    private final HashMap<Pair<Pair<Account, String>, Integer>, Integer> mCredentialsPermissionNotificationIds;
    public final p mMessageHandler;
    private HandlerThread mMessageThread;
    private final AtomicInteger mNotificationIds;
    private final n mOpenHelper;
    private final PackageManager mPackageManager;
    public final LinkedHashMap<String, a> mSessions;
    private final HashMap<Account, Integer> mSigninRequiredNotificationIds;
    private HashMap<Account, HashMap<String, String>> mUserDataCache;
    private static final String ACCOUNTS_TYPE_COUNT = "count(type)";
    private static final String[] ACCOUNT_TYPE_COUNT_PROJECTION = {"type", ACCOUNTS_TYPE_COUNT};
    private static final String AUTHTOKENS_AUTHTOKEN = "authtoken";
    private static final String[] COLUMNS_AUTHTOKENS_TYPE_AND_AUTHTOKEN = {"type", AUTHTOKENS_AUTHTOKEN};
    private static final String[] COLUMNS_EXTRAS_KEY_AND_VALUE = {"key", "value"};
    private static final Account[] EMPTY_ACCOUNT_ARRAY = new Account[0];
    private static AtomicReference<VAccountManagerService> sThis = new AtomicReference<>();
    private static final Intent ACCOUNTS_CHANGED_INTENT = new Intent("android.accounts.LOGIN_ACCOUNTS_CHANGED");

    public VAccountManagerService(Context context) {
        this(context, context.getPackageManager(), new b(context, b.n));
    }

    private boolean addAccountInternal(Account account, String str, Bundle bundle) {
        if (account == null) {
            return false;
        }
        synchronized (this.mCacheLock) {
            SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
            writableDatabase.beginTransaction();
            try {
                if (DatabaseUtils.longForQuery(writableDatabase, "select count(*) from accounts WHERE name=? AND type=?", new String[]{account.name, account.type}) > 0) {
                    writableDatabase.endTransaction();
                    return false;
                }
                ContentValues contentValues = new ContentValues();
                contentValues.put(ACCOUNTS_NAME, account.name);
                contentValues.put("type", account.type);
                contentValues.put(ACCOUNTS_PASSWORD, str);
                long jInsert = writableDatabase.insert(TABLE_ACCOUNTS, ACCOUNTS_NAME, contentValues);
                if (jInsert < 0) {
                    writableDatabase.endTransaction();
                    return false;
                }
                if (bundle != null) {
                    for (String str2 : bundle.keySet()) {
                        if (insertExtraLocked(writableDatabase, jInsert, str2, bundle.getString(str2)) < 0) {
                            writableDatabase.endTransaction();
                            return false;
                        }
                    }
                }
                writableDatabase.setTransactionSuccessful();
                insertAccountIntoCacheLocked(account);
                writableDatabase.endTransaction();
                sendAccountsChangedBroadcast();
                if ("com.google".equals(account.type)) {
                    restartPlayStoreProcess();
                }
                return true;
            } catch (Throwable th) {
                writableDatabase.endTransaction();
                throw th;
            }
        }
    }

    private void checkAuthenticateAccountsPermission(Account account) {
        checkBinderPermission("android.permission.AUTHENTICATE_ACCOUNTS");
        checkCallingUidAgainstAuthenticator(account);
    }

    private void checkBinderPermission(String... strArr) {
    }

    private void checkCallingUidAgainstAuthenticator(Account account) {
    }

    private void checkManageAccountsOrUseCredentialsPermissions() {
        checkBinderPermission("android.permission.MANAGE_ACCOUNTS", "android.permission.USE_CREDENTIALS");
    }

    private void checkManageAccountsPermission() {
        checkBinderPermission("android.permission.MANAGE_ACCOUNTS");
    }

    private void checkReadAccountsPermission() {
        checkBinderPermission("android.permission.GET_ACCOUNTS");
    }

    /**
     * Framework string ids hard-coded by the APK (com.android.internal.R.string values of the SDK it
     * was built against). They are resolved by name first because internal ids differ per release.
     */
    private static final int APK_PERMISSION_REQUEST_NOTIFICATION_WITH_SUBTITLE = 0x01040426;
    private static final int APK_NOTIFICATION_TITLE = 0x010400e1;
    private static final String NOTIFICATION_CHANNEL_ID = "virtualapppubg_accounts";

    private String frameworkString(String name, int apkId, Object... formatArgs) {
        int id = Resources.getSystem().getIdentifier(name, "string", "android");
        try {
            return this.mContext.getString(id != 0 ? id : apkId, formatArgs);
        } catch (Throwable unused) {
            return null;
        }
    }

    /**
     * The APK builds these notifications with Notification.setLatestEventInfo(), which no longer
     * exists on API 23+ (NoSuchMethodError); Notification.Builder is the supported equivalent.
     */
    private Notification buildNotification(CharSequence title, CharSequence text, PendingIntent pendingIntent) {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager notificationManager = (NotificationManager) this.mContext.getSystemService("notification");
            if (notificationManager != null && notificationManager.getNotificationChannel(NOTIFICATION_CHANNEL_ID) == null) {
                notificationManager.createNotificationChannel(new NotificationChannel(NOTIFICATION_CHANNEL_ID, "Accounts", NotificationManager.IMPORTANCE_DEFAULT));
            }
            builder = new Notification.Builder(this.mContext, NOTIFICATION_CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this.mContext);
        }
        return builder.setSmallIcon(R.drawable.stat_sys_warning).setWhen(0L).setContentTitle(title).setContentText(text).setContentIntent(pendingIntent).build();
    }

    private void createNoCredentialsPermissionNotification(Account account, Intent intent) {
        CharSequence charSequenceSubstring;
        int intExtra = intent.getIntExtra(GRANTS_GRANTEE_UID, -1);
        String stringExtra = intent.getStringExtra("authTokenType");
        String string = frameworkString("permission_request_notification_with_subtitle", APK_PERMISSION_REQUEST_NOTIFICATION_WITH_SUBTITLE, account.name);
        if (string == null) {
            string = account.name;
        }
        int iIndexOf = string.indexOf(10);
        if (iIndexOf > 0) {
            String strSubstring = string.substring(0, iIndexOf);
            charSequenceSubstring = string.substring(iIndexOf + 1);
            string = strSubstring;
        } else {
            charSequenceSubstring = "";
        }
        Context context = this.mContext;
        Notification notification = buildNotification(string, charSequenceSubstring, PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_CANCEL_CURRENT));
        installNotification(getCredentialPermissionNotificationId(account, stringExtra, intExtra).intValue(), notification);
    }

    
    public void doNotification(Account account, CharSequence charSequence, Intent intent) {
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            if (intent.getComponent() == null || !GrantCredentialsPermissionActivity.class.getName().equals(intent.getComponent().getClassName())) {
                Integer signinRequiredNotificationId = getSigninRequiredNotificationId(account);
                intent.addCategory(String.valueOf(signinRequiredNotificationId));
                String titleFormat = frameworkString("notification_title", APK_NOTIFICATION_TITLE);
                String title = titleFormat != null ? String.format(titleFormat, account.name) : account.name;
                Notification notification = buildNotification(title, charSequence, PendingIntent.getActivity(this.mContext, 0, intent, PendingIntent.FLAG_CANCEL_CURRENT));
                installNotification(signinRequiredNotificationId.intValue(), notification);
            } else {
                createNoCredentialsPermissionNotification(account, intent);
            }
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    private long getAccountIdLocked(SQLiteDatabase sQLiteDatabase, Account account) {
        Cursor cursorQuery = sQLiteDatabase.query(TABLE_ACCOUNTS, new String[]{"_id"}, "name=? AND type=?", new String[]{account.name, account.type}, null, null, null);
        try {
            if (cursorQuery.moveToNext()) {
                return cursorQuery.getLong(0);
            }
            return -1L;
        } finally {
            cursorQuery.close();
        }
    }

    
    public e getAuthenticatorInfo(String str) {
        e eVar;
        c cVar = this.mAuthenticatorCache;
        AuthenticatorDescription authenticatorDescriptionNewKey = AuthenticatorDescription.newKey(str);
        b bVar = (b) cVar;
        synchronized (bVar.g) {
            try {
                HashMap map = bVar.j;
                eVar = map != null ? (e) map.get(authenticatorDescriptionNewKey) : null;
                if (eVar == null && (authenticatorDescriptionNewKey instanceof AuthenticatorDescription) && "com.google".equals(authenticatorDescriptionNewKey.type)) {
                    eVar = new e(new AuthenticatorDescription("com.google", "com.google.android.gms", 0, 0, 0, 0, true), new ComponentName("com.google.android.gms", "com.google.android.gms.auth.account.authenticator.GoogleAccountAuthenticatorService"), 0);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return (eVar == null && "com.google".equals(str)) ? new e(new AuthenticatorDescription("com.google", "com.google.android.gms", 0, 0, 0, 0, true), new ComponentName("com.google.android.gms", "com.google.android.gms.auth.account.authenticator.GoogleAccountAuthenticatorService"), 10001) : eVar;
    }

    private Integer getCredentialPermissionNotificationId(Account account, String str, int i) {
        Integer numValueOf;
        synchronized (this.mCredentialsPermissionNotificationIds) {
            try {
                Pair<Pair<Account, String>, Integer> pair = new Pair<>(new Pair(account, str), Integer.valueOf(i));
                numValueOf = this.mCredentialsPermissionNotificationIds.get(pair);
                if (numValueOf == null) {
                    numValueOf = Integer.valueOf(this.mNotificationIds.incrementAndGet());
                    this.mCredentialsPermissionNotificationIds.put(pair, numValueOf);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return numValueOf;
    }

    
    public static String getDatabaseName(Context context) {
        File dir = context.getDir(TABLE_ACCOUNTS, 0);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, DATABASE_NAME).getPath();
    }

    private long getExtrasIdLocked(SQLiteDatabase sQLiteDatabase, long j, String str) {
        Cursor cursorQuery = sQLiteDatabase.query(TABLE_EXTRAS, new String[]{"_id"}, "accounts_id=" + j + " AND key=?", new String[]{str}, null, null, null);
        try {
            if (cursorQuery.moveToNext()) {
                return cursorQuery.getLong(0);
            }
            return -1L;
        } finally {
            cursorQuery.close();
        }
    }

    
    public Integer getSigninRequiredNotificationId(Account account) {
        Integer numValueOf;
        synchronized (this.mSigninRequiredNotificationIds) {
            try {
                numValueOf = this.mSigninRequiredNotificationIds.get(account);
                if (numValueOf == null) {
                    numValueOf = Integer.valueOf(this.mNotificationIds.incrementAndGet());
                    this.mSigninRequiredNotificationIds.put(account, numValueOf);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return numValueOf;
    }

    public static VAccountManagerService getSingleton() {
        return sThis.get();
    }

    private boolean hasAuthenticatorUid(String str, int i) {
        Collection<e> collectionUnmodifiableCollection;
        f fVar = (f) this.mAuthenticatorCache;
        synchronized (fVar.g) {
            collectionUnmodifiableCollection = Collections.unmodifiableCollection(fVar.j.values());
        }
        for (e eVar : collectionUnmodifiableCollection) {
            if (((AuthenticatorDescription) eVar.a).type.equals(str)) {
                int i2 = eVar.c;
                return i2 == i || this.mPackageManager.checkSignatures(i2, i) == 0;
            }
        }
        return false;
    }

    private boolean hasExplicitlyGrantedPermission(Account account, String str) {
        return true;
    }

    private boolean inSystemImage(int i) {
        return true;
    }

    private void insertAccountIntoCacheLocked(Account account) {
        Account[] accountArr = this.mAccountCache.get(account.type);
        int length = accountArr != null ? accountArr.length : 0;
        Account[] accountArr2 = new Account[length + 1];
        if (accountArr != null) {
            System.arraycopy(accountArr, 0, accountArr2, 0, length);
        }
        accountArr2[length] = account;
        this.mAccountCache.put(account.type, accountArr2);
    }

    private long insertExtraLocked(SQLiteDatabase sQLiteDatabase, long j, String str, String str2) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("key", str);
        contentValues.put("accounts_id", Long.valueOf(j));
        contentValues.put("value", str2);
        return sQLiteDatabase.insert(TABLE_EXTRAS, "key", contentValues);
    }

    private void invalidateAuthTokenLocked(SQLiteDatabase sQLiteDatabase, String str, String str2) {
        if (str2 == null || str == null) {
            return;
        }
        Cursor cursorRawQuery = sQLiteDatabase.rawQuery("SELECT authtokens._id, accounts.name, authtokens.type FROM accounts JOIN authtokens ON accounts._id = accounts_id WHERE authtoken = ? AND accounts.type = ?", new String[]{str2, str});
        while (cursorRawQuery.moveToNext()) {
            try {
                long j = cursorRawQuery.getLong(0);
                String string = cursorRawQuery.getString(1);
                String string2 = cursorRawQuery.getString(2);
                sQLiteDatabase.delete(TABLE_AUTHTOKENS, "_id=" + j, null);
                writeAuthTokenIntoCacheLocked(sQLiteDatabase, new Account(string, str), string2, null);
            } catch (Throwable th) {
                cursorRawQuery.close();
                throw th;
            }
        }
        cursorRawQuery.close();
    }

    
    public Intent newGrantCredentialsPermissionIntent(Account account, int i, AccountAuthenticatorResponse accountAuthenticatorResponse, String str, String str2) {
        Intent intent = new Intent(this.mContext, (Class<?>) GrantCredentialsPermissionActivity.class);
        intent.setFlags(268435456);
        intent.addCategory(String.valueOf(getCredentialPermissionNotificationId(account, str, i)));
        intent.putExtra("account", account);
        intent.putExtra("authTokenType", str);
        intent.putExtra("response", accountAuthenticatorResponse);
        intent.putExtra(GRANTS_GRANTEE_UID, i);
        return intent;
    }

    private void onResult(IAccountManagerResponse iAccountManagerResponse, Bundle bundle) {
        try {
            iAccountManagerResponse.onResult(bundle);
        } catch (RemoteException unused) {
        }
    }

    private boolean permissionIsGranted(Account account, String str, int i) {
        return true;
    }

    
    public void purgeOldGrants() {
        synchronized (this.mCacheLock) {
            try {
                SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
                Cursor cursorQuery = writableDatabase.query(TABLE_GRANTS, new String[]{GRANTS_GRANTEE_UID}, null, null, GRANTS_GRANTEE_UID, null, null);
                while (cursorQuery.moveToNext()) {
                    try {
                        int i = cursorQuery.getInt(0);
                        if (this.mPackageManager.getPackagesForUid(i) == null) {
                            writableDatabase.delete(TABLE_GRANTS, "uid=?", new String[]{Integer.toString(i)});
                        }
                    } catch (Throwable th) {
                        cursorQuery.close();
                        throw th;
                    }
                }
                cursorQuery.close();
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    private String readPasswordInternal(Account account) {
        if (account == null) {
            return null;
        }
        synchronized (this.mCacheLock) {
            try {
                Cursor cursorQuery = this.mOpenHelper.getReadableDatabase().query(TABLE_ACCOUNTS, new String[]{ACCOUNTS_PASSWORD}, "name=? AND type=?", new String[]{account.name, account.type}, null, null, null);
                try {
                    if (!cursorQuery.moveToNext()) {
                        cursorQuery.close();
                        return null;
                    }
                    String string = cursorQuery.getString(0);
                    cursorQuery.close();
                    return string;
                } catch (Throwable th) {
                    cursorQuery.close();
                    throw th;
                }
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    private void removeAccountFromCacheLocked(Account account) {
        Account[] accountArr = this.mAccountCache.get(account.type);
        if (accountArr != null) {
            ArrayList arrayList = new ArrayList();
            for (Account account2 : accountArr) {
                if (!account2.equals(account)) {
                    arrayList.add(account2);
                }
            }
            if (arrayList.isEmpty()) {
                this.mAccountCache.remove(account.type);
            } else {
                this.mAccountCache.put(account.type, (Account[]) arrayList.toArray(new Account[arrayList.size()]));
            }
        }
        this.mUserDataCache.remove(account);
        this.mAuthTokenCache.remove(account);
    }

    private void restartPlayStoreProcess() {
        try {
            com.virtualapppubg.internal.u2.c cVar = com.virtualapppubg.internal.u2.c.c;
            cVar.getClass();
            cVar.h().killAppByPkg("com.android.vending");
        } catch (Throwable unused) {
        }
        this.mMessageHandler.postDelayed(new j(11, this), 400L);
    }

    
    public boolean saveAuthTokenToDatabase(Account account, String str, String str2) {
        if (account == null || str == null) {
            return false;
        }
        cancelNotification(getSigninRequiredNotificationId(account).intValue());
        synchronized (this.mCacheLock) {
            SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
            writableDatabase.beginTransaction();
            try {
                long accountIdLocked = getAccountIdLocked(writableDatabase, account);
                if (accountIdLocked < 0) {
                    writableDatabase.endTransaction();
                    return false;
                }
                writableDatabase.delete(TABLE_AUTHTOKENS, "accounts_id=" + accountIdLocked + " AND type=?", new String[]{str});
                ContentValues contentValues = new ContentValues();
                contentValues.put("accounts_id", Long.valueOf(accountIdLocked));
                contentValues.put("type", str);
                contentValues.put(AUTHTOKENS_AUTHTOKEN, str2);
                if (writableDatabase.insert(TABLE_AUTHTOKENS, AUTHTOKENS_AUTHTOKEN, contentValues) < 0) {
                    writableDatabase.endTransaction();
                    return false;
                }
                writableDatabase.setTransactionSuccessful();
                writeAuthTokenIntoCacheLocked(writableDatabase, account, str, str2);
                writableDatabase.endTransaction();
                return true;
            } catch (Throwable th) {
                writableDatabase.endTransaction();
                throw th;
            }
        }
    }

    private static boolean scanArgs(String[] strArr, String str) {
        if (strArr != null) {
            for (String str2 : strArr) {
                if (str.equals(str2)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void sendAccountsChangedBroadcast() {
        try {
            this.mContext.sendBroadcast(ACCOUNTS_CHANGED_INTENT);
        } catch (Throwable unused) {
        }
    }

    private void setMetaValue(String str, String str2) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("key", str);
        contentValues.put("value", str2);
        synchronized (this.mCacheLock) {
            this.mOpenHelper.getWritableDatabase().replace(TABLE_META, "key", contentValues);
        }
    }

    private void setPasswordInternal(Account account, String str) {
        if (account == null) {
            return;
        }
        synchronized (this.mCacheLock) {
            try {
                SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
                writableDatabase.beginTransaction();
                try {
                    ContentValues contentValues = new ContentValues();
                    contentValues.put(ACCOUNTS_PASSWORD, str);
                    long accountIdLocked = getAccountIdLocked(writableDatabase, account);
                    if (accountIdLocked >= 0) {
                        String[] strArr = {String.valueOf(accountIdLocked)};
                        writableDatabase.update(TABLE_ACCOUNTS, contentValues, "_id=?", strArr);
                        writableDatabase.delete(TABLE_AUTHTOKENS, "accounts_id=?", strArr);
                        this.mAuthTokenCache.remove(account);
                        writableDatabase.setTransactionSuccessful();
                    }
                    writableDatabase.endTransaction();
                    sendAccountsChangedBroadcast();
                } catch (Throwable th) {
                    writableDatabase.endTransaction();
                    throw th;
                }
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    private void setUserdataInternal(Account account, String str, String str2) {
        if (account == null || str == null) {
            return;
        }
        synchronized (this.mCacheLock) {
            SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
            writableDatabase.beginTransaction();
            try {
                long accountIdLocked = getAccountIdLocked(writableDatabase, account);
                if (accountIdLocked < 0) {
                    writableDatabase.endTransaction();
                    return;
                }
                long extrasIdLocked = getExtrasIdLocked(writableDatabase, accountIdLocked, str);
                if (extrasIdLocked >= 0) {
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("value", str2);
                    if (1 != writableDatabase.update(TABLE_EXTRAS, contentValues, "_id=" + extrasIdLocked, null)) {
                        writableDatabase.endTransaction();
                        return;
                    }
                } else if (insertExtraLocked(writableDatabase, accountIdLocked, str, str2) < 0) {
                    writableDatabase.endTransaction();
                    return;
                }
                writeUserDataIntoCacheLocked(writableDatabase, account, str, str2);
                writableDatabase.setTransactionSuccessful();
                writableDatabase.endTransaction();
            } catch (Throwable th) {
                writableDatabase.endTransaction();
                throw th;
            }
        }
    }

    private static final String stringArrayToString(String[] strArr) {
        if (strArr != null) {
            return "[" + TextUtils.join(",", strArr) + "]";
        }
        return null;
    }

    public static void systemReady(Context context) {
        new VAccountManagerService(context);
    }

    /** Drops accounts whose type has no authenticator any more and rebuilds the account cache. */
    private void validateAccountsAndPopulateCache() {
        synchronized (this.mCacheLock) {
            SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
            boolean accountDeleted = false;
            Cursor cursorQuery = writableDatabase.query(TABLE_ACCOUNTS, new String[]{"_id", "type", ACCOUNTS_NAME}, null, null, null, null, null);
            try {
                this.mAccountCache.clear();
                HashMap<String, ArrayList<String>> accountNamesByType = new HashMap<>();
                while (cursorQuery.moveToNext()) {
                    long accountId = cursorQuery.getLong(0);
                    String accountType = cursorQuery.getString(1);
                    String accountName = cursorQuery.getString(2);
                    if (getAuthenticatorInfo(accountType) == null) {
                        writableDatabase.delete(TABLE_ACCOUNTS, "_id=" + accountId, null);
                        accountDeleted = true;
                        Account account = new Account(accountName, accountType);
                        this.mUserDataCache.remove(account);
                        this.mAuthTokenCache.remove(account);
                    } else {
                        ArrayList<String> accountNames = accountNamesByType.get(accountType);
                        if (accountNames == null) {
                            accountNames = new ArrayList<>();
                            accountNamesByType.put(accountType, accountNames);
                        }
                        accountNames.add(accountName);
                    }
                }
                for (Map.Entry<String, ArrayList<String>> entry : accountNamesByType.entrySet()) {
                    String accountType2 = entry.getKey();
                    ArrayList<String> accountNames2 = entry.getValue();
                    Account[] accountArr = new Account[accountNames2.size()];
                    int i = 0;
                    for (String accountName2 : accountNames2) {
                        accountArr[i] = new Account(accountName2, accountType2);
                        i++;
                    }
                    this.mAccountCache.put(accountType2, accountArr);
                }
            } finally {
                cursorQuery.close();
                if (accountDeleted) {
                    sendAccountsChangedBroadcast();
                }
            }
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public boolean addAccount(Account account, String str, Bundle bundle) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        checkAuthenticateAccountsPermission(account);
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            return addAccountInternal(account, str, bundle);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void addAcount(IAccountManagerResponse iAccountManagerResponse, String str, String str2, String[] strArr, boolean z, Bundle bundle) {
        Bundle bundle2 = bundle;
        Log.e("VIRTUALAPPPUBG_ACC", "VAccountManagerService.addAcount: type=" + str + " authTokenType=" + str2 + " features=" + Arrays.toString(strArr) + " options=" + bundle2);
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("accountType is null");
        }
        checkManageAccountsPermission();
        if (bundle2 == null) {
            bundle2 = new Bundle();
        }
        Bundle bundle3 = bundle2;
        if (bundle3.containsKey("callerUid")) {
            bundle3.remove("callerUid");
        }
        if (bundle3.containsKey("callerPid")) {
            bundle3.remove("callerPid");
        }
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            new com.virtualapppubg.internal.c3.j(this, iAccountManagerResponse, str, z, str2, strArr, bundle3, str).a();
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    public void cancelNotification(int i) {
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            ((NotificationManager) this.mContext.getSystemService("notification")).cancel(i);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void clearPassword(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        checkManageAccountsPermission();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            setPasswordInternal(account, null);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void confirmCredentials(IAccountManagerResponse iAccountManagerResponse, Account account, Bundle bundle, boolean z) {
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        checkManageAccountsPermission();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            new k(this, iAccountManagerResponse, account.type, z, account, bundle).a();
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // android.os.Binder
    public void dump(FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        if (this.mContext.checkCallingOrSelfPermission("android.permission.DUMP") != 0) {
            printWriter.println("Permission Denial: can't dump AccountsManager from from pid=" + Binder.getCallingPid() + ", uid=" + Binder.getCallingUid() + " without permission android.permission.DUMP");
            return;
        }
        synchronized (this.mCacheLock) {
            try {
                SQLiteDatabase readableDatabase = this.mOpenHelper.getReadableDatabase();
                if (scanArgs(strArr, "--checkin") || scanArgs(strArr, "-c")) {
                    Cursor cursorQuery = readableDatabase.query(TABLE_ACCOUNTS, ACCOUNT_TYPE_COUNT_PROJECTION, null, null, "type", null, null);
                    while (cursorQuery.moveToNext()) {
                        try {
                            printWriter.println(cursorQuery.getString(0) + "," + cursorQuery.getString(1));
                        } catch (Throwable th) {
                            if (cursorQuery != null) {
                                cursorQuery.close();
                            }
                            throw th;
                        }
                    }
                    cursorQuery.close();
                } else {
                    Account[] accountsFromCacheLocked = getAccountsFromCacheLocked(null);
                    printWriter.println("Accounts: " + accountsFromCacheLocked.length);
                    for (Account account : accountsFromCacheLocked) {
                        printWriter.println("  " + account);
                    }
                    printWriter.println();
                    synchronized (this.mSessions) {
                        try {
                            long jElapsedRealtime = SystemClock.elapsedRealtime();
                            printWriter.println("Active Sessions: " + this.mSessions.size());
                            Iterator<a> it = this.mSessions.values().iterator();
                            while (it.hasNext()) {
                                printWriter.println("  " + it.next().f(jElapsedRealtime));
                            }
                        } catch (Throwable th2) {
                            throw th2;
                        }
                    }
                    printWriter.println();
                    ((f) this.mAuthenticatorCache).a(printWriter);
                }
            } catch (Throwable th3) {
                throw th3;
            }
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void editProperties(IAccountManagerResponse iAccountManagerResponse, String str, boolean z) {
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("accountType is null");
        }
        checkManageAccountsPermission();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            new m(this, iAccountManagerResponse, str, z, str).a();
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    public String getAccountLabel(String str) {
        if ("com.google".equals(str)) {
            return "Google";
        }
        e authenticatorInfo = getAuthenticatorInfo(str);
        if (authenticatorInfo == null) {
            return str;
        }
        try {
            Object obj = authenticatorInfo.a;
            return this.mContext.createPackageContext(((AuthenticatorDescription) obj).packageName, 0).getString(((AuthenticatorDescription) obj).labelId);
        } catch (PackageManager.NameNotFoundException | Resources.NotFoundException unused) {
            return str;
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public Account[] getAccounts(String str) {
        Account[] accountsFromCacheLocked;
        checkReadAccountsPermission();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            synchronized (this.mCacheLock) {
                accountsFromCacheLocked = getAccountsFromCacheLocked(str);
            }
            Binder.restoreCallingIdentity(jClearCallingIdentity);
            return accountsFromCacheLocked;
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
            throw th;
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void getAccountsByFeatures(IAccountManagerResponse iAccountManagerResponse, String str, String[] strArr) {
        Account[] accountsFromCacheLocked;
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("accountType is null");
        }
        checkReadAccountsPermission();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        if (strArr != null) {
            try {
                if (strArr.length != 0 && !"com.google".equals(str)) {
                    new o(this, iAccountManagerResponse, str, strArr).a();
                    Binder.restoreCallingIdentity(jClearCallingIdentity);
                    return;
                }
            } catch (Throwable th) {
                Binder.restoreCallingIdentity(jClearCallingIdentity);
                throw th;
            }
        }
        synchronized (this.mCacheLock) {
            accountsFromCacheLocked = getAccountsFromCacheLocked(str);
        }
        Bundle bundle = new Bundle();
        bundle.putParcelableArray(TABLE_ACCOUNTS, accountsFromCacheLocked);
        onResult(iAccountManagerResponse, bundle);
        Binder.restoreCallingIdentity(jClearCallingIdentity);
    }

    public Account[] getAccountsFromCacheLocked(String str) {
        if (str != null) {
            Account[] accountArr = this.mAccountCache.get(str);
            return accountArr == null ? EMPTY_ACCOUNT_ARRAY : (Account[]) Arrays.copyOf(accountArr, accountArr.length);
        }
        Iterator<Account[]> it = this.mAccountCache.values().iterator();
        int length = 0;
        while (it.hasNext()) {
            length += it.next().length;
        }
        if (length == 0) {
            return EMPTY_ACCOUNT_ARRAY;
        }
        Account[] accountArr2 = new Account[length];
        int length2 = 0;
        for (Account[] accountArr3 : this.mAccountCache.values()) {
            System.arraycopy(accountArr3, 0, accountArr2, length2, accountArr3.length);
            length2 += accountArr3.length;
        }
        return accountArr2;
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void getAuthToken(IAccountManagerResponse iAccountManagerResponse, Account account, String str, boolean z, boolean z2, Bundle bundle) {
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("authTokenType is null");
        }
        checkBinderPermission("android.permission.USE_CREDENTIALS");
        e authenticatorInfo = getAuthenticatorInfo(account.type);
        boolean z3 = authenticatorInfo != null && ((AuthenticatorDescription) authenticatorInfo.a).customTokens;
        boolean z4 = z3 || permissionIsGranted(account, str, Binder.getCallingUid());
        Bundle bundle2 = bundle == null ? new Bundle() : bundle;
        if (bundle2.containsKey("callerUid")) {
            bundle2.remove("callerUid");
        }
        if (bundle2.containsKey("callerPid")) {
            bundle2.remove("callerPid");
        }
        if (z) {
            bundle2.putBoolean("notifyOnAuthFailure", true);
        }
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            if (!z3 && z4) {
                String authTokenInternal = readAuthTokenInternal(account, str);
                if (authTokenInternal != null) {
                    Bundle bundle3 = new Bundle();
                    bundle3.putString(AUTHTOKENS_AUTHTOKEN, authTokenInternal);
                    bundle3.putString("authAccount", account.name);
                    bundle3.putString("accountType", account.type);
                    onResult(iAccountManagerResponse, bundle3);
                    return;
                }
            }
            new i(this, iAccountManagerResponse, account.type, z2, account, str, bundle2, z, z4, z3).a();
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void getAuthTokenLabel(IAccountManagerResponse iAccountManagerResponse, String str, String str2) {
        if (str == null) {
            throw new IllegalArgumentException("accountType is null");
        }
        if (str2 == null) {
            throw new IllegalArgumentException("authTokenType is null");
        }
        Binder.clearCallingIdentity();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            new com.virtualapppubg.internal.c3.h(this, iAccountManagerResponse, str, str, str2).a();
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public AuthenticatorDescription[] getAuthenticatorTypes() {
        Collection<e> collectionUnmodifiableCollection;
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            f fVar = (f) this.mAuthenticatorCache;
            synchronized (fVar.g) {
                collectionUnmodifiableCollection = Collections.unmodifiableCollection(fVar.j.values());
            }
            ArrayList arrayList = new ArrayList();
            boolean z = false;
            for (e eVar : collectionUnmodifiableCollection) {
                arrayList.add((AuthenticatorDescription) eVar.a);
                if ("com.google".equals(((AuthenticatorDescription) eVar.a).type)) {
                    z = true;
                }
            }
            if (!z) {
                arrayList.add(new AuthenticatorDescription("com.google", "com.google.android.gms", 0, 0, 0, 0, true));
            }
            AuthenticatorDescription[] authenticatorDescriptionArr = (AuthenticatorDescription[]) arrayList.toArray(new AuthenticatorDescription[arrayList.size()]);
            Binder.restoreCallingIdentity(jClearCallingIdentity);
            return authenticatorDescriptionArr;
        } catch (Throwable th) {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
            throw th;
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public String getPassword(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        checkAuthenticateAccountsPermission(account);
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            return readPasswordInternal(account);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public String getUserData(Account account, String str) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("key is null");
        }
        checkAuthenticateAccountsPermission(account);
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            return readUserDataInternal(account, str);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    public void grantAppPermission(Account account, String str, int i) {
        if (account == null || str == null) {
            return;
        }
        synchronized (this.mCacheLock) {
            try {
                SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
                writableDatabase.beginTransaction();
                try {
                    long accountIdLocked = getAccountIdLocked(writableDatabase, account);
                    if (accountIdLocked >= 0) {
                        ContentValues contentValues = new ContentValues();
                        contentValues.put("accounts_id", Long.valueOf(accountIdLocked));
                        contentValues.put(GRANTS_AUTH_TOKEN_TYPE, str);
                        contentValues.put(GRANTS_GRANTEE_UID, Integer.valueOf(i));
                        writableDatabase.insert(TABLE_GRANTS, "accounts_id", contentValues);
                        writableDatabase.setTransactionSuccessful();
                    }
                    writableDatabase.endTransaction();
                    cancelNotification(getCredentialPermissionNotificationId(account, str, i).intValue());
                } catch (Throwable th) {
                    writableDatabase.endTransaction();
                    throw th;
                }
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void hasFeatures(IAccountManagerResponse iAccountManagerResponse, Account account, String[] strArr) {
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        if (strArr == null) {
            throw new IllegalArgumentException("features is null");
        }
        checkReadAccountsPermission();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            if (!"com.google".equals(account.type)) {
                new r(this, iAccountManagerResponse, account, strArr).a();
                return;
            }
            Bundle bundle = new Bundle();
            bundle.putBoolean("booleanResult", true);
            onResult(iAccountManagerResponse, bundle);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    public void installNotification(int i, Notification notification) {
        ((NotificationManager) this.mContext.getSystemService("notification")).notify(i, notification);
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void invalidateAuthToken(String str, String str2) {
        if (str == null) {
            throw new IllegalArgumentException("accountType is null");
        }
        if (str2 == null) {
            throw new IllegalArgumentException("authToken is null");
        }
        checkManageAccountsOrUseCredentialsPermissions();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            synchronized (this.mCacheLock) {
                SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
                writableDatabase.beginTransaction();
                try {
                    invalidateAuthTokenLocked(writableDatabase, str, str2);
                    writableDatabase.setTransactionSuccessful();
                    writableDatabase.endTransaction();
                } catch (Throwable th) {
                    writableDatabase.endTransaction();
                    throw th;
                }
            }
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        } catch (Throwable th2) {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
            throw th2;
        }
    }

    public IBinder onBind(Intent intent) {
        return asBinder();
    }

    @Override // com.virtualapppubg.internal.c3.g
    public void onServiceChanged(Object obj, boolean z) {
        validateAccountsAndPopulateCache();
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public String peekAuthToken(Account account, String str) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("authTokenType is null");
        }
        checkAuthenticateAccountsPermission(account);
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            return readAuthTokenInternal(account, str);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    /**
     * Returns the cached/stored token. The APK additionally fabricated tokens here (a forged
     * "audience:" ID token, a fake "4/0A..._virtualapppubg_auth_code" server auth code and a token of a
     * different oauth2 scope); those branches are not reproduced, so such requests go to the real
     * authenticator. A cached "audience:" token is only reused if it is a JWT, as in the APK.
     */
    public String readAuthTokenInternal(Account account, String str) {
        synchronized (this.mCacheLock) {
            HashMap<String, String> authTokensForAccountFromDatabaseLocked = this.mAuthTokenCache.get(account);
            if (authTokensForAccountFromDatabaseLocked == null) {
                authTokensForAccountFromDatabaseLocked = readAuthTokensForAccountFromDatabaseLocked(this.mOpenHelper.getReadableDatabase(), account);
                this.mAuthTokenCache.put(account, authTokensForAccountFromDatabaseLocked);
            }
            String str3 = authTokensForAccountFromDatabaseLocked.get(str);
            if (str3 != null && (str == null || !str.contains("audience:") || str3.startsWith("eyJ"))) {
                return str3;
            }
            return null;
        }
    }

    public HashMap<String, String> readAuthTokensForAccountFromDatabaseLocked(SQLiteDatabase sQLiteDatabase, Account account) {
        HashMap<String, String> map = new HashMap<>();
        Cursor cursorQuery = sQLiteDatabase.query(TABLE_AUTHTOKENS, COLUMNS_AUTHTOKENS_TYPE_AND_AUTHTOKEN, "accounts_id=(select _id FROM accounts WHERE name=? AND type=?)", new String[]{account.name, account.type}, null, null, null);
        while (cursorQuery.moveToNext()) {
            try {
                map.put(cursorQuery.getString(0), cursorQuery.getString(1));
            } catch (Throwable th) {
                cursorQuery.close();
                throw th;
            }
        }
        cursorQuery.close();
        return map;
    }

    public HashMap<String, String> readUserDataForAccountFromDatabaseLocked(SQLiteDatabase sQLiteDatabase, Account account) {
        HashMap<String, String> map = new HashMap<>();
        Cursor cursorQuery = sQLiteDatabase.query(TABLE_EXTRAS, COLUMNS_EXTRAS_KEY_AND_VALUE, "accounts_id=(select _id FROM accounts WHERE name=? AND type=?)", new String[]{account.name, account.type}, null, null, null);
        while (cursorQuery.moveToNext()) {
            try {
                map.put(cursorQuery.getString(0), cursorQuery.getString(1));
            } catch (Throwable th) {
                cursorQuery.close();
                throw th;
            }
        }
        cursorQuery.close();
        return map;
    }

    /**
     * Returns stored user data. The APK invented values for Google accounts (a fake GoogleUserId,
     * granted "SCOPES:"/"perm" flags and far-future "EXP:" expiries); that spoofing is not
     * reproduced.
     */
    public String readUserDataInternal(Account account, String str) {
        synchronized (this.mCacheLock) {
            HashMap<String, String> userDataForAccountFromDatabaseLocked = this.mUserDataCache.get(account);
            if (userDataForAccountFromDatabaseLocked == null) {
                userDataForAccountFromDatabaseLocked = readUserDataForAccountFromDatabaseLocked(this.mOpenHelper.getReadableDatabase(), account);
                this.mUserDataCache.put(account, userDataForAccountFromDatabaseLocked);
            }
            return userDataForAccountFromDatabaseLocked.get(str);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void removeAccount(IAccountManagerResponse iAccountManagerResponse, Account account) {
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        checkManageAccountsPermission();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        cancelNotification(getSigninRequiredNotificationId(account).intValue());
        synchronized (this.mCredentialsPermissionNotificationIds) {
            try {
                for (Pair<Pair<Account, String>, Integer> pair : this.mCredentialsPermissionNotificationIds.keySet()) {
                    if (account.equals(((Pair) pair.first).first)) {
                        cancelNotification(this.mCredentialsPermissionNotificationIds.get(pair).intValue());
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        try {
            new q(this, iAccountManagerResponse, account).a();
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    public void removeAccountInternal(Account account) {
        synchronized (this.mCacheLock) {
            this.mOpenHelper.getWritableDatabase().delete(TABLE_ACCOUNTS, "name=? AND type=?", new String[]{account.name, account.type});
            removeAccountFromCacheLocked(account);
            sendAccountsChangedBroadcast();
        }
    }

    public void revokeAppPermission(Account account, String str, int i) {
        if (account == null || str == null) {
            return;
        }
        synchronized (this.mCacheLock) {
            try {
                SQLiteDatabase writableDatabase = this.mOpenHelper.getWritableDatabase();
                writableDatabase.beginTransaction();
                try {
                    long accountIdLocked = getAccountIdLocked(writableDatabase, account);
                    if (accountIdLocked >= 0) {
                        writableDatabase.delete(TABLE_GRANTS, "accounts_id=? AND auth_token_type=? AND uid=?", new String[]{String.valueOf(accountIdLocked), str, String.valueOf(i)});
                        writableDatabase.setTransactionSuccessful();
                    }
                    writableDatabase.endTransaction();
                    cancelNotification(getCredentialPermissionNotificationId(account, str, i).intValue());
                } catch (Throwable th) {
                    writableDatabase.endTransaction();
                    throw th;
                }
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void setAuthToken(Account account, String str, String str2) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("authTokenType is null");
        }
        checkAuthenticateAccountsPermission(account);
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            saveAuthTokenToDatabase(account, str, str2);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void setPassword(Account account, String str) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        checkAuthenticateAccountsPermission(account);
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            setPasswordInternal(account, str);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void setUserData(Account account, String str, String str2) {
        if (str == null) {
            throw new IllegalArgumentException("key is null");
        }
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        checkAuthenticateAccountsPermission(account);
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            setUserdataInternal(account, str, str2);
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    @Override // com.virtualapppubg.service.IAccountManager
    public void updateCredentials(IAccountManagerResponse iAccountManagerResponse, Account account, String str, boolean z, Bundle bundle) {
        if (iAccountManagerResponse == null) {
            throw new IllegalArgumentException("response is null");
        }
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        }
        if (str == null) {
            throw new IllegalArgumentException("authTokenType is null");
        }
        checkManageAccountsPermission();
        long jClearCallingIdentity = Binder.clearCallingIdentity();
        try {
            new l(this, iAccountManagerResponse, account.type, z, account, str, bundle).a();
        } finally {
            Binder.restoreCallingIdentity(jClearCallingIdentity);
        }
    }

    public void writeAuthTokenIntoCacheLocked(SQLiteDatabase sQLiteDatabase, Account account, String str, String str2) {
        HashMap<String, String> authTokensForAccountFromDatabaseLocked = this.mAuthTokenCache.get(account);
        if (authTokensForAccountFromDatabaseLocked == null) {
            authTokensForAccountFromDatabaseLocked = readAuthTokensForAccountFromDatabaseLocked(sQLiteDatabase, account);
            this.mAuthTokenCache.put(account, authTokensForAccountFromDatabaseLocked);
        }
        if (str2 == null) {
            authTokensForAccountFromDatabaseLocked.remove(str);
        } else {
            authTokensForAccountFromDatabaseLocked.put(str, str2);
        }
    }

    public void writeUserDataIntoCacheLocked(SQLiteDatabase sQLiteDatabase, Account account, String str, String str2) {
        HashMap<String, String> userDataForAccountFromDatabaseLocked = this.mUserDataCache.get(account);
        if (userDataForAccountFromDatabaseLocked == null) {
            userDataForAccountFromDatabaseLocked = readUserDataForAccountFromDatabaseLocked(sQLiteDatabase, account);
            this.mUserDataCache.put(account, userDataForAccountFromDatabaseLocked);
        }
        if (str2 == null) {
            userDataForAccountFromDatabaseLocked.remove(str);
        } else {
            userDataForAccountFromDatabaseLocked.put(str, str2);
        }
    }

    public VAccountManagerService(Context context, PackageManager packageManager, b bVar) {
        this.mSessions = new LinkedHashMap<>();
        this.mNotificationIds = new AtomicInteger(1);
        this.mCredentialsPermissionNotificationIds = new HashMap<>();
        this.mSigninRequiredNotificationIds = new HashMap<>();
        Object obj = new Object();
        this.mCacheLock = obj;
        this.mAccountCache = new HashMap<>();
        this.mUserDataCache = new HashMap<>();
        this.mAuthTokenCache = new HashMap<>();
        this.mContext = context;
        this.mPackageManager = packageManager;
        synchronized (obj) {
            this.mOpenHelper = new n(context, getDatabaseName(this.mContext), null, DATABASE_VERSION);
        }
        HandlerThread handlerThread = new HandlerThread(TAG);
        this.mMessageThread = handlerThread;
        handlerThread.start();
        this.mMessageHandler = new p(this.mMessageThread.getLooper());
        this.mAuthenticatorCache = bVar;
        b bVar2 = bVar;
        bVar2.getClass();
        Handler handler = new Handler(bVar2.a.getMainLooper());
        synchronized (bVar2) {
            bVar2.m = handler;
            bVar2.l = this;
        }
        sThis.set(this);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.PACKAGE_REMOVED");
        intentFilter.addDataScheme("package");
        context.registerReceiver(new b0(2, this), intentFilter);
        purgeOldGrants();
        validateAccountsAndPopulateCache();
    }
}
