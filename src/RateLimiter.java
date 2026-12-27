import java.util.ArrayDeque;
import java.util.function.LongSupplier;

// Allows at most `limit` calls in any rolling 1-second window. Thread-safe
public class RateLimiter {
    private static final long WINDOW_NANOS = 1_000_000_000L;

    private final int limit;
    private final LongSupplier clock;
    private final ArrayDeque<Long> accepted = new ArrayDeque<>(); // oldest first

    public RateLimiter(int limit) {
        this(limit, System::nanoTime);
    }

    RateLimiter(int limit, LongSupplier clock) { // for tests
        if (limit <= 0) throw new IllegalArgumentException("limit must be > 0");
        this.limit = limit;
        this.clock = clock;
    }

    public synchronized boolean allowRequest() {
        long now = clock.getAsLong(); // read inside lock, so the deque stays ordered
        while (!accepted.isEmpty() && now - accepted.peekFirst() > WINDOW_NANOS) {
            accepted.pollFirst();
        }
        if (accepted.size() >= limit) return false;
        accepted.addLast(now);
        return true;
    }
}
