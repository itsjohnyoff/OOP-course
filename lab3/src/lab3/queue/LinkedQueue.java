package lab3.queue;

import java.util.Objects;

public class LinkedQueue<T> implements Queue<T> {
    private Node<T> first;
    private Node<T> last;
    private int size;

    @Override
    public void enqueue(T item) {
        Node<T> node = new Node<>(Objects.requireNonNull(item));
        if (last == null) {
            first = node;
        } else {
            last.next = node;
        }
        last = node;
        size++;
    }

    @Override
    public T dequeue() {
        if (first == null) {
            return null;
        }
        T item = first.value;
        first = first.next;
        if (first == null) {
            // when the queue empties clear the tail too
            last = null;
        }
        size--;
        return item;
    }

    @Override
    public int size() {
        return size;
    }

    private static class Node<T> {
        private final T value;
        private Node<T> next;

        private Node(T value) {
            this.value = value;
        }
    }
}
