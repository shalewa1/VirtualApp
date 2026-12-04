package com.virtualapppubg.internal.z2;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/**
 * jOOR-style reflection helper ("Reflect"): {@code a} is the wrapped object (or class when
 * {@code b} is true).
 */
public final class b {
    public final Object a;
    public final boolean b;

    public b(Class cls) {
        this.a = cls;
        this.b = true;
    }

    public b(Object obj) {
        this.a = obj;
        this.b = false;
    }

    public static <T extends AccessibleObject> T a(T accessibleObject) {
        if (accessibleObject == null) {
            return null;
        }
        if (accessibleObject instanceof Member) {
            Member member = (Member) accessibleObject;
            if (Modifier.isPublic(member.getModifiers()) && Modifier.isPublic(member.getDeclaringClass().getModifiers())) {
                return accessibleObject;
            }
        }
        if (!accessibleObject.isAccessible()) {
            accessibleObject.setAccessible(true);
        }
        return accessibleObject;
    }

    public static boolean g(Class[] clsArr, Class[] clsArr2) {
        if (clsArr.length != clsArr2.length) {
            return false;
        }
        for (int i = 0; i < clsArr2.length; i++) {
            if (clsArr2[i] != a.class && !q(clsArr[i]).isAssignableFrom(q(clsArr2[i]))) {
                return false;
            }
        }
        return true;
    }

    public static b h(Class cls) {
        return new b(cls);
    }

    public static b i(Object obj) {
        return new b(obj);
    }

    public static b j(Object obj, Method method, Object... objArr) {
        try {
            a(method);
            if (method.getReturnType() != Void.TYPE) {
                return new b(method.invoke(obj, objArr));
            }
            method.invoke(obj, objArr);
            return new b(obj);
        } catch (Exception e) {
            throw new c(e);
        }
    }

    public static b k(String str) {
        try {
            return new b((Class) Class.forName(str));
        } catch (Exception e) {
            throw new c(e);
        }
    }

    public static b l(Constructor constructor, Object... objArr) {
        try {
            return new b(a(constructor).newInstance(objArr));
        } catch (Exception e) {
            throw new c(e);
        }
    }

    public static Class[] p(Object... objArr) {
        Class[] clsArr = new Class[objArr.length];
        for (int i = 0; i < objArr.length; i++) {
            Object obj = objArr[i];
            clsArr[i] = obj == null ? a.class : obj.getClass();
        }
        return clsArr;
    }

    public static Class q(Class cls) {
        if (cls == null) {
            return null;
        }
        if (!cls.isPrimitive()) {
            return cls;
        }
        if (Boolean.TYPE == cls) {
            return Boolean.class;
        }
        if (Integer.TYPE == cls) {
            return Integer.class;
        }
        if (Long.TYPE == cls) {
            return Long.class;
        }
        if (Short.TYPE == cls) {
            return Short.class;
        }
        if (Byte.TYPE == cls) {
            return Byte.class;
        }
        if (Double.TYPE == cls) {
            return Double.class;
        }
        if (Float.TYPE == cls) {
            return Float.class;
        }
        if (Character.TYPE == cls) {
            return Character.class;
        }
        return Void.TYPE == cls ? Void.class : cls;
    }

    /** Calls method {@code str} (exact signature first, then the most similar one). */
    public final b b(String str, Object... objArr) {
        Object obj = this.a;
        Class[] clsArrP = p(objArr);
        try {
            return j(obj, exactMethod(str, clsArrP), objArr);
        } catch (NoSuchMethodException unused) {
            try {
                return j(obj, n(str, clsArrP), objArr);
            } catch (NoSuchMethodException e) {
                throw new c(e);
            }
        }
    }

    private Method exactMethod(String str, Class[] clsArr) throws NoSuchMethodException {
        Class type = o();
        try {
            return type.getMethod(str, clsArr);
        } catch (NoSuchMethodException e) {
            do {
                try {
                    return type.getDeclaredMethod(str, clsArr);
                } catch (NoSuchMethodException unused) {
                    type = type.getSuperclass();
                }
            } while (type != null);
            throw new NoSuchMethodException();
        }
    }

    public final b c(Object... objArr) {
        Class<?>[] clsArrP = p(objArr);
        try {
            return l(o().getDeclaredConstructor(clsArrP), objArr);
        } catch (NoSuchMethodException e) {
            for (Constructor<?> constructor : o().getDeclaredConstructors()) {
                if (g(constructor.getParameterTypes(), clsArrP)) {
                    return l(constructor, objArr);
                }
            }
            throw new c(e);
        }
    }

    public final Field d(String str) {
        Class clsO = o();
        try {
            return clsO.getField(str);
        } catch (NoSuchFieldException e) {
            do {
                try {
                    return a(clsO.getDeclaredField(str));
                } catch (NoSuchFieldException unused) {
                    clsO = clsO.getSuperclass();
                }
            } while (clsO != null);
            throw new c(e);
        }
    }

    public final Object e() {
        return this.a;
    }

    public final boolean equals(Object obj) {
        if (obj instanceof b) {
            if (this.a.equals(((b) obj).a)) {
                return true;
            }
        }
        return false;
    }

    public final Object f(String str) {
        Object obj = this.a;
        try {
            return d(str).get(obj);
        } catch (Exception e) {
            throw new c(obj.getClass().getName(), e);
        }
    }

    public final int hashCode() {
        return this.a.hashCode();
    }

    public final void m(String str, Object obj) {
        try {
            Field fieldD = d(str);
            fieldD.setAccessible(true);
            Object obj2 = this.a;
            if (obj instanceof b) {
                obj = ((b) obj).a;
            }
            fieldD.set(obj2, obj);
        } catch (Exception e) {
            throw new c(e);
        }
    }

    public final Method n(String str, Class[] clsArr) throws NoSuchMethodException {
        Class clsO = o();
        for (Method method : clsO.getMethods()) {
            if (method.getName().equals(str) && g(method.getParameterTypes(), clsArr)) {
                return method;
            }
        }
        do {
            for (Method method2 : clsO.getDeclaredMethods()) {
                if (method2.getName().equals(str) && g(method2.getParameterTypes(), clsArr)) {
                    return method2;
                }
            }
            clsO = clsO.getSuperclass();
        } while (clsO != null);
        throw new NoSuchMethodException("No similar method " + str + " with params " + Arrays.toString(clsArr) + " could be found on type " + o() + ".");
    }

    public final Class o() {
        boolean z = this.b;
        Object obj = this.a;
        return z ? (Class) obj : obj.getClass();
    }

    public final String toString() {
        return this.a.toString();
    }
}
