package ro.remedia;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/auth")
class AuthController {
    private static final long LOCK_MS = 60_000;
    private static final int MAX_ATTEMPTS = 5;
    private final Cache<String, Attempts> attempts = Caffeine.newBuilder().maximumSize(10_000)
        .expireAfterAccess(Duration.ofMinutes(15)).build();
    private final BCryptPasswordEncoder passwords;
    private final HttpSessionSecurityContextRepository contexts;
    private final RateLimits limits;
    private final String hash;

    private static class Attempts { int count; volatile long until; }

    AuthController(BCryptPasswordEncoder passwords, HttpSessionSecurityContextRepository contexts, RateLimits limits,
                   @Value("${remedia.admin-password-hash}") String hash) {
        this.passwords = passwords;
        this.contexts = contexts;
        this.limits = limits;
        this.hash = hash;
        if (!hash.isBlank() && !hash.matches("\\$2[aby]\\$(0[4-9]|1[0-5])\\$[./A-Za-z0-9]{53}")) {
            throw new IllegalStateException("ADMIN_PASSWORD_HASH trebuie să conțină un hash BCrypt valid.");
        }
    }

    @GetMapping("/csrf")
    Map<String,String> csrf(CsrfToken token) { return Map.of("token",token.getToken(),"headerName",token.getHeaderName()); }

    @GetMapping("/session")
    ApiDtos.Session session(HttpServletRequest request) {
        var state = attempts.getIfPresent(request.getRemoteAddr());
        return new ApiDtos.Session(request.isUserInRole("ADMIN"), state == null ? 0 : state.until, !hash.isBlank());
    }

    @PostMapping("/session")
    ResponseEntity<Void> login(@Valid @RequestBody ApiDtos.Login login,HttpServletRequest request,HttpServletResponse response) {
        if (hash.isBlank()) throw new ApiFailure(HttpStatus.SERVICE_UNAVAILABLE,"not_configured","Autentificarea nu este încă configurată.");
        limits.check("auth-global","all",120,Duration.ofMinutes(1));
        String client = request.getRemoteAddr();
        var state = attempts.get(client,key -> new Attempts());
        synchronized (state) {
            long now = System.currentTimeMillis();
            if (state.until > now) throw locked(state.until,now);
            if (state.until > 0) { state.until = 0; state.count = 0; }
            if (login.password().getBytes(StandardCharsets.UTF_8).length > 72 || !passwords.matches(login.password(),hash)) {
                if (++state.count == MAX_ATTEMPTS) {
                    state.until = now + LOCK_MS;
                    throw locked(state.until,now);
                }
                throw new ApiFailure(HttpStatus.UNAUTHORIZED,"invalid_password","Parolă incorectă.",
                    Map.of("remaining",MAX_ATTEMPTS-state.count));
            }
            state.count = 0;
            request.getSession();
            request.changeSessionId();
            var token = UsernamePasswordAuthenticationToken.authenticated("admin",null,List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(token);
            SecurityContextHolder.setContext(context);
            contexts.saveContext(context,request,response);
        }
        return ResponseEntity.noContent().build();
    }

    private ApiFailure locked(long until,long now) {
        return new ApiFailure(HttpStatus.TOO_MANY_REQUESTS,"locked","Prea multe încercări.",
            Map.of("lockUntil",until,"retryAfter",(until-now+999)/1000));
    }

    @DeleteMapping("/session")
    ResponseEntity<Void> logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }
}
