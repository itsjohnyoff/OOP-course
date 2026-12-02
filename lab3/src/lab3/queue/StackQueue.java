package lab3.queue;

import java.util.ArrayList;
import java.util.Objects;

public class StackQueue<T> implements Queue<T> {
    private final ArrayList<T> incoming = new ArrayList<>();
    private final ArrayList<T> outgoing = new ArrayList<>();

    @Override
    public void enqueue(T item) {
        incoming.add(Objects.requireNonNull(item));
    }

    @Override
    public T dequeue() {
        if (outgoing.isEmpty()) {
            // reverse the stack so the oldest item comes out first
            while (!incoming.isEmpty()) {
                outgoing.add(incoming.removeLast());
            }
        }
        return outgoing.isEmpty() ? null : outgoing.removeLast();
    }

    @Override
    public int size() {
        // waiting items can be in either stack
        return incoming.size() + outgoing.size();
    }
}
