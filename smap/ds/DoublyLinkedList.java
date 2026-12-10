package smap.ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Custom doubly linked list (written by the group).
 *
 * In S-Map it stores a route that has ALREADY been computed by the graph
 * algorithm (Dijkstra or BFS). It does not compute routes by itself.
 * The prev/next links let the user step forward and backward through the
 * route with the "Next Step" and "Previous Step" buttons.
 */
public class DoublyLinkedList<T> implements Iterable<T> {

    /** One node of the list. */
    public static final class Node<T> {
        private final T value;
        private Node<T> prev;
        private Node<T> next;

        private Node(T value) {
            this.value = value;
        }

        public T getValue() {
            return value;
        }

        public Node<T> getPrev() {
            return prev;
        }

        public Node<T> getNext() {
            return next;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    /** O(1). Used when rebuilding a path from the destination back to the start. */
    public void addFirst(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) {
            head = tail = node;
        } else {
            node.next = head;
            head.prev = node;
            head = node;
        }
        size++;
    }

    /** O(1). */
    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }
        size++;
    }

    /** O(1). */
    public T removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("The list is empty.");
        }
        T value = head.value;
        head = head.next;
        if (head == null) {
            tail = null;
        } else {
            head.prev = null;
        }
        size--;
        return value;
    }

    /** O(1). */
    public T removeLast() {
        if (tail == null) {
            throw new NoSuchElementException("The list is empty.");
        }
        T value = tail.value;
        tail = tail.prev;
        if (tail == null) {
            head = null;
        } else {
            tail.next = null;
        }
        size--;
        return value;
    }

    /** Linear search. O(n). */
    public boolean contains(T value) {
        for (Node<T> n = head; n != null; n = n.next) {
            if (value == null ? n.value == null : value.equals(n.value)) {
                return true;
            }
        }
        return false;
    }

    public Node<T> getHeadNode() {
        return head;
    }

    public Node<T> getTailNode() {
        return tail;
    }

    public T getFirst() {
        if (head == null) {
            throw new NoSuchElementException("The list is empty.");
        }
        return head.value;
    }

    public T getLast() {
        if (tail == null) {
            throw new NoSuchElementException("The list is empty.");
        }
        return tail.value;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** Forward traversal as text, e.g. "A -> B -> C". O(n). */
    public String toForwardString(String separator) {
        StringBuilder sb = new StringBuilder();
        for (Node<T> n = head; n != null; n = n.next) {
            if (n != head) {
                sb.append(separator);
            }
            sb.append(n.value);
        }
        return sb.toString();
    }

    /** Backward traversal as text, e.g. "C -> B -> A". O(n). */
    public String toBackwardString(String separator) {
        StringBuilder sb = new StringBuilder();
        for (Node<T> n = tail; n != null; n = n.prev) {
            if (n != tail) {
                sb.append(separator);
            }
            sb.append(n.value);
        }
        return sb.toString();
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T value = current.value;
                current = current.next;
                return value;
            }
        };
    }
}
