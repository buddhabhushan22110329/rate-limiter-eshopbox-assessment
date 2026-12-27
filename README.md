# Rate limiter

`boolean allowRequest()` allows only N calls in any 1 second.

## Run
```
javac -d out src/*.java
java -cp out RateLimiterTest
```
To try the optional demo, run `java -cp out Server` and open http://localhost:8080.

## How it works
I save the time of every allowed call in a list. When a new call comes, I first remove times older than 1 second. If N calls are still left, the new call is blocked. If not, it is allowed.

I did not simply count calls for each second and reset the count. With that method, 2N calls can pass in a very short time: N at the end of one second and N at the start of the next.

## Thread safety
I made `allowRequest()` `synchronized`. This means only one thread can use it at a time, so two threads cannot take the same last place.

## Testing
200 threads call it at the same time with N = 50. Exactly 50 are allowed.

## Limitations
- It works for one running program only. Many servers would need a common store like Redis.
- Network delay can make calls reach the channel closer together, so keeping N a little lower is safer.
- If the program restarts, it forgets the old calls.
- A bigger N uses more memory.