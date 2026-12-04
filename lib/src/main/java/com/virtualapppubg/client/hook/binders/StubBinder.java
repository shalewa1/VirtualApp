package com.virtualapppubg.client.hook.binders;

import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import android.util.Pair;
import java.io.FileDescriptor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public abstract class StubBinder implements IBinder {
    private IBinder mBase;
    private ClassLoader mClassLoader;
    private IInterface mInterface;

    public StubBinder(ClassLoader classLoader, IBinder iBinder) {
        this.mClassLoader = classLoader;
        this.mBase = iBinder;
    }

    private Pair<Class<?>, IInterface> getStubInterface(IBinder iBinder, StackTraceElement[] stackTraceElementArr) {
        IInterface iInterface;
        for (int i = 1; i < stackTraceElementArr.length; i++) {
            StackTraceElement stackTraceElement = stackTraceElementArr[i];
            if (!stackTraceElement.isNativeMethod()) {
                try {
                    Method declaredMethod = this.mClassLoader.loadClass(stackTraceElement.getClassName()).getDeclaredMethod(stackTraceElement.getMethodName(), IBinder.class);
                    if ((declaredMethod.getModifiers() & 8) != 0) {
                        declaredMethod.setAccessible(true);
                        Class<?> returnType = declaredMethod.getReturnType();
                        if (returnType.isInterface() && IInterface.class.isAssignableFrom(returnType) && (iInterface = (IInterface) declaredMethod.invoke(null, iBinder)) != null) {
                            return new Pair<>(returnType, iInterface);
                        }
                    } else {
                        continue;
                    }
                } catch (Exception unused) {
                    continue;
                }
            }
        }
        return null;
    }

    public abstract InvocationHandler createHandler(Class<?> cls, IInterface iInterface);

    @Override // android.os.IBinder
    public void dump(FileDescriptor fileDescriptor, String[] strArr) throws RemoteException {
        this.mBase.dump(fileDescriptor, strArr);
    }

    @Override // android.os.IBinder
    public void dumpAsync(FileDescriptor fileDescriptor, String[] strArr) throws RemoteException {
        this.mBase.dumpAsync(fileDescriptor, strArr);
    }

    public IBinder getBaseBinder() {
        return this.mBase;
    }

    public IBinder getExtension() {
        IBinder iBinder = this.mBase;
        if (iBinder == null) {
            return null;
        }
        try {
            return (IBinder) iBinder.getClass().getMethod("getExtension", new Class[0]).invoke(this.mBase, new Object[0]);
        } catch (Throwable unused) {
            return null;
        }
    }

    @Override // android.os.IBinder
    public String getInterfaceDescriptor() throws RemoteException {
        return this.mBase.getInterfaceDescriptor();
    }

    @Override // android.os.IBinder
    public boolean isBinderAlive() {
        return this.mBase.isBinderAlive();
    }

    @Override // android.os.IBinder
    public void linkToDeath(IBinder.DeathRecipient deathRecipient, int i) throws RemoteException {
        this.mBase.linkToDeath(deathRecipient, i);
    }

    @Override // android.os.IBinder
    public boolean pingBinder() {
        return this.mBase.pingBinder();
    }

    @Override // android.os.IBinder
    public IInterface queryLocalInterface(String str) {
        StackTraceElement[] stackTrace;
        if (this.mInterface == null && (stackTrace = Thread.currentThread().getStackTrace()) != null && stackTrace.length > 1) {
            Pair<Class<?>, IInterface> stubInterface = getStubInterface(this.mBase, stackTrace);
            if (stubInterface == null) {
                return null;
            }
            this.mInterface = (IInterface) Proxy.newProxyInstance(this.mClassLoader, new Class[]{(Class) stubInterface.first}, createHandler((Class) stubInterface.first, (IInterface) stubInterface.second));
        }
        return this.mInterface;
    }

    @Override // android.os.IBinder
    public boolean transact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
        return this.mBase.transact(i, parcel, parcel2, i2);
    }

    @Override // android.os.IBinder
    public boolean unlinkToDeath(IBinder.DeathRecipient deathRecipient, int i) {
        return this.mBase.unlinkToDeath(deathRecipient, i);
    }
}
