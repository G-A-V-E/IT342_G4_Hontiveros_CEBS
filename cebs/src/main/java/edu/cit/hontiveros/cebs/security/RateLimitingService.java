package edu.cit.hontiveros.cebs.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitingService {
    private static final Duration DEFAULT_WINDOW = Duration.ofMinutes(1);
    private static final int DEFAULT_LIMIT = 120;
    private static final Duration AUTH_WINDOW = Duration.ofMinutes(1);
    private static final int AUTH_LIMIT = 10;
    private static final Duration WRITE_WINDOW = Duration.ofMinutes(1);
    private static final int WRITE_LIMIT = 30;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    public boolean allow(HttpServletRequest request, String principalName) {
        String path = request.getRequestURI();
        boolean authEndpoint = path != null && path.contains("/auth/");
        boolean writeMethod = !("GET".equalsIgnoreCase(request.getMethod())
                || "HEAD".equalsIgnoreCase(request.getMethod())
                || "OPTIONS".equalsIgnoreCase(request.getMethod()));
        final int limit;
        final Duration window;

        if (authEndpoint) {
            limit = AUTH_LIMIT;
            window = AUTH_WINDOW;
        } else if (writeMethod) {
            limit = WRITE_LIMIT;
            window = WRITE_WINDOW;
        } else {
            limit = DEFAULT_LIMIT;
            window = DEFAULT_WINDOW;
        }

        String key = buildKey(request, principalName, authEndpoint, writeMethod);
        Window current = windows.compute(key, (k, existing) -> {
            Instant now = Instant.now();
            if (existing == null || existing.resetAt.isBefore(now)) {
                return new Window(1, now.plus(window));
            }
            return new Window(existing.count + 1, existing.resetAt);
        });

        cleanup();
        return current.count <= limit;
    }

    public long getRetryAfterSeconds(HttpServletRequest request, String principalName) {
        String key = buildKey(request, principalName, request.getRequestURI() != null && request.getRequestURI().contains("/auth/"), false);
        Window current = windows.get(key);
        if (current == null) {
            return 0;
        }
        return Math.max(Duration.between(Instant.now(), current.resetAt).getSeconds(), 0);
    }

    private String buildKey(HttpServletRequest request, String principalName, boolean authEndpoint, boolean writeMethod) {
        String identity = principalName != null && !principalName.isBlank() ? principalName : request.getRemoteAddr();
        return identity + ':' + request.getMethod() + ':' + request.getRequestURI() + ':' + authEndpoint + ':' + writeMethod;
    }

    private void cleanup() {
        Instant now = Instant.now();
        windows.entrySet().removeIf(entry -> entry.getValue().resetAt.isBefore(now));
    }

    private record Window(long count, Instant resetAt) {
    }
}
