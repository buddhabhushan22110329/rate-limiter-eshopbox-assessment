import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class RateLimiterTest {
    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name);
    }

    static int hammer(RateLimiter limiter, int threads) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger allowed = new AtomicInteger();
        for (int i = 0; i < threads; i++) {
            pool.execute(() -> {
                try { start.await(); } catch (InterruptedException e) { return; }
                for (int j = 0; j < 100; j++) if (limiter.allowRequest()) allowed.incrementAndGet();
            });
        }
        start.countDown();
        pool.shutdown();
        if (!pool.awaitTermination(30, TimeUnit.SECONDS)) throw new AssertionError("timeout");
        return allowed.get();
    }

    public static void main(String[] args) throws InterruptedException {
        AtomicLong time = new AtomicLong();
        RateLimiter limiter = new RateLimiter(50, time::get);
        check(hammer(limiter, 200) == 50, "200 threads, exactly 50 allowed");

        time.set(999_999_999L);
        check(!limiter.allowRequest(), "blocked before 1s");
        time.set(1_000_000_000L);
        check(!limiter.allowRequest(), "blocked at exactly 1s");
        time.set(1_000_000_001L);
        check(hammer(limiter, 200) == 50, "quota returns after 1s");
    }
}
