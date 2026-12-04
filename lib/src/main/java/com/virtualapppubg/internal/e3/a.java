package com.virtualapppubg.internal.e3;

import java.util.AbstractSet;
import java.util.Iterator;

/** FastImmutableArraySet: a Set view over an array with a reusable iterator. */
/** Real name: FastImmutableArraySet. */
public final class a<T> extends AbstractSet<T> {
    public FastIterator<T> a;
    public final T[] b;

    public a(T[] objArr) {
        this.b = objArr;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.lang.Iterable, java.util.Set
    public final Iterator<T> iterator() {
        FastIterator<T> iterator = this.a;
        if (iterator != null) {
            iterator.index = 0;
            return iterator;
        }
        FastIterator<T> created = new FastIterator<>(this.b);
        this.a = created;
        return created;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.Set
    public final int size() {
        return this.b.length;
    }

    static final class FastIterator<T> implements Iterator<T> {
        private final T[] contents;
        int index;

        FastIterator(T[] contents) {
            this.contents = contents;
        }

        @Override // java.util.Iterator
        public boolean hasNext() {
            return this.index != this.contents.length;
        }

        @Override // java.util.Iterator
        public T next() {
            return this.contents[this.index++];
        }

        @Override // java.util.Iterator
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }
}
