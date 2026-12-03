import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class AsyncSink implements Sink, AutoCloseable {
    // This marker goes after all pending lines when close() starts.
    private static final String STOP = new String();
    private final BlockingQueue<String> lines = new LinkedBlockingQueue<>();
    private final Thread worker;
    private boolean closed;
    private volatile RuntimeException failure;

    public AsyncSink(Sink sink) {
        Objects.requireNonNull(sink);
        worker = new Thread(() -> writePending(sink), "station-log");
        worker.start();
    }

    @Override
    public synchronized void write(String line) {
        if (closed) {
            throw new IllegalStateException("The log sink is closed.");
        }
        if (failure != null) {
            throw failure;
        }
        lines.add(line);
    }

    private void writePending(Sink sink) {
        try {
            String line;
            while ((line = lines.take()) != STOP) {
                try {
                    sink.write(line);
                } catch (RuntimeException error) {
                    if (failure == null) {
                        failure = error;
                    }
                }
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            failure = new IllegalStateException("The log writer was interrupted.", error);
        }
    }

    @Override
    public void close() {
        synchronized (this) {
            if (!closed) {
                closed = true;
                lines.add(STOP);
            }
        }
        boolean interrupted = false;
        while (true) {
            try {
                worker.join();
                break;
            } catch (InterruptedException error) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
        if (failure != null) {
            // Use a separate exception so try-with-resources can suppress it safely.
            throw new IllegalStateException("The background log writer failed: " + failure.getMessage(), failure);
        }
    }
}
