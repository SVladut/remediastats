package ro.remedia;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1")
class StatsController {
    private static final String COOKIE = "remedia-consent";
    private final StatsService stats;
    private final RateLimits limits;
    private final boolean secure;

    StatsController(StatsService stats,RateLimits limits,@Value("${remedia.cookie-secure}") boolean secure) {
        this.stats = stats;
        this.limits = limits;
        this.secure = secure;
    }

    @PostMapping("/analytics/consent")
    ResponseEntity<Void> consent(@Valid @RequestBody ApiDtos.Consent preference,HttpServletRequest request) {
        limits.check("consent",request.getRemoteAddr(),100,Duration.ofMinutes(1));
        var cookie = ResponseCookie.from(COOKIE,preference.accepted() ? "accepted" : "")
            .path("/api/v1/analytics").httpOnly(true).secure(secure).sameSite("Lax")
            .maxAge(preference.accepted() ? Duration.ofDays(180) : Duration.ZERO).build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE,cookie.toString()).build();
    }

    @PostMapping("/analytics/events") @ResponseStatus(HttpStatus.NO_CONTENT)
    void event(@Valid @RequestBody ApiDtos.Event input,@CookieValue(name=COOKIE,defaultValue="") String consent,HttpServletRequest request) {
        if (!"accepted".equals(consent)) throw new ApiFailure(HttpStatus.FORBIDDEN,"consent_required","Acordul pentru statistici lipsește.");
        limits.check("analytics-ip",request.getRemoteAddr(),240,Duration.ofMinutes(1));
        limits.check("analytics-visitor",input.visitor(),90,Duration.ofMinutes(1));
        stats.record(input);
    }

    @GetMapping("/admin/stats")
    ApiDtos.Report stats(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,HttpServletRequest request) {
        limits.check("reports",request.getRemoteAddr(),60,Duration.ofMinutes(1));
        return stats.report(from,to);
    }
}
