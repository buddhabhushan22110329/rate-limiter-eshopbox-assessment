import java.util.ArrayDeque;

// Allows at most limit calls in any rolling 1-second window. Thread-safe.
public class RateLimiter {
    private static final long ONE_SECOND = 1_000_000_000L; // in nanoseconds

    private final int limit;
    private final ArrayDeque<Long> accepted = new ArrayDeque<>(); // oldest first

    public RateLimiter(int limit) {
        if (limit <= 0) throw new IllegalArgumentException("limit must be > 0");
        this.limit = limit;
    }

    public synchronized boolean allowRequest() {
        long now = System.nanoTime();

        // remove calls older than 1 second
        while (!accepted.isEmpty() && now - accepted.peekFirst() > ONE_SECOND) {
            accepted.pollFirst();
        }

        if (accepted.size() >= limit) return false;

        accepted.addLast(now);
        return true;
    }
}