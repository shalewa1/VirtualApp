package com.virtualapppubg.internal.e3;

import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import com.virtualapppubg.service.pm.PackageParser$IntentInfo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/** Real name: IntentResolver. */

public abstract class b {
    public final HashSet a = new HashSet();
    public final HashMap b = new HashMap();
    public final HashMap c = new HashMap();
    public final HashMap d = new HashMap();
    public final HashMap e = new HashMap();
    public final HashMap f = new HashMap();
    public final HashMap g = new HashMap();

    public final void a(PackageParser$IntentInfo packageParser$IntentInfo) {
        String strIntern;
        this.a.add(packageParser$IntentInfo);
        int iK = k(packageParser$IntentInfo, packageParser$IntentInfo.schemesIterator(), this.e);
        Iterator<String> itTypesIterator = packageParser$IntentInfo.typesIterator();
        int i = 0;
        if (itTypesIterator != null) {
            int i2 = 0;
            while (itTypesIterator.hasNext()) {
                String next = itTypesIterator.next();
                i2++;
                int iIndexOf = next.indexOf(47);
                if (iIndexOf > 0) {
                    strIntern = next.substring(0, iIndexOf).intern();
                } else {
                    strIntern = next;
                    next = next.concat("/*");
                }
                b(this.b, next, packageParser$IntentInfo);
                b(iIndexOf > 0 ? this.c : this.d, strIntern, packageParser$IntentInfo);
            }
            i = i2;
        }
        if (iK == 0 && i == 0) {
            k(packageParser$IntentInfo, packageParser$IntentInfo.actionsIterator(), this.f);
        }
        if (i != 0) {
            k(packageParser$IntentInfo, packageParser$IntentInfo.actionsIterator(), this.g);
        }
    }

    public final void b(HashMap map, String str, PackageParser$IntentInfo packageParser$IntentInfo) {
        IntentFilter[] intentFilterArr = (IntentFilter[]) map.get(str);
        if (intentFilterArr == null) {
            IntentFilter[] intentFilterArrG = g(2);
            map.put(str, intentFilterArrG);
            intentFilterArrG[0] = packageParser$IntentInfo;
            return;
        }
        int length = intentFilterArr.length;
        int i = length;
        while (i > 0 && intentFilterArr[i - 1] == null) {
            i--;
        }
        if (i < length) {
            intentFilterArr[i] = packageParser$IntentInfo;
            return;
        }
        IntentFilter[] intentFilterArrG2 = g((length * 3) / 2);
        System.arraycopy(intentFilterArr, 0, intentFilterArrG2, 0, length);
        intentFilterArrG2[length] = packageParser$IntentInfo;
        map.put(str, intentFilterArrG2);
    }

    public abstract boolean c(IntentFilter intentFilter, ArrayList arrayList);

    public final void d(Intent intent, a aVar, boolean z, String str, String str2, IntentFilter[] intentFilterArr, ArrayList arrayList) {
        int iMatch;
        IntentFilter[] intentFilterArr2 = intentFilterArr;
        String action = intent.getAction();
        Uri data = intent.getData();
        String str3 = intent.getPackage();
        // Intent.isExcludingStopped() (hidden): exclude unless FLAG_INCLUDE_STOPPED_PACKAGES is also set.
        boolean zIsExcludingStopped = (intent.getFlags() & (Intent.FLAG_EXCLUDE_STOPPED_PACKAGES | Intent.FLAG_INCLUDE_STOPPED_PACKAGES)) == Intent.FLAG_EXCLUDE_STOPPED_PACKAGES;
        int length = intentFilterArr2 != null ? intentFilterArr2.length : 0;
        int i = 0;
        boolean z2 = false;
        while (i < length) {
            IntentFilter intentFilter = intentFilterArr2[i];
            if (intentFilter == null) {
                break;
            }
            if (zIsExcludingStopped) {
                e(intentFilter);
            }
            if ((str3 == null || f(intentFilter, str3)) && c(intentFilter, arrayList) && (iMatch = intentFilter.match(action, str, str2, data, aVar, "IntentResolver")) >= 0) {
                if (!z || intentFilter.hasCategory("android.intent.category.DEFAULT")) {
                    ResolveInfo resolveInfoH = h(intentFilter, iMatch);
                    if (resolveInfoH != null) {
                        arrayList.add(resolveInfoH);
                    }
                } else {
                    z2 = true;
                }
            }
            i++;
            intentFilterArr2 = intentFilterArr;
        }
        if (!z2 || arrayList.size() == 0) {
            return;
        }
        arrayList.size();
    }

    public abstract void e(IntentFilter intentFilter);

    public abstract boolean f(IntentFilter intentFilter, String str);

    public abstract IntentFilter[] g(int i);

    public abstract ResolveInfo h(IntentFilter intentFilter, int i);

    
    public final ArrayList i(Intent intent, String str, boolean z) {
        IntentFilter[] intentFilterArr;
        IntentFilter[] intentFilterArr2;
        IntentFilter[] intentFilterArr3;
        int iIndexOf;
        String scheme = intent.getScheme();
        ArrayList arrayList = new ArrayList();
        boolean z2 = (intent.getFlags() & 8) != 0;
        if (str == null || (iIndexOf = str.indexOf(47)) <= 0) {
            intentFilterArr = null;
            intentFilterArr2 = null;
            intentFilterArr3 = intentFilterArr2;
        } else {
            String strSubstring = str.substring(0, iIndexOf);
            if (strSubstring.equals("*")) {
                if (intent.getAction() != null) {
                    intentFilterArr = (IntentFilter[]) this.g.get(intent.getAction());
                    intentFilterArr2 = null;
                } else {
                    intentFilterArr = null;
                    intentFilterArr2 = null;
                }
                intentFilterArr3 = intentFilterArr2;
            } else {
                int length = str.length();
                int i = iIndexOf + 2;
                HashMap map = this.d;
                intentFilterArr = (IntentFilter[]) ((length == i && str.charAt(iIndexOf + 1) == '*') ? this.c.get(strSubstring) : this.b.get(str));
                intentFilterArr2 = (IntentFilter[]) map.get(strSubstring);
                intentFilterArr3 = (IntentFilter[]) map.get("*");
            }
        }
        IntentFilter[] intentFilterArr4 = scheme != null ? (IntentFilter[]) this.e.get(scheme) : null;
        if (str == null && scheme == null && intent.getAction() != null) {
            intentFilterArr = (IntentFilter[]) this.f.get(intent.getAction());
        }
        IntentFilter[] intentFilterArr5 = intentFilterArr;
        Set<String> categories = intent.getCategories();
        a aVar = categories != null ? new a((String[]) categories.toArray(new String[categories.size()])) : null;
        if (intentFilterArr5 != null) {
            d(intent, aVar, z, str, scheme, intentFilterArr5, arrayList);
        }
        if (intentFilterArr2 != null) {
            d(intent, aVar, z, str, scheme, intentFilterArr2, arrayList);
        }
        if (intentFilterArr3 != null) {
            d(intent, aVar, z, str, scheme, intentFilterArr3, arrayList);
        }
        if (intentFilterArr4 != null) {
            d(intent, aVar, z, str, scheme, intentFilterArr4, arrayList);
        }
        n(arrayList);
        if (z2) {
            for (int i2 = 0; i2 < arrayList.size(); i2++) {
            }
        }
        return arrayList;
    }

    public final ArrayList j(Intent intent, String str, boolean z, ArrayList arrayList) {
        ArrayList arrayList2 = new ArrayList();
        intent.getFlags();
        Set<String> categories = intent.getCategories();
        a aVar = categories == null ? null : new a((String[]) categories.toArray(new String[categories.size()]));
        String scheme = intent.getScheme();
        int size = arrayList.size();
        for (int i = 0; i < size; i++) {
            d(intent, aVar, z, str, scheme, (IntentFilter[]) arrayList.get(i), arrayList2);
        }
        n(arrayList2);
        return arrayList2;
    }

    public final int k(PackageParser$IntentInfo packageParser$IntentInfo, Iterator it, HashMap map) {
        int i = 0;
        if (it == null) {
            return 0;
        }
        while (it.hasNext()) {
            i++;
            b(map, (String) it.next(), packageParser$IntentInfo);
        }
        return i;
    }

    public final void l(PackageParser$IntentInfo packageParser$IntentInfo) {
        String strIntern;
        int iO = o(packageParser$IntentInfo, packageParser$IntentInfo.schemesIterator(), this.e);
        Iterator<String> itTypesIterator = packageParser$IntentInfo.typesIterator();
        int i = 0;
        if (itTypesIterator != null) {
            int i2 = 0;
            while (itTypesIterator.hasNext()) {
                String next = itTypesIterator.next();
                i2++;
                int iIndexOf = next.indexOf(47);
                if (iIndexOf > 0) {
                    strIntern = next.substring(0, iIndexOf).intern();
                } else {
                    strIntern = next;
                    next = next.concat("/*");
                }
                m(this.b, next, packageParser$IntentInfo);
                m(iIndexOf > 0 ? this.c : this.d, strIntern, packageParser$IntentInfo);
            }
            i = i2;
        }
        if (iO == 0 && i == 0) {
            o(packageParser$IntentInfo, packageParser$IntentInfo.actionsIterator(), this.f);
        }
        if (i != 0) {
            o(packageParser$IntentInfo, packageParser$IntentInfo.actionsIterator(), this.g);
        }
        this.a.remove(packageParser$IntentInfo);
    }

    public final void m(HashMap map, String str, PackageParser$IntentInfo packageParser$IntentInfo) {
        IntentFilter[] intentFilterArr = (IntentFilter[]) map.get(str);
        if (intentFilterArr != null) {
            int length = intentFilterArr.length - 1;
            while (length >= 0 && intentFilterArr[length] == null) {
                length--;
            }
            int i = length;
            while (length >= 0) {
                if (intentFilterArr[length] == packageParser$IntentInfo) {
                    int i2 = i - length;
                    if (i2 > 0) {
                        System.arraycopy(intentFilterArr, length + 1, intentFilterArr, length, i2);
                    }
                    intentFilterArr[i] = null;
                    i--;
                }
                length--;
            }
            if (i < 0) {
                map.remove(str);
            } else if (i < intentFilterArr.length / 2) {
                IntentFilter[] intentFilterArrG = g(i + 2);
                System.arraycopy(intentFilterArr, 0, intentFilterArrG, 0, i + 1);
                map.put(str, intentFilterArrG);
            }
        }
    }

    public abstract void n(ArrayList arrayList);

    public final int o(PackageParser$IntentInfo packageParser$IntentInfo, Iterator it, HashMap map) {
        int i = 0;
        if (it == null) {
            return 0;
        }
        while (it.hasNext()) {
            i++;
            m(map, (String) it.next(), packageParser$IntentInfo);
        }
        return i;
    }
}
