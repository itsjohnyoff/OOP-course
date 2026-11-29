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
            // Reversing the stack puts the oldest car on top.
            while (!incoming.isEmpty()) {
                outgoing.add(incoming.removeLast());
            }
        }
        return outgoing.isEmpty() ? null : outgoing.removeLast();
    }

    @Override
    public int size() {
        return incoming.size() + outgoing.size();
    }
}
