package com.virtualapppubg.internal.w2;

import android.content.Context;
import android.content.ContextWrapper;

/** Real name: AccountPermissionGranting ContextWrapper. */

public final class f extends ContextWrapper {
    public f(Context context) {
        super(context);
    }

    public static boolean a(String str) {
        return "android.permission.ACCOUNT_MANAGER".equals(str) || "android.permission.AUTHENTICATE_ACCOUNTS".equals(str) || "android.permission.MANAGE_ACCOUNTS".equals(str) || "android.permission.GET_ACCOUNTS".equals(str) || "android.permission.USE_CREDENTIALS".equals(str) || "android.permission.READ_GSERVICES".equals(str) || "com.google.android.providers.gsf.permission.READ_GSERVICES".equals(str) || "android.permission.QUERY_ADVANCED_PROTECTION_MODE".equals(str) || "android.permission.PACKAGE_VERIFICATION_AGENT".equals(str) || "android.permission.MANAGE_HARMFUL_APP_WARNINGS".equals(str) || "android.permission.BACKUP".equals(str) || "android.permission.CONFIRM_FULL_BACKUP".equals(str) || "android.permission.BACKUP_DATA".equals(str);
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public final int checkCallingOrSelfPermission(String str) {
        if (a(str)) {
            return 0;
        }
        return super.checkCallingOrSelfPermission(str);
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public final int checkCallingPermission(String str) {
        if (a(str)) {
            return 0;
        }
        return super.checkCallingPermission(str);
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public final int checkPermission(String str, int i, int i2) {
        if (a(str)) {
            return 0;
        }
        return super.checkPermission(str, i, i2);
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public final int checkSelfPermission(String str) {
        if (a(str)) {
            return 0;
        }
        return super.checkSelfPermission(str);
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public final void enforceCallingOrSelfPermission(String str, String str2) {
        if (a(str)) {
            return;
        }
        super.enforceCallingOrSelfPermission(str, str2);
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public final void enforceCallingPermission(String str, String str2) {
        if (a(str)) {
            return;
        }
        super.enforceCallingPermission(str, str2);
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public final void enforcePermission(String str, int i, int i2, String str2) {
        if (a(str)) {
            return;
        }
        super.enforcePermission(str, i, i2, str2);
    }
}
