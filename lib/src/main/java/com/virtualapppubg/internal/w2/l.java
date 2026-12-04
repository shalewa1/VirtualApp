package com.virtualapppubg.internal.w2;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

/** Real name: SafePrefs ContextWrapper. */

public final class l extends ContextWrapper {
    public l(Context context) {
        super(context);
    }

    @Override // android.content.ContextWrapper, android.content.Context
    public final SharedPreferences getSharedPreferences(String str, int i) {
        SharedPreferences sharedPreferences = super.getSharedPreferences(str, i);
        return (sharedPreferences == null || (sharedPreferences instanceof m)) ? sharedPreferences : new m(sharedPreferences);
    }
}
