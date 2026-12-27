import java.util.concurrent.atomic.AtomicInteger;

public class RateLimiterTest {
    public static void main(String[] args) throws InterruptedException {
        RateLimiter limiter = new RateLimiter(50);
        AtomicInteger allowed = new AtomicInteger();
        Thread[] threads = new Thread[200];

        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                if (limiter.allowRequest()) allowed.incrementAndGet();
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        if (allowed.get() != 50) throw new AssertionError("Allowed " + allowed.get());
        System.out.println("PASS");
    }
}