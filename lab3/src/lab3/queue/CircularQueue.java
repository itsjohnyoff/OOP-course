package lab3.queue;

import java.util.Objects;

public class CircularQueue<T> implements Queue<T> {
    private final Object[] items;
    private int front;
    private int size;

    public CircularQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive");
        }
        items = new Object[capacity];
    }

    @Override
    public void enqueue(T item) {
        if (isFull()) {
            throw new QueueFullException(items.length);
        }
        // wrap back to the start when the array ends
        int end = (front + size) % items.length;
        items[end] = Objects.requireNonNull(item);
        size++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            return null;
        }
        T item = (T) items[front];
        // release the item after taking it out of the queue
        items[front] = null;
        front = (front + 1) % items.length;
        size--;
        return item;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isFull() {
        return size == items.length;
    }
}
