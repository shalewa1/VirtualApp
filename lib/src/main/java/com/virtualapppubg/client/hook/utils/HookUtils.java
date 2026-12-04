package com.virtualapppubg.client.hook.utils;

import com.virtualapppubg.client.core.VirtualCore;
import com.virtualapppubg.internal.z2.a;

public class HookUtils {
    public static void replaceAppPkg(Object[] objArr) {
        if (objArr == null || objArr.length == 0) {
            return;
        }
        for (int i = 0; i < objArr.length; i++) {
            if ((objArr[i] instanceof String) && VirtualCore.getCore().isAppInstalled((String) objArr[i])) {
                objArr[i] = VirtualCore.getCore().getHostPkg();
                return;
            }
        }
    }

    public static String replaceFirstAppPkg(Object[] objArr) {
        int iM0;
        String str = null;
        if (objArr != null && objArr.length != 0 && (iM0 = a.m0(String.class, objArr)) != -1) {
            str = (String) objArr[iM0];
            if (VirtualCore.getCore().isAppInstalled(str)) {
                objArr[iM0] = VirtualCore.getCore().getHostPkg();
            }
        }
        return str;
    }

    public static void replaceLastAppPkg(Object[] objArr) {
        if (objArr == null || objArr.length == 0) {
            return;
        }
        int i = -1;
        if (!a.o0(objArr)) {
            for (int length = objArr.length; length > 0; length--) {
                Object obj = objArr[length - 1];
                if (obj != null && obj.getClass() == String.class) {
                    i = length - 1;
                    break;
                }
            }
        }
        if (i != -1 && VirtualCore.getCore().isAppInstalled((String) objArr[i])) {
            objArr[i] = VirtualCore.getCore().getHostPkg();
        }
    }

    /** Replaces the {@code sequence}-th String argument (1-based) if it names a virtual app. */
    public static void replaceSequenceAppPkg(Object[] objArr, int sequence) {
        if (objArr == null || objArr.length == 0) {
            return;
        }
        int i2 = -1;
        if (!a.o0(objArr)) {
            int position = -1;
            for (Object obj : objArr) {
                position++;
                if (obj != null && obj.getClass() == String.class) {
                    sequence--;
                    if (sequence <= 0) {
                        i2 = position;
                        break;
                    }
                }
            }
        }
        if (i2 != -1 && VirtualCore.getCore().isAppInstalled((String) objArr[i2])) {
            objArr[i2] = VirtualCore.getCore().getHostPkg();
        }
    }
}
