package android.util;

/** Compile-time stub of the hidden framework class (not packaged). */
public abstract class Singleton<T> {
    private T mInstance;

    protected abstract T create();

    public final T get() {
        throw new RuntimeException("Stub!");
    }
}
