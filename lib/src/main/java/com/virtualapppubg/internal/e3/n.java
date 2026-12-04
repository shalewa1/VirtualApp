package com.virtualapppubg.internal.e3;

import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ConfigurationInfo;
import android.content.pm.FeatureInfo;
import android.content.pm.InstrumentationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageItemInfo;
import android.content.pm.PathPermission;
import android.content.pm.PermissionInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.Signature;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.os.Build;
import android.os.Bundle;
import android.os.PatternMatcher;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import com.android.internal.R;
import com.virtualapppubg.service.pm.PackageParser$ActivityIntentInfo;
import com.virtualapppubg.service.pm.PackageParser$IntentInfo;
import com.virtualapppubg.service.pm.PackageParser$ProviderIntentInfo;
import com.virtualapppubg.service.pm.PackageParser$ServiceIntentInfo;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

/** Real name: PackageParser. */

public final class n {
    public static final NewPermissionInfo[] h = {new NewPermissionInfo("android.permission.WRITE_EXTERNAL_STORAGE", 4), new NewPermissionInfo("android.permission.READ_PHONE_STATE", 4)};
    public static final int i = Build.VERSION.SDK_INT;
    public static final String j;
    public static final boolean k;
    public String a;
    public int b;
    public i c;
    public h d;
    public h e;
    public h f;
    public h g;

    static {
        String str = Build.VERSION.CODENAME;
        if ("REL".equals(str)) {
            str = null;
        }
        j = str;
        k = true;
    }

    public static String B(String str, boolean z) {
        int length = str.length();
        boolean z2 = false;
        boolean z3 = true;
        for (int i2 = 0; i2 < length; i2++) {
            char cCharAt = str.charAt(i2);
            if ((cCharAt >= 'a' && cCharAt <= 'z') || (cCharAt >= 'A' && cCharAt <= 'Z')) {
                z3 = false;
            } else if (z3 || ((cCharAt < '0' || cCharAt > '9') && cCharAt != '_')) {
                if (cCharAt != '.') {
                    return "bad character '" + cCharAt + "'";
                }
                z2 = true;
                z3 = true;
            }
        }
        if (z2 || !z) {
            return null;
        }
        return "must have at least one '.' separator";
    }

    public static String c(String str, String str2, String[] strArr) {
        StringBuilder sb;
        if (str2.length() <= 0) {
            strArr[0] = "Empty class name in package " + str;
            return null;
        }
        String string = str2.toString();
        char cCharAt = string.charAt(0);
        if (cCharAt == '.') {
            sb = new StringBuilder();
            sb.append(str);
        } else {
            if (string.indexOf(46) >= 0) {
                if (cCharAt >= 'a' && cCharAt <= 'z') {
                    return string.intern();
                }
                strArr[0] = "Bad class name " + string + " in package " + str;
                return null;
            }
            sb = new StringBuilder(str);
            sb.append('.');
        }
        sb.append(string);
        return sb.toString().intern();
    }

    public static String d(String str, String str2, String str3, String[] strArr) {
        String string = str.toString();
        char cCharAt = string.charAt(0);
        if (str2 == null || cCharAt != ':') {
            String strB = B(string, true);
            if (strB == null || "system".equals(string)) {
                return string.intern();
            }
            strArr[0] = "Invalid " + str3 + " name " + string + " in package " + str2 + ": " + strB;
            return null;
        }
        if (string.length() < 2) {
            StringBuilder sb = new StringBuilder("Bad ");
            sb.append(str3);
            sb.append(" name ");
            sb.append(string);
            sb.append(" in package ");
            strArr[0] = sb.append(str2).append(": must be at least two characters").toString();
            return null;
        }
        String strB2 = B(string.substring(1), false);
        if (strB2 == null) {
            return str2.concat(string).intern();
        }
        strArr[0] = "Invalid " + str3 + " name " + string + " in package " + str2 + ": " + strB2;
        return null;
    }

    public static String e(String str, String str2, String str3, int i2, String[] strArr, String[] strArr2) {
        if ((i2 & 8) != 0 && !"system".equals(str3)) {
            return str2 != null ? str2 : str;
        }
        if (strArr != null) {
            for (int length = strArr.length - 1; length >= 0; length--) {
                String str4 = strArr[length];
                if (str4.equals(str) || str4.equals(str2) || str4.equals(str3)) {
                    return str;
                }
            }
        }
        return (str3 == null || str3.length() <= 0) ? str2 : d(str3, str, "process", strArr2);
    }

    public static boolean f(int i2, g gVar, Bundle bundle) {
        gVar.getClass();
        if ((i2 & 128) != 0) {
            return (bundle == null && gVar.q == null) ? false : true;
        }
        return false;
    }

    public static ActivityInfo g(d dVar, int i2) {
        if (dVar == null) {
            return null;
        }
        Bundle bundle = dVar.d;
        g gVar = dVar.a;
        boolean zF = f(i2, gVar, bundle);
        ActivityInfo activityInfo = dVar.g;
        if (!zF) {
            return activityInfo;
        }
        ActivityInfo activityInfo2 = new ActivityInfo(activityInfo);
        activityInfo2.metaData = dVar.d;
        activityInfo2.applicationInfo = h(gVar, i2);
        return activityInfo2;
    }

    public static ApplicationInfo h(g gVar, int i2) {
        if (gVar == null) {
            return null;
        }
        if (!f(i2, gVar, null)) {
            if (!k) {
                disableCompatibilityMode(gVar.a);
            }
            ApplicationInfo applicationInfo = gVar.a;
            applicationInfo.flags &= -2097153;
            return applicationInfo;
        }
        ApplicationInfo applicationInfo2 = new ApplicationInfo(gVar.a);
        if ((i2 & 128) != 0) {
            applicationInfo2.metaData = gVar.q;
        }
        if ((i2 & 1024) != 0) {
            applicationInfo2.sharedLibraryFiles = null;
        }
        if (!k) {
            disableCompatibilityMode(applicationInfo2);
        }
        gVar.a.flags &= -2097153;
        setHiddenInt(applicationInfo2, "enabledSetting", 0);
        return applicationInfo2;
    }

    public static PackageInfo i(g gVar, int[] iArr, int i2, long j2, long j3) {
        PermissionInfo permissionInfo;
        ArrayList arrayList;
        int size;
        InstrumentationInfo instrumentationInfo;
        ArrayList arrayList2;
        int size2;
        ArrayList arrayList3;
        int size3;
        ArrayList arrayList4;
        int size4;
        ArrayList arrayList5;
        int size5;
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = gVar.k;
        packageInfo.versionCode = gVar.s;
        packageInfo.versionName = gVar.t;
        packageInfo.sharedUserId = gVar.u;
        packageInfo.sharedUserLabel = gVar.v;
        packageInfo.applicationInfo = h(gVar, i2);
        packageInfo.installLocation = gVar.z;
        packageInfo.firstInstallTime = j2;
        packageInfo.lastUpdateTime = j3;
        if ((i2 & 256) != 0) {
            packageInfo.gids = iArr;
        }
        if ((i2 & 16384) != 0) {
            ArrayList arrayList6 = gVar.j;
            int size6 = arrayList6.size();
            if (size6 > 0) {
                ConfigurationInfo[] configurationInfoArr = new ConfigurationInfo[size6];
                packageInfo.configPreferences = configurationInfoArr;
                arrayList6.toArray(configurationInfoArr);
            }
            ArrayList arrayList7 = gVar.y;
            int size7 = arrayList7 != null ? arrayList7.size() : 0;
            if (size7 > 0) {
                FeatureInfo[] featureInfoArr = new FeatureInfo[size7];
                packageInfo.reqFeatures = featureInfoArr;
                gVar.y.toArray(featureInfoArr);
            }
        }
        if ((i2 & 1) != 0 && (size5 = (arrayList5 = gVar.d).size()) > 0) {
            int i3 = i2 & 512;
            if (i3 != 0) {
                packageInfo.activities = new ActivityInfo[size5];
            } else {
                int i4 = 0;
                for (int i5 = 0; i5 < size5; i5++) {
                    if (((d) arrayList5.get(i5)).g.enabled) {
                        i4++;
                    }
                }
                packageInfo.activities = new ActivityInfo[i4];
            }
            int i6 = 0;
            for (int i7 = 0; i7 < size5; i7++) {
                if (((d) arrayList5.get(i7)).g.enabled || i3 != 0) {
                    packageInfo.activities[i6] = g((d) arrayList5.get(i7), i2);
                    i6++;
                }
            }
        }
        if ((i2 & 2) != 0 && (size4 = (arrayList4 = gVar.e).size()) > 0) {
            int i8 = i2 & 512;
            if (i8 != 0) {
                packageInfo.receivers = new ActivityInfo[size4];
            } else {
                int i9 = 0;
                for (int i10 = 0; i10 < size4; i10++) {
                    if (((d) arrayList4.get(i10)).g.enabled) {
                        i9++;
                    }
                }
                packageInfo.receivers = new ActivityInfo[i9];
            }
            int i11 = 0;
            for (int i12 = 0; i12 < size4; i12++) {
                if (((d) arrayList4.get(i12)).g.enabled || i8 != 0) {
                    packageInfo.receivers[i11] = g((d) arrayList4.get(i12), i2);
                    i11++;
                }
            }
        }
        if ((i2 & 4) != 0 && (size3 = (arrayList3 = gVar.g).size()) > 0) {
            int i13 = i2 & 512;
            if (i13 != 0) {
                packageInfo.services = new ServiceInfo[size3];
            } else {
                int i14 = 0;
                for (int i15 = 0; i15 < size3; i15++) {
                    if (((m) arrayList3.get(i15)).g.enabled) {
                        i14++;
                    }
                }
                packageInfo.services = new ServiceInfo[i14];
            }
            int i16 = 0;
            for (int i17 = 0; i17 < size3; i17++) {
                if (((m) arrayList3.get(i17)).g.enabled || i13 != 0) {
                    packageInfo.services[i16] = k((m) arrayList3.get(i17), i2);
                    i16++;
                }
            }
        }
        if ((i2 & 8) != 0 && (size2 = (arrayList2 = gVar.f).size()) > 0) {
            int i18 = i2 & 512;
            if (i18 != 0) {
                packageInfo.providers = new ProviderInfo[size2];
            } else {
                int i19 = 0;
                for (int i20 = 0; i20 < size2; i20++) {
                    if (((l) arrayList2.get(i20)).g.enabled) {
                        i19++;
                    }
                }
                packageInfo.providers = new ProviderInfo[i19];
            }
            int i21 = 0;
            for (int i22 = 0; i22 < size2; i22++) {
                if (((l) arrayList2.get(i22)).g.enabled || i18 != 0) {
                    packageInfo.providers[i21] = j((l) arrayList2.get(i22), i2);
                    i21++;
                }
            }
        }
        if ((i2 & 16) != 0 && (size = (arrayList = gVar.h).size()) > 0) {
            packageInfo.instrumentation = new InstrumentationInfo[size];
            for (int i23 = 0; i23 < size; i23++) {
                InstrumentationInfo[] instrumentationInfoArr = packageInfo.instrumentation;
                f fVar = (f) arrayList.get(i23);
                if (fVar == null) {
                    instrumentationInfo = null;
                } else {
                    int i24 = i2 & 128;
                    instrumentationInfo = fVar.g;
                    if (i24 != 0) {
                        InstrumentationInfo instrumentationInfo2 = new InstrumentationInfo(instrumentationInfo);
                        instrumentationInfo2.metaData = fVar.d;
                        instrumentationInfo = instrumentationInfo2;
                    }
                }
                instrumentationInfoArr[i23] = instrumentationInfo;
            }
        }
        if ((i2 & 4096) != 0) {
            ArrayList arrayList8 = gVar.b;
            int size8 = arrayList8.size();
            if (size8 > 0) {
                packageInfo.permissions = new PermissionInfo[size8];
                for (int i25 = 0; i25 < size8; i25++) {
                    PermissionInfo[] permissionInfoArr = packageInfo.permissions;
                    j jVar = (j) arrayList8.get(i25);
                    if (jVar == null) {
                        permissionInfo = null;
                    } else {
                        int i26 = i2 & 128;
                        permissionInfo = jVar.g;
                        if (i26 != 0) {
                            PermissionInfo permissionInfo2 = new PermissionInfo(permissionInfo);
                            permissionInfo2.metaData = jVar.d;
                            permissionInfo = permissionInfo2;
                        }
                    }
                    permissionInfoArr[i25] = permissionInfo;
                }
            }
            ArrayList arrayList9 = gVar.i;
            int size9 = arrayList9.size();
            if (size9 > 0) {
                packageInfo.requestedPermissions = new String[size9];
                packageInfo.requestedPermissionsFlags = new int[size9];
                for (int i27 = 0; i27 < size9; i27++) {
                    packageInfo.requestedPermissions[i27] = (String) arrayList9.get(i27);
                    packageInfo.requestedPermissionsFlags[i27] = 2;
                }
            } else {
                packageInfo.requestedPermissions = new String[0];
                packageInfo.requestedPermissionsFlags = new int[0];
            }
        }
        if ((i2 & 64) != 0) {
            Signature[] signatureArr = gVar.w;
            int length = signatureArr != null ? signatureArr.length : 0;
            if (length > 0) {
                Signature[] signatureArr2 = new Signature[length];
                packageInfo.signatures = signatureArr2;
                System.arraycopy(signatureArr, 0, signatureArr2, 0, length);
            }
        }
        return packageInfo;
    }

    public static ProviderInfo j(l lVar, int i2) {
        if (lVar == null) {
            return null;
        }
        Bundle bundle = lVar.d;
        g gVar = lVar.a;
        boolean zF = f(i2, gVar, bundle);
        ProviderInfo providerInfo = lVar.g;
        if (!zF && ((i2 & 2048) != 0 || providerInfo.uriPermissionPatterns == null)) {
            return providerInfo;
        }
        ProviderInfo providerInfo2 = new ProviderInfo(providerInfo);
        providerInfo2.metaData = lVar.d;
        if ((i2 & 2048) == 0) {
            providerInfo2.uriPermissionPatterns = null;
        }
        providerInfo2.applicationInfo = h(gVar, i2);
        return providerInfo2;
    }

    public static ServiceInfo k(m mVar, int i2) {
        if (mVar == null) {
            return null;
        }
        Bundle bundle = mVar.d;
        g gVar = mVar.a;
        boolean zF = f(i2, gVar, bundle);
        ServiceInfo serviceInfo = mVar.g;
        if (!zF) {
            return serviceInfo;
        }
        ServiceInfo serviceInfo2 = new ServiceInfo(serviceInfo);
        serviceInfo2.metaData = mVar.d;
        serviceInfo2.applicationInfo = h(gVar, i2);
        return serviceInfo2;
    }

    public static boolean n(Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, e eVar, String[] strArr) throws XmlPullParserException, IOException {
        int depth = xmlPullParser.getDepth();
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1 || (next == 3 && xmlPullParser.getDepth() <= depth)) {
                break;
            }
            if (next != 3 && next != 4) {
                if (xmlPullParser.getName().equals("meta-data")) {
                    Bundle bundleR = r(resources, xmlPullParser, attributeSet, eVar.d, strArr);
                    eVar.d = bundleR;
                    if (bundleR == null) {
                        return false;
                    }
                } else {
                    com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
                }
            }
        }
        return true;
    }

    public static boolean q(Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, PackageParser$IntentInfo packageParser$IntentInfo, String[] strArr) throws XmlPullParserException, IOException {
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestIntentFilter);
        packageParser$IntentInfo.setPriority(typedArrayObtainAttributes.getInt(2, 0));
        TypedValue typedValuePeekValue = typedArrayObtainAttributes.peekValue(0);
        if (typedValuePeekValue != null) {
            int i2 = typedValuePeekValue.resourceId;
            packageParser$IntentInfo.b = i2;
            if (i2 == 0) {
                packageParser$IntentInfo.c = typedValuePeekValue.coerceToString();
            }
        }
        packageParser$IntentInfo.d = typedArrayObtainAttributes.getResourceId(1, 0);
        typedArrayObtainAttributes.getResourceId(3, 0);
        typedArrayObtainAttributes.recycle();
        int depth = xmlPullParser.getDepth();
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1 || (next == 3 && xmlPullParser.getDepth() <= depth)) {
                break;
            }
            if (next != 3 && next != 4) {
                String name = xmlPullParser.getName();
                if (name.equals("action")) {
                    String attributeValue = attributeSet.getAttributeValue("http://schemas.android.com/apk/res/android", "name");
                    if (attributeValue == null || attributeValue == "") {
                        strArr[0] = "No value supplied for <android:name>";
                        return false;
                    }
                    com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
                    packageParser$IntentInfo.addAction(attributeValue);
                } else if (name.equals("category")) {
                    String attributeValue2 = attributeSet.getAttributeValue("http://schemas.android.com/apk/res/android", "name");
                    if (attributeValue2 == null || attributeValue2 == "") {
                        strArr[0] = "No value supplied for <android:name>";
                        return false;
                    }
                    com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
                    packageParser$IntentInfo.addCategory(attributeValue2);
                } else {
                    if (name.equals("data")) {
                        TypedArray typedArrayObtainAttributes2 = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestData);
                        String nonConfigurationString = ncs(typedArrayObtainAttributes2, 0, 0);
                        if (nonConfigurationString != null) {
                            try {
                                packageParser$IntentInfo.addDataType(nonConfigurationString);
                            } catch (IntentFilter.MalformedMimeTypeException e) {
                                strArr[0] = e.toString();
                                typedArrayObtainAttributes2.recycle();
                                return false;
                            }
                        }
                        String nonConfigurationString2 = ncs(typedArrayObtainAttributes2, 1, 0);
                        if (nonConfigurationString2 != null) {
                            packageParser$IntentInfo.addDataScheme(nonConfigurationString2);
                        }
                        String nonConfigurationString3 = ncs(typedArrayObtainAttributes2, 2, 0);
                        String nonConfigurationString4 = ncs(typedArrayObtainAttributes2, 3, 0);
                        if (nonConfigurationString3 != null) {
                            packageParser$IntentInfo.addDataAuthority(nonConfigurationString3, nonConfigurationString4);
                        }
                        String nonConfigurationString5 = ncs(typedArrayObtainAttributes2, 4, 0);
                        if (nonConfigurationString5 != null) {
                            packageParser$IntentInfo.addDataPath(nonConfigurationString5, 0);
                        }
                        String nonConfigurationString6 = ncs(typedArrayObtainAttributes2, 5, 0);
                        if (nonConfigurationString6 != null) {
                            packageParser$IntentInfo.addDataPath(nonConfigurationString6, 1);
                        }
                        String nonConfigurationString7 = ncs(typedArrayObtainAttributes2, 6, 0);
                        if (nonConfigurationString7 != null) {
                            packageParser$IntentInfo.addDataPath(nonConfigurationString7, 2);
                        }
                        typedArrayObtainAttributes2.recycle();
                    }
                    com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
                }
            }
        }
        packageParser$IntentInfo.a = packageParser$IntentInfo.hasCategory("android.intent.category.DEFAULT");
        Iterator<String> itCategoriesIterator = packageParser$IntentInfo.categoriesIterator();
        if (itCategoriesIterator != null) {
            while (itCategoriesIterator.hasNext()) {
                itCategoriesIterator.next();
            }
        }
        return true;
    }

    public static Bundle r(Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, Bundle bundle, String[] strArr) throws XmlPullParserException, IOException {
        int i2;
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestMetaData);
        if (bundle == null) {
            bundle = new Bundle();
        }
        String nonConfigurationString = ncs(typedArrayObtainAttributes, 0, 0);
        if (nonConfigurationString == null) {
            strArr[0] = "<meta-data> requires an android:name attribute";
            typedArrayObtainAttributes.recycle();
            return null;
        }
        String strIntern = nonConfigurationString.intern();
        TypedValue typedValuePeekValue = typedArrayObtainAttributes.peekValue(2);
        if (typedValuePeekValue == null || (i2 = typedValuePeekValue.resourceId) == 0) {
            TypedValue typedValuePeekValue2 = typedArrayObtainAttributes.peekValue(1);
            if (typedValuePeekValue2 != null) {
                int i3 = typedValuePeekValue2.type;
                if (i3 == 3) {
                    CharSequence charSequenceCoerceToString = typedValuePeekValue2.coerceToString();
                    bundle.putString(strIntern, charSequenceCoerceToString != null ? charSequenceCoerceToString.toString().intern() : null);
                } else if (i3 == 18) {
                    bundle.putBoolean(strIntern, typedValuePeekValue2.data != 0);
                } else if (i3 >= 16 && i3 <= 31) {
                    bundle.putInt(strIntern, typedValuePeekValue2.data);
                } else if (i3 == 4) {
                    bundle.putFloat(strIntern, typedValuePeekValue2.getFloat());
                }
            } else {
                strArr[0] = "<meta-data> requires an android:value or android:resource attribute";
                bundle = null;
            }
        } else {
            bundle.putInt(strIntern, i2);
        }
        typedArrayObtainAttributes.recycle();
        com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
        return bundle;
    }

    public static boolean u(g gVar, PackageItemInfo packageItemInfo, String[] strArr, String str, TypedArray typedArray, int i2) {
        String nonConfigurationString = ncs(typedArray, 2, 0);
        if (nonConfigurationString == null) {
            strArr[0] = str.concat(" does not specify android:name");
            return false;
        }
        String strC = c(gVar.a.packageName, nonConfigurationString, strArr);
        packageItemInfo.name = strC;
        if (strC == null) {
            return false;
        }
        int resourceId = typedArray.getResourceId(1, 0);
        if (resourceId != 0) {
            packageItemInfo.icon = resourceId;
            packageItemInfo.nonLocalizedLabel = null;
        }
        int resourceId2 = typedArray.getResourceId(i2, 0);
        if (resourceId2 != 0) {
            packageItemInfo.logo = resourceId2;
        }
        TypedValue typedValuePeekValue = typedArray.peekValue(0);
        if (typedValuePeekValue != null) {
            int i3 = typedValuePeekValue.resourceId;
            packageItemInfo.labelRes = i3;
            if (i3 == 0) {
                packageItemInfo.nonLocalizedLabel = typedValuePeekValue.coerceToString();
            }
        }
        packageItemInfo.packageName = gVar.k;
        return true;
    }

    
    public static boolean z(Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, l lVar, String[] strArr) throws XmlPullParserException, IOException {
        boolean z;
        PatternMatcher pathPermission;
        int depth = xmlPullParser.getDepth();
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1 || (next == 3 && xmlPullParser.getDepth() <= depth)) {
                break;
            }
            if (next != 3 && next != 4) {
                if (xmlPullParser.getName().equals("intent-filter")) {
                    PackageParser$ProviderIntentInfo packageParser$ProviderIntentInfo = new PackageParser$ProviderIntentInfo(lVar);
                    if (!q(resources, xmlPullParser, attributeSet, packageParser$ProviderIntentInfo, strArr)) {
                        return false;
                    }
                    lVar.b.add(packageParser$ProviderIntentInfo);
                } else if (xmlPullParser.getName().equals("meta-data")) {
                    Bundle bundleR = r(resources, xmlPullParser, attributeSet, lVar.d, strArr);
                    lVar.d = bundleR;
                    if (bundleR == null) {
                        return false;
                    }
                } else {
                    if (xmlPullParser.getName().equals("grant-uri-permission")) {
                        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestGrantUriPermission);
                        String nonConfigurationString = ncs(typedArrayObtainAttributes, 0, 0);
                        pathPermission = nonConfigurationString != null ? new PatternMatcher(nonConfigurationString, 0) : null;
                        String nonConfigurationString2 = ncs(typedArrayObtainAttributes, 1, 0);
                        if (nonConfigurationString2 != null) {
                            pathPermission = new PatternMatcher(nonConfigurationString2, 1);
                        }
                        String nonConfigurationString3 = ncs(typedArrayObtainAttributes, 2, 0);
                        if (nonConfigurationString3 != null) {
                            pathPermission = new PatternMatcher(nonConfigurationString3, 2);
                        }
                        typedArrayObtainAttributes.recycle();
                        if (pathPermission != null) {
                            ProviderInfo providerInfo = lVar.g;
                            PatternMatcher[] patternMatcherArr = providerInfo.uriPermissionPatterns;
                            if (patternMatcherArr == null) {
                                providerInfo.uriPermissionPatterns = new PatternMatcher[]{pathPermission};
                            } else {
                                int length = patternMatcherArr.length;
                                PatternMatcher[] patternMatcherArr2 = new PatternMatcher[length + 1];
                                System.arraycopy(patternMatcherArr, 0, patternMatcherArr2, 0, length);
                                patternMatcherArr2[length] = pathPermission;
                                lVar.g.uriPermissionPatterns = patternMatcherArr2;
                            }
                            lVar.g.grantUriPermissions = true;
                        }
                    } else if (xmlPullParser.getName().equals("path-permission")) {
                        TypedArray typedArrayObtainAttributes2 = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestPathPermission);
                        String nonConfigurationString4 = ncs(typedArrayObtainAttributes2, 0, 0);
                        String nonConfigurationString5 = ncs(typedArrayObtainAttributes2, 1, 0);
                        if (nonConfigurationString5 == null) {
                            nonConfigurationString5 = nonConfigurationString4;
                        }
                        String nonConfigurationString6 = ncs(typedArrayObtainAttributes2, 2, 0);
                        if (nonConfigurationString6 != null) {
                            nonConfigurationString4 = nonConfigurationString6;
                        }
                        if (nonConfigurationString5 != null) {
                            nonConfigurationString5 = nonConfigurationString5.intern();
                            z = true;
                        } else {
                            z = false;
                        }
                        if (nonConfigurationString4 != null) {
                            nonConfigurationString4 = nonConfigurationString4.intern();
                            z = true;
                        }
                        if (z) {
                            String nonConfigurationString7 = ncs(typedArrayObtainAttributes2, 3, 0);
                            PathPermission pathPermission2 = nonConfigurationString7 != null ? new PathPermission(nonConfigurationString7, 0, nonConfigurationString5, nonConfigurationString4) : null;
                            String nonConfigurationString8 = ncs(typedArrayObtainAttributes2, 4, 0);
                            if (nonConfigurationString8 != null) {
                                pathPermission2 = new PathPermission(nonConfigurationString8, 1, nonConfigurationString5, nonConfigurationString4);
                            }
                            String nonConfigurationString9 = ncs(typedArrayObtainAttributes2, 5, 0);
                            if (nonConfigurationString9 != null) {
                                pathPermission2 = new PathPermission(nonConfigurationString9, 2, nonConfigurationString5, nonConfigurationString4);
                            }
                            typedArrayObtainAttributes2.recycle();
                            if (pathPermission2 != null) {
                                ProviderInfo providerInfo2 = lVar.g;
                                PathPermission[] pathPermissionArr = providerInfo2.pathPermissions;
                                if (pathPermissionArr == null) {
                                    providerInfo2.pathPermissions = new PathPermission[]{pathPermission2};
                                } else {
                                    int length2 = pathPermissionArr.length;
                                    PathPermission[] pathPermissionArr2 = new PathPermission[length2 + 1];
                                    System.arraycopy(pathPermissionArr, 0, pathPermissionArr2, 0, length2);
                                    pathPermissionArr2[length2] = pathPermission2;
                                    lVar.g.pathPermissions = pathPermissionArr2;
                                }
                            }
                        }
                    }
                    com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
                }
            }
        }
        return true;
    }

    public final m A(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, int i2, String[] strArr) throws XmlPullParserException, IOException {
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestService);
        if (this.f == null) {
            h hVar = new h(gVar, strArr, 2, 0, 1, 8, 6, 7, 4);
            this.f = hVar;
            hVar.g = "<service>";
        }
        h hVar2 = this.f;
        hVar2.h = typedArrayObtainAttributes;
        hVar2.l = i2;
        m mVar = new m(hVar2, new ServiceInfo());
        if (strArr[0] != null) {
            typedArrayObtainAttributes.recycle();
            return null;
        }
        boolean zHasValue = typedArrayObtainAttributes.hasValue(5);
        if (zHasValue) {
            mVar.g.exported = typedArrayObtainAttributes.getBoolean(5, false);
        }
        String nonConfigurationString = ncs(typedArrayObtainAttributes, 3, 0);
        if (nonConfigurationString == null) {
            mVar.g.permission = gVar.a.permission;
        } else {
            mVar.g.permission = nonConfigurationString.length() > 0 ? nonConfigurationString.intern() : null;
        }
        mVar.g.flags = 0;
        if (typedArrayObtainAttributes.getBoolean(9, false)) {
            mVar.g.flags |= 1;
        }
        typedArrayObtainAttributes.recycle();
        int depth = xmlPullParser.getDepth();
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1 || (next == 3 && xmlPullParser.getDepth() <= depth)) {
                break;
            }
            if (next != 3 && next != 4) {
                if (xmlPullParser.getName().equals("intent-filter")) {
                    PackageParser$ServiceIntentInfo packageParser$ServiceIntentInfo = new PackageParser$ServiceIntentInfo(mVar);
                    if (!q(resources, xmlPullParser, attributeSet, packageParser$ServiceIntentInfo, strArr)) {
                        return null;
                    }
                    mVar.b.add(packageParser$ServiceIntentInfo);
                } else if (xmlPullParser.getName().equals("meta-data")) {
                    Bundle bundleR = r(resources, xmlPullParser, attributeSet, mVar.d, strArr);
                    mVar.d = bundleR;
                    if (bundleR == null) {
                        return null;
                    }
                } else {
                    com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
                }
            }
        }
        if (!zHasValue) {
            mVar.g.exported = mVar.b.size() > 0;
        }
        return mVar;
    }

    public final d l(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, int i2, String[] strArr, boolean z, boolean z2) throws XmlPullParserException, IOException {
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestActivity);
        if (this.d == null) {
            this.d = new h(gVar, strArr, 3, 1, 2, 23, 7, 17, 5);
        }
        h hVar = this.d;
        hVar.g = z ? "<receiver>" : "<activity>";
        hVar.h = typedArrayObtainAttributes;
        hVar.l = i2;
        d dVar = new d(hVar, new ActivityInfo());
        if (strArr[0] != null) {
            typedArrayObtainAttributes.recycle();
            return null;
        }
        boolean zHasValue = typedArrayObtainAttributes.hasValue(6);
        if (zHasValue) {
            dVar.g.exported = typedArrayObtainAttributes.getBoolean(6, false);
        }
        dVar.g.theme = typedArrayObtainAttributes.getResourceId(0, 0);
        ActivityInfo activityInfo = dVar.g;
        activityInfo.uiOptions = typedArrayObtainAttributes.getInt(26, activityInfo.applicationInfo.uiOptions);
        String nonConfigurationString = ncs(typedArrayObtainAttributes, 4, 0);
        if (nonConfigurationString == null) {
            dVar.g.permission = gVar.a.permission;
        } else {
            dVar.g.permission = nonConfigurationString.length() > 0 ? nonConfigurationString.intern() : null;
        }
        String nonConfigurationString2 = ncs(typedArrayObtainAttributes, 8, 0);
        ActivityInfo activityInfo2 = dVar.g;
        ApplicationInfo applicationInfo = gVar.a;
        String str = applicationInfo.packageName;
        String strD = applicationInfo.taskAffinity;
        if (nonConfigurationString2 != null) {
            strD = nonConfigurationString2.length() <= 0 ? null : d(nonConfigurationString2, str, "taskAffinity", strArr);
        }
        activityInfo2.taskAffinity = strD;
        dVar.g.flags = 0;
        if (typedArrayObtainAttributes.getBoolean(9, false)) {
            dVar.g.flags |= 1;
        }
        if (typedArrayObtainAttributes.getBoolean(10, false)) {
            dVar.g.flags |= 2;
        }
        if (typedArrayObtainAttributes.getBoolean(11, false)) {
            dVar.g.flags |= 4;
        }
        if (typedArrayObtainAttributes.getBoolean(21, false)) {
            dVar.g.flags |= 128;
        }
        if (typedArrayObtainAttributes.getBoolean(18, false)) {
            ActivityInfo activityInfo3 = dVar.g;
            activityInfo3.flags = 8 | activityInfo3.flags;
        }
        if (typedArrayObtainAttributes.getBoolean(12, false)) {
            dVar.g.flags |= 16;
        }
        if (typedArrayObtainAttributes.getBoolean(13, false)) {
            dVar.g.flags |= 32;
        }
        if (typedArrayObtainAttributes.getBoolean(19, (gVar.a.flags & 32) != 0)) {
            dVar.g.flags |= 64;
        }
        if (typedArrayObtainAttributes.getBoolean(22, false)) {
            dVar.g.flags |= 256;
        }
        if (typedArrayObtainAttributes.getBoolean(24, false)) {
            dVar.g.flags |= 2048;
        }
        if (z) {
            ActivityInfo activityInfo4 = dVar.g;
            activityInfo4.launchMode = 0;
            activityInfo4.configChanges = 0;
        } else {
            if (typedArrayObtainAttributes.getBoolean(25, z2)) {
                dVar.g.flags |= 512;
            }
            dVar.g.launchMode = typedArrayObtainAttributes.getInt(14, 0);
            dVar.g.screenOrientation = typedArrayObtainAttributes.getInt(15, -1);
            dVar.g.configChanges = typedArrayObtainAttributes.getInt(16, 0);
            dVar.g.softInputMode = typedArrayObtainAttributes.getInt(20, 0);
        }
        typedArrayObtainAttributes.recycle();
        if (strArr[0] != null) {
            return null;
        }
        int depth = xmlPullParser.getDepth();
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1 || (next == 3 && xmlPullParser.getDepth() <= depth)) {
                break;
            }
            if (next != 3 && next != 4) {
                if (xmlPullParser.getName().equals("intent-filter")) {
                    PackageParser$ActivityIntentInfo packageParser$ActivityIntentInfo = new PackageParser$ActivityIntentInfo(dVar);
                    if (!q(resources, xmlPullParser, attributeSet, packageParser$ActivityIntentInfo, strArr)) {
                        return null;
                    }
                    if (packageParser$ActivityIntentInfo.countActions() != 0) {
                        dVar.b.add(packageParser$ActivityIntentInfo);
                    }
                } else if (xmlPullParser.getName().equals("meta-data")) {
                    Bundle bundleR = r(resources, xmlPullParser, attributeSet, dVar.d, strArr);
                    dVar.d = bundleR;
                    if (bundleR == null) {
                        return null;
                    }
                } else {
                    com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
                }
            }
        }
        if (!zHasValue) {
            dVar.g.exported = dVar.b.size() > 0;
        }
        return dVar;
    }

    public final d m(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, int i2, String[] strArr) throws XmlPullParserException, IOException {
        String str;
        d dVar;
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestActivityAlias);
        String nonConfigurationString = ncs(typedArrayObtainAttributes, 7, 0);
        if (nonConfigurationString == null) {
            strArr[0] = "<activity-alias> does not specify android:targetActivity";
            typedArrayObtainAttributes.recycle();
            return null;
        }
        String strC = c(gVar.a.packageName, nonConfigurationString, strArr);
        if (strC == null) {
            typedArrayObtainAttributes.recycle();
            return null;
        }
        if (this.e == null) {
            h hVar = new h(gVar, strArr, 2, 0, 1, 8, 0, 6, 4);
            this.e = hVar;
            hVar.g = "<activity-alias>";
        }
        h hVar2 = this.e;
        hVar2.h = typedArrayObtainAttributes;
        hVar2.l = i2;
        int size = gVar.d.size();
        int i3 = 0;
        while (true) {
            if (i3 >= size) {
                str = strC;
                dVar = null;
                break;
            }
            dVar = (d) gVar.d.get(i3);
            str = strC;
            if (str.equals(dVar.g.name)) {
                break;
            }
            i3++;
            strC = str;
        }
        if (dVar == null) {
            strArr[0] = "<activity-alias> target activity " + str + " not found in manifest";
            typedArrayObtainAttributes.recycle();
            return null;
        }
        ActivityInfo activityInfo = new ActivityInfo();
        activityInfo.targetActivity = str;
        ActivityInfo activityInfo2 = dVar.g;
        activityInfo.configChanges = activityInfo2.configChanges;
        activityInfo.flags = activityInfo2.flags;
        activityInfo.icon = activityInfo2.icon;
        activityInfo.logo = activityInfo2.logo;
        activityInfo.labelRes = activityInfo2.labelRes;
        activityInfo.nonLocalizedLabel = activityInfo2.nonLocalizedLabel;
        activityInfo.launchMode = activityInfo2.launchMode;
        activityInfo.processName = activityInfo2.processName;
        if (activityInfo.descriptionRes == 0) {
            activityInfo.descriptionRes = activityInfo2.descriptionRes;
        }
        activityInfo.screenOrientation = activityInfo2.screenOrientation;
        activityInfo.taskAffinity = activityInfo2.taskAffinity;
        activityInfo.theme = activityInfo2.theme;
        activityInfo.softInputMode = activityInfo2.softInputMode;
        activityInfo.uiOptions = activityInfo2.uiOptions;
        d dVar2 = new d(this.e, activityInfo);
        if (strArr[0] != null) {
            typedArrayObtainAttributes.recycle();
            return null;
        }
        boolean zHasValue = typedArrayObtainAttributes.hasValue(5);
        if (zHasValue) {
            dVar2.g.exported = typedArrayObtainAttributes.getBoolean(5, false);
        }
        String nonConfigurationString2 = ncs(typedArrayObtainAttributes, 3, 0);
        if (nonConfigurationString2 != null) {
            dVar2.g.permission = nonConfigurationString2.length() > 0 ? nonConfigurationString2.intern() : null;
        }
        typedArrayObtainAttributes.recycle();
        if (strArr[0] != null) {
            return null;
        }
        int depth = xmlPullParser.getDepth();
        while (true) {
            int next = xmlPullParser.next();
            if (next == 1 || (next == 3 && xmlPullParser.getDepth() <= depth)) {
                if (!zHasValue) {
                    ActivityInfo activityInfo3 = dVar2.g;
                    ArrayList arrayList = dVar2.b;
                    activityInfo3.exported = arrayList != null && arrayList.size() > 0;
                }
                return dVar2;
            }
            if (next != 3 && next != 4) {
                if (xmlPullParser.getName().equals("intent-filter")) {
                    PackageParser$ActivityIntentInfo packageParser$ActivityIntentInfo = new PackageParser$ActivityIntentInfo(dVar2);
                    if (!q(resources, xmlPullParser, attributeSet, packageParser$ActivityIntentInfo, strArr)) {
                        return null;
                    }
                    if (packageParser$ActivityIntentInfo.countActions() != 0) {
                        dVar2.b.add(packageParser$ActivityIntentInfo);
                    }
                } else if (xmlPullParser.getName().equals("meta-data")) {
                    Bundle bundleR = r(resources, xmlPullParser, attributeSet, dVar2.d, strArr);
                    dVar2.d = bundleR;
                    if (bundleR == null) {
                        return null;
                    }
                } else {
                    com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
                }
            }
        }
    }

    
    public final boolean o(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, int i2, String[] strArr) throws XmlPullParserException, IOException {
        int i3;
        int i4;
        int i5;
        ArrayList arrayList;
        e eVarM;
        ArrayList arrayList2;
        ApplicationInfo applicationInfo = gVar.a;
        String str = applicationInfo.packageName;
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestApplication);
        String nonConfigurationString = ncs(typedArrayObtainAttributes, 3, 0);
        int i6 = -108;
        if (nonConfigurationString != null) {
            String strC = c(str, nonConfigurationString, strArr);
            applicationInfo.className = strC;
            if (strC == null) {
                typedArrayObtainAttributes.recycle();
                this.b = -108;
                return false;
            }
        }
        String nonConfigurationString2 = ncs(typedArrayObtainAttributes, 4, 0);
        if (nonConfigurationString2 != null) {
            applicationInfo.manageSpaceActivityName = c(str, nonConfigurationString2, strArr);
        }
        if (typedArrayObtainAttributes.getBoolean(17, true)) {
            applicationInfo.flags |= 32768;
            String nonConfigurationString3 = ncs(typedArrayObtainAttributes, 16, 0);
            if (nonConfigurationString3 != null) {
                applicationInfo.backupAgentName = c(str, nonConfigurationString3, strArr);
                if (typedArrayObtainAttributes.getBoolean(18, true)) {
                    applicationInfo.flags |= 65536;
                }
                if (typedArrayObtainAttributes.getBoolean(21, false)) {
                    applicationInfo.flags |= 131072;
                }
            }
        }
        TypedValue typedValuePeekValue = typedArrayObtainAttributes.peekValue(1);
        if (typedValuePeekValue != null) {
            int i7 = typedValuePeekValue.resourceId;
            applicationInfo.labelRes = i7;
            if (i7 == 0) {
                applicationInfo.nonLocalizedLabel = typedValuePeekValue.coerceToString();
            }
        }
        applicationInfo.icon = typedArrayObtainAttributes.getResourceId(2, 0);
        applicationInfo.logo = typedArrayObtainAttributes.getResourceId(22, 0);
        applicationInfo.theme = typedArrayObtainAttributes.getResourceId(0, 0);
        applicationInfo.descriptionRes = typedArrayObtainAttributes.getResourceId(13, 0);
        if ((i2 & 1) != 0 && typedArrayObtainAttributes.getBoolean(8, false)) {
            applicationInfo.flags |= 8;
        }
        if ((i2 & 32) != 0) {
            applicationInfo.flags |= 262144;
        }
        if (typedArrayObtainAttributes.getBoolean(10, false)) {
            applicationInfo.flags = 2 | applicationInfo.flags;
        }
        if (typedArrayObtainAttributes.getBoolean(20, false)) {
            applicationInfo.flags |= 16384;
        }
        boolean z = typedArrayObtainAttributes.getBoolean(23, gVar.a.targetSdkVersion >= 14);
        if (typedArrayObtainAttributes.getBoolean(7, true)) {
            applicationInfo.flags |= 4;
        }
        if (typedArrayObtainAttributes.getBoolean(14, false)) {
            applicationInfo.flags |= 32;
        }
        if (typedArrayObtainAttributes.getBoolean(5, true)) {
            applicationInfo.flags |= 64;
        }
        if (typedArrayObtainAttributes.getBoolean(15, false)) {
            applicationInfo.flags |= 256;
        }
        if (typedArrayObtainAttributes.getBoolean(24, false)) {
            applicationInfo.flags |= 1048576;
        }
        String nonConfigurationString4 = ncs(typedArrayObtainAttributes, 6, 0);
        String strD = null;
        applicationInfo.permission = (nonConfigurationString4 == null || nonConfigurationString4.length() <= 0) ? null : nonConfigurationString4.intern();
        String nonConfigurationString5 = gVar.a.targetSdkVersion >= 8 ? ncs(typedArrayObtainAttributes, 12, 0) : typedArrayObtainAttributes.getNonResourceString(12);
        String str2 = applicationInfo.packageName;
        if (nonConfigurationString5 == null) {
            strD = str2;
        } else if (nonConfigurationString5.length() > 0) {
            strD = d(nonConfigurationString5, str2, "taskAffinity", strArr);
        }
        applicationInfo.taskAffinity = strD;
        if (strArr[0] == null) {
            i3 = 1;
            applicationInfo.processName = e(applicationInfo.packageName, null, gVar.a.targetSdkVersion >= 8 ? ncs(typedArrayObtainAttributes, 11, 0) : typedArrayObtainAttributes.getNonResourceString(11), i2, null, strArr);
            applicationInfo.enabled = typedArrayObtainAttributes.getBoolean(9, true);
        } else {
            i3 = 1;
        }
        applicationInfo.uiOptions = typedArrayObtainAttributes.getInt(25, 0);
        typedArrayObtainAttributes.recycle();
        if (strArr[0] != null) {
            this.b = -108;
            return false;
        }
        int depth = xmlPullParser.getDepth();
        while (true) {
            int next = xmlPullParser.next();
            if (next == XmlPullParser.END_DOCUMENT || (next == XmlPullParser.END_TAG && xmlPullParser.getDepth() <= depth)) {
                return true;
            }
            if (next == XmlPullParser.END_TAG || next == XmlPullParser.TEXT) {
                continue;
            }
            String name = xmlPullParser.getName();
            if (name.equals("activity")) {
                d activity = l(gVar, resources, xmlPullParser, attributeSet, i2, strArr, false, z);
                if (activity == null) {
                    this.b = i6;
                    return false;
                }
                gVar.d.add(activity);
            } else if (name.equals("receiver")) {
                d receiver = l(gVar, resources, xmlPullParser, attributeSet, i2, strArr, true, false);
                if (receiver == null) {
                    this.b = i6;
                    return false;
                }
                gVar.e.add(receiver);
            } else if (name.equals("service")) {
                m service = A(gVar, resources, xmlPullParser, attributeSet, i2, strArr);
                if (service == null) {
                    this.b = i6;
                    return false;
                }
                gVar.g.add(service);
            } else if (name.equals("provider")) {
                l provider = y(gVar, resources, xmlPullParser, attributeSet, i2, strArr);
                if (provider == null) {
                    this.b = i6;
                    return false;
                }
                gVar.f.add(provider);
            } else if (name.equals("activity-alias")) {
                d alias = m(gVar, resources, xmlPullParser, attributeSet, i2, strArr);
                if (alias == null) {
                    this.b = i6;
                    return false;
                }
                gVar.d.add(alias);
            } else if (xmlPullParser.getName().equals("meta-data")) {
                Bundle metaData = r(resources, xmlPullParser, attributeSet, gVar.q, strArr);
                gVar.q = metaData;
                if (metaData == null) {
                    this.b = i6;
                    return false;
                }
            } else {
                if (name.equals("uses-library")) {
                    TypedArray usesLibrary = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestUsesLibrary);
                    String libraryName = usesLibrary.getNonResourceString(0);
                    boolean required = usesLibrary.getBoolean(1, true);
                    usesLibrary.recycle();
                    if (libraryName != null) {
                        if (required) {
                            if (gVar.m == null) {
                                gVar.m = new ArrayList();
                            }
                            if (!gVar.m.contains(libraryName)) {
                                gVar.m.add(libraryName.intern());
                            }
                        } else {
                            if (gVar.n == null) {
                                gVar.n = new ArrayList();
                            }
                            if (!gVar.n.contains(libraryName)) {
                                gVar.n.add(libraryName.intern());
                            }
                        }
                    }
                }
                com.virtualapppubg.internal.z2.a.b1(xmlPullParser);
            }
        }
    }

    public final f p(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, String[] strArr) throws XmlPullParserException, IOException {
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestInstrumentation);
        if (this.c == null) {
            i iVar = new i(gVar, strArr, 2, 0, 1, 6);
            this.c = iVar;
            iVar.g = "<instrumentation>";
        }
        i iVar2 = this.c;
        iVar2.h = typedArrayObtainAttributes;
        f fVar = new f(iVar2, new InstrumentationInfo());
        if (strArr[0] != null) {
            typedArrayObtainAttributes.recycle();
        } else {
            String nonResourceString = typedArrayObtainAttributes.getNonResourceString(3);
            fVar.g.targetPackage = nonResourceString != null ? nonResourceString.intern() : null;
            fVar.g.handleProfiling = typedArrayObtainAttributes.getBoolean(4, false);
            fVar.g.functionalTest = typedArrayObtainAttributes.getBoolean(5, false);
            typedArrayObtainAttributes.recycle();
            if (fVar.g.targetPackage != null) {
                if (n(resources, xmlPullParser, attributeSet, fVar, strArr)) {
                    gVar.h.add(fVar);
                    return fVar;
                }
                this.b = -108;
                return null;
            }
            strArr[0] = "<instrumentation> does not specify targetPackage";
        }
        this.b = -108;
        return null;
    }

    /**
     * PackageParser.parsePackage(Resources, XmlResourceParser, int, String[]): parses the
     * manifest into a {@link g} (Package). Mirrors the AOSP 5.x algorithm the APK's port is
     */
    public final g s(Resources resources, XmlResourceParser xmlResourceParser, int i2, String[] strArr) throws XmlPullParserException, IOException {
        this.c = null;
        this.d = null;
        this.f = null;
        this.g = null;
        int type;
        do {
            type = xmlResourceParser.next();
        } while (type != XmlPullParser.START_TAG && type != XmlPullParser.END_DOCUMENT);
        String packageName = null;
        if (type != XmlPullParser.START_TAG) {
            strArr[0] = "No start tag found";
        } else if (!xmlResourceParser.getName().equals("manifest")) {
            strArr[0] = "No <manifest> tag";
        } else {
            String name = xmlResourceParser.getAttributeValue(null, "package");
            if (name == null || name.length() == 0) {
                strArr[0] = "<manifest> does not specify package";
            } else {
                String nameError = B(name, true);
                if (nameError != null && !"android".equals(name)) {
                    strArr[0] = "<manifest> specifies bad package name \"" + name + "\": " + nameError;
                } else {
                    packageName = name.intern();
                }
            }
        }
        if (packageName == null) {
            this.b = -106;
            return null;
        }
        g gVar = new g(packageName);
        TypedArray manifest = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifest);
        gVar.s = manifest.getInteger(1, 0);
        gVar.t = ncs(manifest, 2, 0);
        if (gVar.t != null) {
            gVar.t = gVar.t.intern();
        }
        String sharedUserId = ncs(manifest, 0, 0);
        if (sharedUserId != null && sharedUserId.length() > 0) {
            String nameError2 = B(sharedUserId, true);
            if (nameError2 != null && !"android".equals(packageName)) {
                strArr[0] = "<manifest> specifies bad sharedUserId name \"" + sharedUserId + "\": " + nameError2;
                this.b = -107;
                return null;
            }
            gVar.u = sharedUserId.intern();
            gVar.v = manifest.getResourceId(3, 0);
        }
        gVar.z = manifest.getInteger(4, -1);
        setHiddenInt(gVar.a, "installLocation", gVar.z);
        if ((i2 & 32) != 0) {
            gVar.a.flags |= ApplicationInfo.FLAG_EXTERNAL_STORAGE;
        }
        int supportsSmallScreens = 1;
        int supportsNormalScreens = 1;
        int supportsLargeScreens = 1;
        int supportsXLargeScreens = 1;
        int resizeable = 1;
        int anyDensity = 1;
        int outerDepth = xmlResourceParser.getDepth();
        boolean foundApp = false;
        while (true) {
            type = xmlResourceParser.next();
            if (type == XmlPullParser.END_DOCUMENT || (type == XmlPullParser.END_TAG && xmlResourceParser.getDepth() <= outerDepth)) {
                break;
            }
            if (type == XmlPullParser.END_TAG || type == XmlPullParser.TEXT) {
                continue;
            }
            String tagName = xmlResourceParser.getName();
            if (tagName.equals("application")) {
                if (foundApp) {
                    com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
                    continue;
                }
                foundApp = true;
                if (!o(gVar, resources, xmlResourceParser, xmlResourceParser, i2, strArr)) {
                    return null;
                }
            } else if (tagName.equals("permission-group")) {
                if (w(gVar, resources, xmlResourceParser, xmlResourceParser, strArr) == null) {
                    return null;
                }
            } else if (tagName.equals("permission")) {
                if (v(gVar, resources, xmlResourceParser, xmlResourceParser, strArr) == null) {
                    return null;
                }
            } else if (tagName.equals("permission-tree")) {
                if (x(gVar, resources, xmlResourceParser, xmlResourceParser, strArr) == null) {
                    return null;
                }
            } else if (tagName.equals("uses-permission")) {
                TypedArray usesPermission = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifestUsesPermission);
                String permission = usesPermission.getNonResourceString(0);
                usesPermission.recycle();
                if (permission != null && !gVar.i.contains(permission)) {
                    gVar.i.add(permission.intern());
                }
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            } else if (tagName.equals("uses-configuration")) {
                ConfigurationInfo configurationInfo = new ConfigurationInfo();
                TypedArray usesConfiguration = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifestUsesConfiguration);
                configurationInfo.reqTouchScreen = usesConfiguration.getInt(0, 0);
                configurationInfo.reqKeyboardType = usesConfiguration.getInt(1, 0);
                if (usesConfiguration.getBoolean(2, false)) {
                    configurationInfo.reqInputFeatures |= ConfigurationInfo.INPUT_FEATURE_HARD_KEYBOARD;
                }
                configurationInfo.reqNavigation = usesConfiguration.getInt(3, 0);
                if (usesConfiguration.getBoolean(4, false)) {
                    configurationInfo.reqInputFeatures |= ConfigurationInfo.INPUT_FEATURE_FIVE_WAY_NAV;
                }
                usesConfiguration.recycle();
                gVar.j.add(configurationInfo);
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            } else if (tagName.equals("uses-feature")) {
                FeatureInfo featureInfo = new FeatureInfo();
                TypedArray usesFeature = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifestUsesFeature);
                featureInfo.name = usesFeature.getNonResourceString(0);
                if (featureInfo.name == null) {
                    featureInfo.reqGlEsVersion = usesFeature.getInt(1, 0);
                }
                if (usesFeature.getBoolean(2, true)) {
                    featureInfo.flags |= FeatureInfo.FLAG_REQUIRED;
                }
                usesFeature.recycle();
                if (gVar.y == null) {
                    gVar.y = new ArrayList();
                }
                gVar.y.add(featureInfo);
                if (featureInfo.name == null) {
                    ConfigurationInfo glConfiguration = new ConfigurationInfo();
                    glConfiguration.reqGlEsVersion = featureInfo.reqGlEsVersion;
                    gVar.j.add(glConfiguration);
                }
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            } else if (tagName.equals("uses-sdk")) {
                if (i > 0) {
                    TypedArray usesSdk = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifestUsesSdk);
                    int minVersion = 0;
                    String minCode = null;
                    int targetVersion = 0;
                    String targetCode = null;
                    TypedValue value = usesSdk.peekValue(0);
                    if (value != null) {
                        if (value.type == TypedValue.TYPE_STRING && value.string != null) {
                            minCode = value.string.toString();
                            targetCode = minCode;
                        } else {
                            minVersion = value.data;
                            targetVersion = minVersion;
                        }
                    }
                    TypedValue target = usesSdk.peekValue(1);
                    if (target != null) {
                        if (target.type == TypedValue.TYPE_STRING && target.string != null) {
                            targetCode = target.string.toString();
                            minCode = targetCode;
                        } else {
                            targetVersion = target.data;
                        }
                    }
                    usesSdk.recycle();
                    if (minCode != null) {
                        if (!minCode.equals(j)) {
                            strArr[0] = j != null
                                    ? "Requires development platform " + minCode + " (current platform is " + j + ")"
                                    : "Requires development platform " + minCode + " but this is a release platform.";
                            this.b = -12;
                            return null;
                        }
                    } else if (minVersion > i) {
                        strArr[0] = "Requires newer sdk version #" + minVersion + " (current version is #" + i + ")";
                        this.b = -12;
                        return null;
                    }
                    if (targetCode != null) {
                        if (!targetCode.equals(j)) {
                            strArr[0] = j != null
                                    ? "Requires development platform " + targetCode + " (current platform is " + j + ")"
                                    : "Requires development platform " + targetCode + " but this is a release platform.";
                            this.b = -12;
                            return null;
                        }
                        gVar.a.targetSdkVersion = 10000;
                    } else {
                        gVar.a.targetSdkVersion = targetVersion;
                    }
                }
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            } else if (tagName.equals("supports-screens")) {
                TypedArray supportsScreens = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifestSupportsScreens);
                gVar.a.requiresSmallestWidthDp = supportsScreens.getInteger(6, 0);
                gVar.a.compatibleWidthLimitDp = supportsScreens.getInteger(7, 0);
                gVar.a.largestWidthLimitDp = supportsScreens.getInteger(8, 0);
                supportsSmallScreens = supportsScreens.getInteger(1, supportsSmallScreens);
                supportsNormalScreens = supportsScreens.getInteger(2, supportsNormalScreens);
                supportsLargeScreens = supportsScreens.getInteger(3, supportsLargeScreens);
                supportsXLargeScreens = supportsScreens.getInteger(5, supportsXLargeScreens);
                resizeable = supportsScreens.getInteger(4, resizeable);
                anyDensity = supportsScreens.getInteger(0, anyDensity);
                supportsScreens.recycle();
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            } else if (tagName.equals("protected-broadcast")) {
                TypedArray protectedBroadcast = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifestProtectedBroadcast);
                String broadcast = protectedBroadcast.getNonResourceString(0);
                protectedBroadcast.recycle();
                if (broadcast != null && (i2 & 1) != 0) {
                    if (gVar.l == null) {
                        gVar.l = new ArrayList();
                    }
                    if (!gVar.l.contains(broadcast)) {
                        gVar.l.add(broadcast.intern());
                    }
                }
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            } else if (tagName.equals("instrumentation")) {
                if (p(gVar, resources, xmlResourceParser, xmlResourceParser, strArr) == null) {
                    return null;
                }
            } else if (tagName.equals("original-package")) {
                TypedArray originalPackage = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifestOriginalPackage);
                String original = ncs(originalPackage, 0, 0);
                if (!gVar.k.equals(original)) {
                    if (gVar.o == null) {
                        gVar.o = new ArrayList();
                    }
                    gVar.o.add(original);
                }
                originalPackage.recycle();
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            } else if (tagName.equals("adopt-permissions")) {
                TypedArray adoptPermissions = resources.obtainAttributes(xmlResourceParser, R.styleable.AndroidManifestOriginalPackage);
                String adopt = ncs(adoptPermissions, 0, 0);
                adoptPermissions.recycle();
                if (adopt != null) {
                    if (gVar.p == null) {
                        gVar.p = new ArrayList();
                    }
                    gVar.p.add(adopt);
                }
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            } else {
                // uses-gl-texture, compatible-screens, eat-comment and unknown tags are skipped.
                com.virtualapppubg.internal.z2.a.b1(xmlResourceParser);
            }
        }
        if (!foundApp && gVar.h.size() == 0) {
            strArr[0] = "<manifest> does not contain an <application> or <instrumentation>";
            this.b = -109;
        }
        StringBuilder implicitPermissions = null;
        for (NewPermissionInfo newPermission : h) {
            if (gVar.a.targetSdkVersion >= newPermission.sdkVersion) {
                break;
            }
            if (!gVar.i.contains(newPermission.name)) {
                if (implicitPermissions == null) {
                    implicitPermissions = new StringBuilder(128);
                    implicitPermissions.append(gVar.k);
                    implicitPermissions.append(": compat added ");
                } else {
                    implicitPermissions.append(' ');
                }
                implicitPermissions.append(newPermission.name);
                gVar.i.add(newPermission.name);
            }
        }
        int targetSdk = gVar.a.targetSdkVersion;
        if (supportsSmallScreens < 0 || (supportsSmallScreens > 0 && targetSdk >= 4)) {
            gVar.a.flags |= ApplicationInfo.FLAG_SUPPORTS_SMALL_SCREENS;
        }
        if (supportsNormalScreens != 0) {
            gVar.a.flags |= ApplicationInfo.FLAG_SUPPORTS_NORMAL_SCREENS;
        }
        if (supportsLargeScreens < 0 || (supportsLargeScreens > 0 && targetSdk >= 4)) {
            gVar.a.flags |= ApplicationInfo.FLAG_SUPPORTS_LARGE_SCREENS;
        }
        if (supportsXLargeScreens < 0 || (supportsXLargeScreens > 0 && targetSdk >= 9)) {
            gVar.a.flags |= ApplicationInfo.FLAG_SUPPORTS_XLARGE_SCREENS;
        }
        if (resizeable < 0 || (resizeable > 0 && targetSdk >= 4)) {
            gVar.a.flags |= ApplicationInfo.FLAG_RESIZEABLE_FOR_SCREENS;
        }
        if (anyDensity < 0 || (anyDensity > 0 && targetSdk >= 4)) {
            gVar.a.flags |= ApplicationInfo.FLAG_SUPPORTS_SCREEN_DENSITIES;
        }
        return gVar;
    }

    /** PackageParser.parsePackage(File, String, DisplayMetrics, int). */
    public final g t(File file, String str, DisplayMetrics displayMetrics, int i2) {
        this.b = 1;
        this.a = file.getPath();
        if (!file.isFile()) {
            this.b = -100;
            return null;
        }
        if (!file.getName().endsWith(".apk") && (i2 & 4) != 0) {
            this.b = -100;
            return null;
        }
        AssetManager assetManager = null;
        Resources resources = null;
        XmlResourceParser parser = null;
        boolean assetError = true;
        try {
            assetManager = AssetManager.class.getDeclaredConstructor().newInstance();
            int cookie = (Integer) AssetManager.class.getMethod("addAssetPath", String.class).invoke(assetManager, this.a);
            if (cookie != 0) {
                resources = new Resources(assetManager, displayMetrics, null);
                setLegacyConfiguration(assetManager);
                try {
                    parser = assetManager.openXmlResourceParser(cookie, "AndroidManifest.xml");
                    assetError = false;
                } catch (Throwable unused) {
                }
            }
        } catch (Throwable unused2) {
        }
        if (assetError) {
            if (assetManager != null) {
                assetManager.close();
            }
            this.b = -101;
            return null;
        }
        g gVar;
        try {
            gVar = s(resources, parser, i2, new String[1]);
        } catch (Exception unused3) {
            this.b = -102;
            gVar = null;
        }
        parser.close();
        assetManager.close();
        if (gVar == null) {
            if (this.b == 1) {
                this.b = -108;
            }
            return null;
        }
        gVar.r = str;
        gVar.x = this.a;
        gVar.w = null;
        return gVar;
    }

    /** AssetManager.setConfiguration(..., Build.VERSION.RESOURCES_SDK_INT) - hidden, 17-argument N form. */
    private static void setLegacyConfiguration(AssetManager assetManager) {
        try {
            int resourcesSdk = Build.VERSION.class.getField("RESOURCES_SDK_INT").getInt(null);
            for (Method method : AssetManager.class.getDeclaredMethods()) {
                if ("setConfiguration".equals(method.getName()) && method.getParameterTypes().length == 17) {
                    method.setAccessible(true);
                    method.invoke(assetManager, 0, 0, null, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, resourcesSdk);
                    return;
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static Method sGetNonConfigurationString;

    /** ncs(TypedArray, int, int) is a hidden framework method. */
    public static String ncs(TypedArray typedArray, int i2, int i3) {
        try {
            if (sGetNonConfigurationString == null) {
                Method method = TypedArray.class.getDeclaredMethod("getNonConfigurationString", Integer.TYPE, Integer.TYPE);
                method.setAccessible(true);
                sGetNonConfigurationString = method;
            }
            return (String) sGetNonConfigurationString.invoke(typedArray, i2, i3);
        } catch (Throwable th) {
            return typedArray.getString(i2);
        }
    }

    /** Sets a hidden int field of ApplicationInfo (installLocation, enabledSetting). */
    static void setHiddenInt(ApplicationInfo applicationInfo, String str, int i2) {
        try {
            Field field = ApplicationInfo.class.getDeclaredField(str);
            field.setAccessible(true);
            field.setInt(applicationInfo, i2);
        } catch (Throwable unused) {
        }
    }

    /** ApplicationInfo.disableCompatibilityMode() is a hidden framework method. */
    static void disableCompatibilityMode(ApplicationInfo applicationInfo) {
        try {
            Method method = ApplicationInfo.class.getDeclaredMethod("disableCompatibilityMode");
            method.setAccessible(true);
            method.invoke(applicationInfo);
        } catch (Throwable unused) {
            applicationInfo.flags |= ApplicationInfo.FLAG_SUPPORTS_LARGE_SCREENS | ApplicationInfo.FLAG_SUPPORTS_NORMAL_SCREENS
                    | ApplicationInfo.FLAG_SUPPORTS_SMALL_SCREENS | ApplicationInfo.FLAG_RESIZEABLE_FOR_SCREENS
                    | ApplicationInfo.FLAG_SUPPORTS_SCREEN_DENSITIES | ApplicationInfo.FLAG_SUPPORTS_XLARGE_SCREENS;
        }
    }

    /** PackageParser.NewPermissionInfo. */
    public static final class NewPermissionInfo {
        public final String name;
        public final int sdkVersion;

        public NewPermissionInfo(String name, int sdkVersion) {
            this.name = name;
            this.sdkVersion = sdkVersion;
        }
    }

    public final j v(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, String[] strArr) throws XmlPullParserException, IOException {
        j jVar = new j(gVar);
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestPermission);
        if (u(gVar, jVar.g, strArr, "<permission>", typedArrayObtainAttributes, 6)) {
            jVar.g.group = typedArrayObtainAttributes.getNonResourceString(4);
            PermissionInfo permissionInfo = jVar.g;
            String str = permissionInfo.group;
            if (str != null) {
                permissionInfo.group = str.intern();
            }
            jVar.g.descriptionRes = typedArrayObtainAttributes.getResourceId(5, 0);
            jVar.g.protectionLevel = typedArrayObtainAttributes.getInt(3, 0);
            typedArrayObtainAttributes.recycle();
            if (jVar.g.protectionLevel != -1) {
                if (n(resources, xmlPullParser, attributeSet, jVar, strArr)) {
                    gVar.b.add(jVar);
                    return jVar;
                }
                this.b = -108;
                return null;
            }
            strArr[0] = "<permission> does not specify protectionLevel";
        } else {
            typedArrayObtainAttributes.recycle();
        }
        this.b = -108;
        return null;
    }

    public final k w(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, String[] strArr) throws XmlPullParserException, IOException {
        k kVar = new k(gVar);
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestPermissionGroup);
        if (!u(gVar, kVar.g, strArr, "<permission-group>", typedArrayObtainAttributes, 5)) {
            typedArrayObtainAttributes.recycle();
            this.b = -108;
            return null;
        }
        kVar.g.descriptionRes = typedArrayObtainAttributes.getResourceId(4, 0);
        typedArrayObtainAttributes.recycle();
        if (n(resources, xmlPullParser, attributeSet, kVar, strArr)) {
            gVar.c.add(kVar);
            return kVar;
        }
        this.b = -108;
        return null;
    }

    public final j x(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, String[] strArr) throws XmlPullParserException, IOException {
        j jVar = new j(gVar);
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestPermissionTree);
        boolean zU = u(gVar, jVar.g, strArr, "<permission-tree>", typedArrayObtainAttributes, 3);
        typedArrayObtainAttributes.recycle();
        if (!zU) {
            this.b = -108;
            return null;
        }
        int iIndexOf = jVar.g.name.indexOf(46);
        if (iIndexOf > 0) {
            iIndexOf = jVar.g.name.indexOf(46, iIndexOf + 1);
        }
        if (iIndexOf < 0) {
            strArr[0] = "<permission-tree> name has less than three segments: " + jVar.g.name;
            this.b = -108;
            return null;
        }
        PermissionInfo permissionInfo = jVar.g;
        permissionInfo.descriptionRes = 0;
        permissionInfo.protectionLevel = 0;
        if (n(resources, xmlPullParser, attributeSet, jVar, strArr)) {
            gVar.b.add(jVar);
            return jVar;
        }
        this.b = -108;
        return null;
    }

    public final l y(g gVar, Resources resources, XmlPullParser xmlPullParser, AttributeSet attributeSet, int i2, String[] strArr) throws XmlPullParserException, IOException {
        TypedArray typedArrayObtainAttributes = resources.obtainAttributes(attributeSet, R.styleable.AndroidManifestProvider);
        if (this.g == null) {
            h hVar = new h(gVar, strArr, 2, 0, 1, 15, 8, 14, 6);
            this.g = hVar;
            hVar.g = "<provider>";
        }
        h hVar2 = this.g;
        hVar2.h = typedArrayObtainAttributes;
        hVar2.l = i2;
        l lVar = new l(hVar2, new ProviderInfo());
        if (strArr[0] != null) {
            typedArrayObtainAttributes.recycle();
            return null;
        }
        lVar.g.exported = typedArrayObtainAttributes.getBoolean(7, true);
        String nonConfigurationString = ncs(typedArrayObtainAttributes, 10, 0);
        String nonConfigurationString2 = ncs(typedArrayObtainAttributes, 3, 0);
        String nonConfigurationString3 = ncs(typedArrayObtainAttributes, 4, 0);
        if (nonConfigurationString3 == null) {
            nonConfigurationString3 = nonConfigurationString2;
        }
        if (nonConfigurationString3 == null) {
            lVar.g.readPermission = gVar.a.permission;
        } else {
            lVar.g.readPermission = nonConfigurationString3.length() > 0 ? nonConfigurationString3.intern() : null;
        }
        String nonConfigurationString4 = ncs(typedArrayObtainAttributes, 5, 0);
        if (nonConfigurationString4 != null) {
            nonConfigurationString2 = nonConfigurationString4;
        }
        if (nonConfigurationString2 == null) {
            lVar.g.writePermission = gVar.a.permission;
        } else {
            lVar.g.writePermission = nonConfigurationString2.length() > 0 ? nonConfigurationString2.intern() : null;
        }
        lVar.g.grantUriPermissions = typedArrayObtainAttributes.getBoolean(13, false);
        lVar.g.multiprocess = typedArrayObtainAttributes.getBoolean(9, false);
        lVar.g.initOrder = typedArrayObtainAttributes.getInt(12, 0);
        typedArrayObtainAttributes.recycle();
        if (nonConfigurationString == null) {
            strArr[0] = "<provider> does not incude authorities attribute";
            return null;
        }
        lVar.g.authority = nonConfigurationString.intern();
        if (z(resources, xmlPullParser, attributeSet, lVar, strArr)) {
            return lVar;
        }
        return null;
    }
}
