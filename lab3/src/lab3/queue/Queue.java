package lab3.queue;

public interface Queue<T> {
    void enqueue(T item);

    T dequeue();

    int size();

    default boolean isEmpty() {
        return size() == 0;
    }

    default boolean isFull() {
        return false;
    }
}
