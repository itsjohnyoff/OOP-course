package lab3.logging;

import java.util.List;

public class MultiSink implements Sink {
    private final List<Sink> sinks;

    public MultiSink(List<Sink> sinks) {
        // keep a copy so changes to the original list do not affect logging
        this.sinks = List.copyOf(sinks);
    }

    @Override
    public void write(String line) {
        for (Sink sink : sinks) {
            sink.write(line);
        }
    }
}
