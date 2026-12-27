import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;

// Optional demo server around RateLimiter
public class Server {
    private static volatile int limit = 5;
    private static volatile RateLimiter limiter = new RateLimiter(limit);

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", Server::showPage);
        server.createContext("/api/request", Server::handleRequest);
        server.createContext("/api/config", Server::handleConfig);

        server.setExecutor(Executors.newFixedThreadPool(16)); // handle requests in parallel
        server.start();
        System.out.println("Running on http://localhost:" + port);
    }

    private static void showPage(HttpExchange ex) throws IOException {
        send(ex, 200, "text/html; charset=utf-8", Files.readString(Path.of("web/index.html")));
    }

    // 200 if allowed, 429 (Too Many Requests) if blocked
    private static void handleRequest(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) {
            send(ex, 405, "text/plain", "");
            return;
        }
        int status = limiter.allowRequest() ? 200 : 429;
        send(ex, status, "text/plain", "");
    }

    // GET returns the limit, POST ?limit=10 changes it
    private static void handleConfig(HttpExchange ex) throws IOException {
        if (ex.getRequestMethod().equals("POST")) {
            try {
                int value = Integer.parseInt(ex.getRequestURI().getQuery().replace("limit=", ""));
                if (value < 1 || value > 100) throw new IllegalArgumentException();
                limiter = new RateLimiter(value); // old history is lost
                limit = value;
            } catch (RuntimeException e) {
                send(ex, 400, "text/plain", "");
                return;
            }
        }
        send(ex, 200, "application/json", "{\"limit\":" + limit + "}");
    }

    private static void send(HttpExchange ex, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes("UTF-8");
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) ex.getResponseBody().write(bytes);
        ex.close();
    }
}