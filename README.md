# Rate limiter

`boolean allowRequest()` allows at most N calls in any rolling 1-second window.

## Run
```
javac -d out src/*.java
java -cp out RateLimiterTest
```
`java -cp out Server` starts an optional demo on http://localhost:8080. `Server.java`, `web/` and `Dockerfile` are not part of the solution.

## How it works
The time of each accepted call is stored in a queue. On every call, entries older than 1 second are removed. If N entries remain, the call is rejected.

A fixed one-second counter was not used because it can allow 2N calls around the boundary between two seconds.

## Thread safety
`allowRequest()` is `synchronized`, so only one thread at a time can check the size and add an entry.

## Testing
200 threads call a limiter with N = 50, and exactly 50 succeed.

## Limitations
- Works inside one JVM only. Multiple servers would need a shared store such as Redis.
- Network delay can bring calls closer together at the channel, so a lower N may be safer.
- A restart clears the history.
- Memory grows with N.