package ro.remedia;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
class RateLimits {
    private final Cache<String, Window> windows = Caffeine.newBuilder()
        .maximumSize(20_000).expireAfterAccess(Duration.ofMinutes(15)).build();

    private record Window(long end, int used) {}

    void check(String scope, String client, int limit, Duration period) {
        long now = System.currentTimeMillis();
        var result = windows.asMap().compute(scope + ":" + client, (key, previous) -> {
            if (previous == null || previous.end <= now) return new Window(now + period.toMillis(),1);
            return new Window(previous.end, Math.min(limit + 1,previous.used + 1));
        });
        if (result.used > limit) {
            throw new ApiFailure(HttpStatus.TOO_MANY_REQUESTS,"rate_limit","Prea multe cereri. Încearcă din nou mai târziu.",
                Map.of("retryAfter",Math.max(1,(result.end - now + 999)/1000)));
        }
    }
}
