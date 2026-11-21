import java.util.ArrayList;
import java.util.List;

public final class Memory {
    private final int capacity;
    private final List<Message> messages = new ArrayList<>();

    private Memory(int capacity) {
        this.capacity = capacity;
    }

    // Each tier creates a new memory object with an empty history
    public static Memory tier1() {
        return new Memory(2);
    }

    public static Memory tier2() {
        return new Memory(5);
    }

    public static Memory tier3() {
        return new Memory(10);
    }

    public boolean addExchange(Message question, Message answer) {
        // Capacity counts full exchanges, so we drop both messages together.
        boolean full = messages.size() == capacity * 2;
        if (full) {
            messages.subList(0, 2).clear();
        }
        messages.add(question);
        messages.add(answer);
        // The agent uses this to tell whether old messages were dropped
        return full;
    }

    public List<Message> getMessages() {
        // Give the agent a copy so it cannot change the stored history
        return List.copyOf(messages);
    }
}
