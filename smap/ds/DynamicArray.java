package smap.ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Custom resizable array (written by the group, not java.util.ArrayList).
 *
 * size     = number of elements currently stored
 * capacity = length of the internal array (slots available before a resize)
 *
 * Used in S-Map for: the directory search history, the list of edges of each
 * graph vertex, the children of each tree node, and the served-request history.
 */
public class DynamicArray<T> implements Iterable<T> {

    private static final int DEFAULT_CAPACITY = 4;

    private Object[] data;
    private int size;
    private int resizeCount;   // how many times the array has grown (shown in tests/benchmarks)

    public DynamicArray() {
        this(DEFAULT_CAPACITY);
    }

    public DynamicArray(int initialCapacity) {
        if (initialCapacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        data = new Object[initialCapacity];
    }

    /** Adds at the end. Amortized O(1); O(n) on the call that triggers a resize. */
    public void add(T item) {
        if (size == data.length) {
            resize(data.length * 2);
        }
        data[size++] = item;
    }

    /** Inserts at a position and shifts the rest to the right. O(n). */
    public void insert(int index, T item) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index " + index + " is outside 0.." + size);
        }
        if (size == data.length) {
            resize(data.length * 2);
        }
        for (int i = size; i > index; i--) {
            data[i] = data[i - 1];
        }
        data[index] = item;
        size++;
    }

    /** Direct index access. O(1). */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) data[index];
    }

    /** Replaces the element at an index. O(1). */
    public void set(int index, T item) {
        checkIndex(index);
        data[index] = item;
    }

    /** Removes the element at an index and shifts the rest to the left. O(n). */
    @SuppressWarnings("unchecked")
    public T removeAt(int index) {
        checkIndex(index);
        T removed = (T) data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[--size] = null; // let the garbage collector reclaim the object
        return removed;
    }

    /** Removes the last element. O(1). */
    public T removeLast() {
        if (size == 0) {
            throw new NoSuchElementException("The array is empty.");
        }
        return removeAt(size - 1);
    }

    /** Linear search. O(n). */
    public int indexOf(T item) {
        for (int i = 0; i < size; i++) {
            if (item == null ? data[i] == null : item.equals(data[i])) {
                return i;
            }
        }
        return -1;
    }

    public boolean contains(T item) {
        return indexOf(item) >= 0;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return data.length;
    }

    public int getResizeCount() {
        return resizeCount;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** Creates a bigger array and copies every element. O(n). */
    private void resize(int newCapacity) {
        Object[] bigger = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            bigger[i] = data[i];
        }
        data = bigger;
        resizeCount++;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " is outside 0.." + (size - 1));
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int current = 0;

            @Override
            public boolean hasNext() {
                return current < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return (T) data[current++];
            }
        };
    }
}
