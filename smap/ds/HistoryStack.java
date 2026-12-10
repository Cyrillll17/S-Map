package smap.ds;

/**
 * Custom LIFO stack (written by the group). It is built on top of the group's
 * own DynamicArray, so the top of the stack is the last element of the array.
 *
 * In S-Map the stack stores the screens the user opened, so the "Back" button
 * returns to the previous screen (navigation history). It is NOT used for undo.
 */
public class HistoryStack<T> {

    private final DynamicArray<T> items = new DynamicArray<>();

    /** O(1) amortized (O(n) only when the backing array grows). */
    public void push(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot push a null item.");
        }
        items.add(item);
    }

    /** Removes and returns the top. O(1). Throws on an empty stack (underflow). */
    public T pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack underflow: the history is empty.");
        }
        return items.removeLast();
    }

    /** Returns the top without removing it. O(1). */
    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty: nothing to peek.");
        }
        return items.get(items.size() - 1);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public void clear() {
        items.clear();
    }
}
