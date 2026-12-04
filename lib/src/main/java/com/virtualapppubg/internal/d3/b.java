package com.virtualapppubg.internal.d3;

import android.os.IBinder;
import java.util.Iterator;
import java.util.LinkedList;

/** Real name: ActivityStack (VActivityManagerService). */

public final class b {
    public final LinkedList<c> a = new LinkedList<>();

    public final a a(IBinder iBinder) {
        synchronized (this.a) {
            try {
                Iterator it = this.a.iterator();
                while (it.hasNext()) {
                    a aVar = (a) ((c) it.next()).b.get(iBinder);
                    if (aVar != null) {
                        return aVar;
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public final c b(int i) {
        synchronized (this.a) {
            try {
                for (c cVar : this.a) {
                    if (cVar.d == i) {
                        return cVar;
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public final c c(IBinder iBinder) {
        synchronized (this.a) {
            try {
                for (c cVar : this.a) {
                    if (((a) cVar.b.get(iBinder)) != null) {
                        return cVar;
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public final c d(String str) {
        synchronized (this.a) {
            try {
                for (c cVar : this.a) {
                    if (str.equals(cVar.c)) {
                        return cVar;
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public final c e(int i, String str) {
        if (str == null) {
            return null;
        }
        synchronized (this.a) {
            try {
                for (c cVar : this.a) {
                    if (cVar.e == i && cVar.a(str)) {
                        return cVar;
                    }
                }
                return null;
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
