# Rate limiter

Thread-safe limiter: `boolean allowRequest()` allows at most N calls in **any** rolling 1-second window.

## Run
Needs JDK 17+.

```
javac -d out src/*.java
java -cp out RateLimiterTest
java -cp out Server inn commands ke meaning bta
```

## Usage
`new RateLimiter(N)` sets the limit. Call `allowRequest()` right before each API call. Use one instance per channel.

## Approach
Sliding window log: I keep the timestamps of accepted calls in a queue. Each call removes entries older than 1 second, rejects if N remain, otherwise records itself.

I did not use a fixed-window counter because it can allow 2N calls within a few milliseconds around a window boundary.

## Thread safety
`allowRequest()` is `synchronized`, so expire, check and record happen as one atomic step. Without this, two threads could both see one free slot and both take it.

The clock is read inside the lock, so timestamps stay in order. I use `System.nanoTime()` because wall-clock time can jump.

## Testing
A fake clock is injected. 200 threads make 100 calls each and exactly N succeed. The 1-second boundary is checked without sleeping.

## Trade-offs and things I was unsure about
- Works within one JVM only. Multiple service instances would need a shared limiter, for example Redis with a Lua script.
- The channel counts calls when they arrive. Network delay can bunch them, so a lower N may be a safer setting.
- State is in memory, so a restart forgets recent calls and could briefly exceed the limit.
- Memory is O(N). A counter-based approximation uses less but weakens the strict guarantee.
- The lock is not fair, and rejected calls are not queued.
- I read "per second" as any rolling second, the stricter interpretation.
