package com.virtualapppubg.internal.e3;

import android.content.ComponentName;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageItemInfo;
import android.os.Bundle;
import android.util.TypedValue;
import java.util.ArrayList;

/** Real name: PackageParser.Component. */

public abstract class e {
    public final g a;
    public final ArrayList b;
    public final String c;
    public Bundle d;
    public ComponentName e;
    public String f;

    public e(g gVar) {
        this.a = gVar;
        this.b = null;
        this.c = null;
    }

    public final void a(StringBuilder sb) {
        // ComponentName.appendShortString (hidden).
        String packageName = this.a.a.packageName;
        String className = this.c;
        sb.append(packageName).append('/');
        if (className.startsWith(packageName) && className.length() > packageName.length() && className.charAt(packageName.length()) == '.') {
            sb.append(className, packageName.length(), className.length());
        } else {
            sb.append(className);
        }
    }

    public final ComponentName b() {
        ComponentName componentName = this.e;
        if (componentName != null) {
            return componentName;
        }
        String str = this.c;
        if (str != null) {
            this.e = new ComponentName(this.a.a.packageName, str);
        }
        return this.e;
    }

    public final String c() {
        String str = this.f;
        if (str != null) {
            return str;
        }
        ComponentName componentNameB = b();
        if (componentNameB != null) {
            this.f = componentNameB.flattenToShortString();
        }
        return this.f;
    }

    public e(h hVar, ComponentInfo componentInfo) {
        this((i) hVar, (PackageItemInfo) componentInfo);
        if (hVar.b[0] != null) {
            return;
        }
        int i = hVar.i;
        if (i != 0) {
            String nonConfigurationString = this.a.a.targetSdkVersion >= 8 ? n.ncs(hVar.h, i, 0) : hVar.h.getNonResourceString(i);
            ApplicationInfo applicationInfo = this.a.a;
            componentInfo.processName = n.e(applicationInfo.packageName, applicationInfo.processName, nonConfigurationString, hVar.l, null, hVar.b);
        }
        int i2 = hVar.j;
        if (i2 != 0) {
            componentInfo.descriptionRes = hVar.h.getResourceId(i2, 0);
        }
        componentInfo.enabled = hVar.h.getBoolean(hVar.k, true);
    }

    public e(i iVar, PackageItemInfo packageItemInfo) {
        g gVar = iVar.a;
        this.a = gVar;
        this.b = new ArrayList(0);
        String nonConfigurationString = n.ncs(iVar.h, iVar.c, 0);
        String[] strArr = iVar.b;
        if (nonConfigurationString != null) {
            String strC = n.c(gVar.a.packageName, nonConfigurationString, strArr);
            packageItemInfo.name = strC;
            if (strC == null) {
                this.c = null;
                strArr[0] = iVar.g + " does not have valid android:name";
                return;
            }
            this.c = strC;
            int resourceId = iVar.h.getResourceId(iVar.e, 0);
            if (resourceId != 0) {
                packageItemInfo.icon = resourceId;
                packageItemInfo.nonLocalizedLabel = null;
            }
            int resourceId2 = iVar.h.getResourceId(iVar.f, 0);
            if (resourceId2 != 0) {
                packageItemInfo.logo = resourceId2;
            }
            TypedValue typedValuePeekValue = iVar.h.peekValue(iVar.d);
            if (typedValuePeekValue != null) {
                int i = typedValuePeekValue.resourceId;
                packageItemInfo.labelRes = i;
                if (i == 0) {
                    packageItemInfo.nonLocalizedLabel = typedValuePeekValue.coerceToString();
                }
            }
            packageItemInfo.packageName = gVar.k;
            return;
        }
        this.c = null;
        strArr[0] = iVar.g + " does not specify android:name";
    }
}
