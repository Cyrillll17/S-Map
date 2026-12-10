package smap.ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Custom FIFO queue built from singly linked nodes (written by the group).
 * It replaced the java.util.LinkedList queue used in the Prelim prototype.
 *
 * Only two operations change the order: enqueue at the REAR and dequeue at the
 * FRONT. There is no insertion or removal in the middle, so the arrival order
 * of service requests is always kept.
 *
 * Also used by the breadth-first search (BFS) in RouteFinder.
 */
public class LinkedQueue<T> implements Iterable<T> {

    private static final class Node<T> {
        private final T value;
        private Node<T> next;

        private Node(T value) {
            this.value = value;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    /** Adds at the rear. O(1) in every case because a rear pointer is kept. */
    public void enqueue(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Cannot enqueue a null item.");
        }
        Node<T> node = new Node<>(value);
        if (rear == null) {
            front = rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    /** Removes from the front. O(1). Throws on an empty queue (underflow). */
    public T dequeue() {
        if (front == null) {
            throw new IllegalStateException("Queue underflow: there is no request to serve.");
        }
        T value = front.value;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return value;
    }

    /** Looks at the front without removing it. O(1). */
    public T peek() {
        if (front == null) {
            throw new IllegalStateException("Queue is empty.");
        }
        return front.value;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    /** Front-to-rear traversal (read only). O(n). */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = front;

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
