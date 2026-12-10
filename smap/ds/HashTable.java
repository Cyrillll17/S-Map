package smap.ds;

/**
 * Custom hash table with separate chaining (written by the group).
 *
 * Keys are Strings. Before hashing, a key is "normalized": trimmed, changed to
 * lower case, and repeated spaces are reduced to one space. So "Registrar",
 * " registrar " and "REGISTRAR" are the same key.
 *
 * Hash function: polynomial rolling hash  h = h * 31 + c  for every character,
 * then index = (h & 0x7fffffff) % capacity.
 *
 * Collision handling: each bucket is a singly linked chain of entries.
 * Load factor = size / capacity. When it would go above 0.75, the table grows to
 * (2 * capacity + 1) buckets and every entry is rehashed.
 *
 * Used in S-Map for: (1) the campus directory index (location / office name ->
 * record), (2) graph vertex lookup (location id -> vertex index), and
 * (3) duplicate checking of pending service requests.
 */
public class HashTable<V> {

    public static final int DEFAULT_CAPACITY = 8;
    public static final double MAX_LOAD_FACTOR = 0.75;

    private static final class Entry<V> {
        private final String key;
        private V value;
        private Entry<V> next;

        private Entry(String key, V value, Entry<V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<V>[] buckets;
    private int size;
    private int collisionCount;  // inserts that landed in a bucket that already had entries
    private int rehashCount;

    public HashTable() {
        this(DEFAULT_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    public HashTable(int initialCapacity) {
        if (initialCapacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        buckets = (Entry<V>[]) new Entry[initialCapacity];
    }

    /** Lower-case, trimmed, single-spaced version of a key. */
    public static String normalize(String key) {
        if (key == null) {
            return "";
        }
        return key.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    /** Polynomial rolling hash (base 31) of the normalized key. */
    public static int hashCodeOf(String normalizedKey) {
        int h = 0;
        for (int i = 0; i < normalizedKey.length(); i++) {
            h = 31 * h + normalizedKey.charAt(i);
        }
        return h;
    }

    /** Bucket index of a key for the current capacity. */
    public int bucketIndex(String key) {
        return indexFor(normalize(key), buckets.length);
    }

    private static int indexFor(String normalizedKey, int capacity) {
        return (hashCodeOf(normalizedKey) & 0x7fffffff) % capacity;
    }

    /**
     * Inserts a new key or updates the value of an existing key.
     * Expected O(1); worst case O(n) when many keys share one bucket.
     * @return true if a new key was added, false if an existing key was updated
     */
    public boolean put(String key, V value) {
        String k = requireKey(key);
        int index = indexFor(k, buckets.length);
        for (Entry<V> e = buckets[index]; e != null; e = e.next) {
            if (e.key.equals(k)) {
                e.value = value;          // update
                return false;
            }
        }
        if ((size + 1) > MAX_LOAD_FACTOR * buckets.length) {
            rehash();
            index = indexFor(k, buckets.length);
        }
        if (buckets[index] != null) {
            collisionCount++;
        }
        buckets[index] = new Entry<>(k, value, buckets[index]); // insert at chain head
        size++;
        return true;
    }

    /** Returns the value or null if the key is missing. Expected O(1). */
    public V get(String key) {
        String k = normalize(key);
        if (k.isEmpty()) {
            return null;
        }
        for (Entry<V> e = buckets[indexFor(k, buckets.length)]; e != null; e = e.next) {
            if (e.key.equals(k)) {
                return e.value;
            }
        }
        return null;
    }

    public boolean containsKey(String key) {
        String k = normalize(key);
        if (k.isEmpty()) {
            return false;
        }
        for (Entry<V> e = buckets[indexFor(k, buckets.length)]; e != null; e = e.next) {
            if (e.key.equals(k)) {
                return true;
            }
        }
        return false;
    }

    /** Removes a key. Expected O(1). @return the removed value or null */
    public V remove(String key) {
        String k = normalize(key);
        if (k.isEmpty()) {
            return null;
        }
        int index = indexFor(k, buckets.length);
        Entry<V> previous = null;
        for (Entry<V> e = buckets[index]; e != null; previous = e, e = e.next) {
            if (e.key.equals(k)) {
                if (previous == null) {
                    buckets[index] = e.next;
                } else {
                    previous.next = e.next;
                }
                size--;
                return e.value;
            }
        }
        return null;
    }

    /** Grows the table and re-inserts every entry. O(n + m). */
    @SuppressWarnings("unchecked")
    private void rehash() {
        Entry<V>[] old = buckets;
        buckets = (Entry<V>[]) new Entry[old.length * 2 + 1];
        for (Entry<V> head : old) {
            for (Entry<V> e = head; e != null; e = e.next) {
                int index = indexFor(e.key, buckets.length);
                buckets[index] = new Entry<>(e.key, e.value, buckets[index]);
            }
        }
        rehashCount++;
    }

    private static String requireKey(String key) {
        String k = normalize(key);
        if (k.isEmpty()) {
            throw new IllegalArgumentException("The key must not be empty.");
        }
        return k;
    }

    /** All keys in bucket order. O(n + m). */
    public DynamicArray<String> keys() {
        DynamicArray<String> list = new DynamicArray<>(Math.max(1, size));
        for (Entry<V> head : buckets) {
            for (Entry<V> e = head; e != null; e = e.next) {
                list.add(e.key);
            }
        }
        return list;
    }

    /** Number of entries stored in the bucket of a key (shows the collision chain). */
    public int chainLength(String key) {
        int count = 0;
        for (Entry<V> e = buckets[bucketIndex(key)]; e != null; e = e.next) {
            count++;
        }
        return count;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int capacity() {
        return buckets.length;
    }

    public double loadFactor() {
        return (double) size / buckets.length;
    }

    public int getCollisionCount() {
        return collisionCount;
    }

    public int getRehashCount() {
        return rehashCount;
    }

    /** Length of the longest chain (worst-case search cost right now). */
    public int longestChain() {
        int longest = 0;
        for (Entry<V> head : buckets) {
            int count = 0;
            for (Entry<V> e = head; e != null; e = e.next) {
                count++;
            }
            longest = Math.max(longest, count);
        }
        return longest;
    }
}
