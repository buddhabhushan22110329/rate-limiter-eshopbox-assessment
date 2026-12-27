import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;

public class Server {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        int limit = Integer.parseInt(System.getenv().getOrDefault("LIMIT", "5"));
        RateLimiter limiter = new RateLimiter(limit);
        byte[] page = Files.readAllBytes(Path.of("web/index.html"));

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/api/request", ex -> {
            if (!ex.getRequestMethod().equals("POST")) { send(ex, 405, "text/plain", new byte[0]); return; }
            boolean ok = limiter.allowRequest();
            send(ex, ok ? 200 : 429, "application/json", ("{\"allowed\":" + ok + "}").getBytes(StandardCharsets.UTF_8));
        });
        server.createContext("/api/config", ex ->
            send(ex, 200, "application/json", ("{\"limit\":" + limit + "}").getBytes(StandardCharsets.UTF_8)));
        server.createContext("/", ex -> send(ex, 200, "text/html; charset=utf-8", page));
        server.setExecutor(Executors.newFixedThreadPool(16));
        server.start();
        System.out.println("Running on http://localhost:" + port);
    }

    private static void send(HttpExchange ex, int status, String type, byte[] body) throws IOException {
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        if (body.length > 0) ex.getResponseBody().write(body);
        ex.close();
    }
}
