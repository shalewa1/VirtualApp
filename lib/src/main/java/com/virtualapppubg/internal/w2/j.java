package com.virtualapppubg.internal.w2;

import android.content.pm.ParceledListSlice;
import android.os.Parcelable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/** Real name: ParceledListSliceCompat. */

public abstract class j {
    public static Object a(Method method, List list) {
        Class<?> cls;
        Class<?> cls2;
        if (list == null) {
            list = Collections.emptyList();
        }
        Class<?> returnType = method != null ? method.getReturnType() : null;
        if (returnType != null && !returnType.equals(Void.TYPE)) {
            if (List.class.isAssignableFrom(returnType)) {
                return list;
            }
            if (!returnType.equals(ParceledListSlice.class)) {
                try {
                    for (Constructor<?> constructor : returnType.getDeclaredConstructors()) {
                        Class<?>[] parameterTypes = constructor.getParameterTypes();
                        if (parameterTypes.length == 1 && ((cls2 = parameterTypes[0]) == List.class || cls2.isAssignableFrom(list.getClass()))) {
                            constructor.setAccessible(true);
                            return constructor.newInstance(list);
                        }
                    }
                    for (Method method2 : returnType.getDeclaredMethods()) {
                        if (Modifier.isStatic(method2.getModifiers()) && returnType.isAssignableFrom(method2.getReturnType())) {
                            Class<?>[] parameterTypes2 = method2.getParameterTypes();
                            if (parameterTypes2.length == 1 && ((cls = parameterTypes2[0]) == List.class || cls.isAssignableFrom(list.getClass()))) {
                                method2.setAccessible(true);
                                return method2.invoke(null, list);
                            }
                        }
                    }
                    for (Constructor<?> constructor2 : returnType.getDeclaredConstructors()) {
                        if (constructor2.getParameterTypes().length == 0) {
                            constructor2.setAccessible(true);
                            Object objNewInstance = constructor2.newInstance(new Object[0]);
                            for (Field field : returnType.getDeclaredFields()) {
                                if (List.class.isAssignableFrom(field.getType())) {
                                    field.setAccessible(true);
                                    field.set(objNewInstance, list);
                                    return objNewInstance;
                                }
                            }
                        }
                    }
                } catch (Throwable unused) {
                }
            }
        }
        return b(list);
    }

    public static Object b(List list) {
        if (list == null) {
            list = Collections.emptyList();
        }
        try {
            return new ParceledListSlice(list);
        } catch (Throwable unused) {
            try {
                try {
                    Constructor declaredConstructor = ParceledListSlice.class.getDeclaredConstructor(List.class);
                    declaredConstructor.setAccessible(true);
                    return declaredConstructor.newInstance(list);
                } catch (Throwable unused2) {
                    Constructor declaredConstructor2 = ParceledListSlice.class.getDeclaredConstructor(new Class[0]);
                    declaredConstructor2.setAccessible(true);
                    ParceledListSlice parceledListSlice = (ParceledListSlice) declaredConstructor2.newInstance(new Object[0]);
                    Method declaredMethod = ParceledListSlice.class.getDeclaredMethod("append", Parcelable.class);
                    declaredMethod.setAccessible(true);
                    Iterator it = list.iterator();
                    while (it.hasNext()) {
                        declaredMethod.invoke(parceledListSlice, (Parcelable) it.next());
                    }
                    try {
                        Method declaredMethod2 = ParceledListSlice.class.getDeclaredMethod("setLastSlice", Boolean.TYPE);
                        declaredMethod2.setAccessible(true);
                        declaredMethod2.invoke(parceledListSlice, Boolean.TRUE);
                    } catch (Throwable unused3) {
                    }
                    return parceledListSlice;
                }
            } catch (Throwable unused4) {
                return null;
            }
        }
    }

    public static List c(Object obj) {
        if (obj == null) {
            return new ArrayList();
        }
        if (obj instanceof List) {
            return (List) obj;
        }
        if (obj instanceof ParceledListSlice) {
            return ((ParceledListSlice) obj).getList();
        }
        try {
            try {
                return (List) obj.getClass().getMethod("getList", new Class[0]).invoke(obj, new Object[0]);
            } catch (Throwable unused) {
                return (List) obj.getClass().getMethod("getPackageInfos", new Class[0]).invoke(obj, new Object[0]);
            }
        } catch (Throwable unused2) {
            for (Method method : obj.getClass().getMethods()) {
                if (!Modifier.isStatic(method.getModifiers()) && List.class.isAssignableFrom(method.getReturnType()) && method.getParameterTypes().length == 0) {
                    try {
                        return (List) method.invoke(obj, new Object[0]);
                    } catch (Throwable unused3) {
                        continue;
                    }
                }
            }
            for (Field field : obj.getClass().getDeclaredFields()) {
                if (List.class.isAssignableFrom(field.getType())) {
                    try {
                        field.setAccessible(true);
                        Object obj2 = field.get(obj);
                        if (obj2 instanceof List) {
                            return (List) obj2;
                        }
                        continue;
                    } catch (Throwable unused4) {
                        continue;
                    }
                }
            }
            return new ArrayList();
        }
    }

    public static boolean d(Method method) {
        Class<?> returnType;
        return (method == null || (returnType = method.getReturnType()) == null || returnType.equals(Void.TYPE) || List.class.isAssignableFrom(returnType)) ? false : true;
    }
}
