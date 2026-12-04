package com.virtualapppubg.internal.w2;

import android.content.SharedPreferences;
import java.util.Map;
import java.util.Set;

/** Real name: TypeTolerant SharedPreferences. */

public final class m implements SharedPreferences {
    public final SharedPreferences a;

    public m(SharedPreferences sharedPreferences) {
        this.a = sharedPreferences;
    }

    @Override // android.content.SharedPreferences
    public final boolean contains(String str) {
        return this.a.contains(str);
    }

    @Override // android.content.SharedPreferences
    public final SharedPreferences.Editor edit() {
        return this.a.edit();
    }

    @Override // android.content.SharedPreferences
    public final Map getAll() {
        return this.a.getAll();
    }

    @Override // android.content.SharedPreferences
    public final boolean getBoolean(String str, boolean z) {
        SharedPreferences sharedPreferences = this.a;
        try {
            try {
                return sharedPreferences.getBoolean(str, z);
            } catch (ClassCastException unused) {
                Object obj = sharedPreferences.getAll().get(str);
                if (obj instanceof Number) {
                    return ((Number) obj).intValue() != 0;
                }
                if (obj instanceof String) {
                    return Boolean.parseBoolean((String) obj);
                }
                return z;
            }
        } catch (Throwable unused2) {
            return z;
        }
    }

    @Override // android.content.SharedPreferences
    public final float getFloat(String str, float f) {
        SharedPreferences sharedPreferences = this.a;
        try {
            try {
                return sharedPreferences.getFloat(str, f);
            } catch (Throwable unused) {
                return f;
            }
        } catch (ClassCastException unused2) {
            Object obj = sharedPreferences.getAll().get(str);
            if (obj instanceof Number) {
                return ((Number) obj).floatValue();
            }
            if (obj instanceof String) {
                return Float.parseFloat((String) obj);
            }
            return f;
        }
    }

    @Override // android.content.SharedPreferences
    public final int getInt(String str, int i) {
        SharedPreferences sharedPreferences = this.a;
        try {
            return sharedPreferences.getInt(str, i);
        } catch (ClassCastException unused) {
            try {
                try {
                    return (int) sharedPreferences.getLong(str, i);
                } catch (Throwable unused2) {
                    return i;
                }
            } catch (Throwable unused3) {
                Object obj = sharedPreferences.getAll().get(str);
                if (obj instanceof Number) {
                    return ((Number) obj).intValue();
                }
                if (obj instanceof String) {
                    return Integer.parseInt((String) obj);
                }
                return i;
            }
        }
    }

    @Override // android.content.SharedPreferences
    public final long getLong(String str, long j) {
        SharedPreferences sharedPreferences = this.a;
        try {
            return sharedPreferences.getLong(str, j);
        } catch (ClassCastException unused) {
            try {
                try {
                    return sharedPreferences.getInt(str, (int) j);
                } catch (Throwable unused2) {
                    return j;
                }
            } catch (Throwable unused3) {
                Object obj = sharedPreferences.getAll().get(str);
                if (obj instanceof Number) {
                    return ((Number) obj).longValue();
                }
                if (obj instanceof String) {
                    return Long.parseLong((String) obj);
                }
                return j;
            }
        }
    }

    @Override // android.content.SharedPreferences
    public final String getString(String str, String str2) {
        SharedPreferences sharedPreferences = this.a;
        try {
            try {
                return sharedPreferences.getString(str, str2);
            } catch (ClassCastException unused) {
                Object obj = sharedPreferences.getAll().get(str);
                if (obj != null) {
                    return String.valueOf(obj);
                }
                return str2;
            }
        } catch (Throwable unused2) {
            return str2;
        }
    }

    @Override // android.content.SharedPreferences
    public final Set getStringSet(String str, Set set) {
        try {
            return this.a.getStringSet(str, set);
        } catch (ClassCastException unused) {
            return set;
        }
    }

    @Override // android.content.SharedPreferences
    public final void registerOnSharedPreferenceChangeListener(SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {
        this.a.registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    }

    @Override // android.content.SharedPreferences
    public final void unregisterOnSharedPreferenceChangeListener(SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener) {
        this.a.unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
    }
}
