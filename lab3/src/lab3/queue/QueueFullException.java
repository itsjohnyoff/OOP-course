package lab3.queue;

public class QueueFullException extends IllegalStateException {
    public QueueFullException(int capacity) {
        super("Queue is full (capacity " + capacity + ")");
    }
}
