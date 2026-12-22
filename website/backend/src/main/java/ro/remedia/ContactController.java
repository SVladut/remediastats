package ro.remedia;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1")
class ContactController {
    private final ContactService contact;
    private final RateLimits limits;
    ContactController(ContactService contact,RateLimits limits) { this.contact = contact; this.limits = limits; }

    @PostMapping("/contact") @ResponseStatus(HttpStatus.ACCEPTED)
    Map<String,String> send(@Valid @RequestBody ApiDtos.Contact input,HttpServletRequest request) {
        limits.check("contact",request.getRemoteAddr(),8,Duration.ofMinutes(15));
        contact.accept(input);
        return Map.of("message","Mesajul a fost înregistrat.");
    }

    @GetMapping("/admin/messages")
    List<ApiDtos.Message> list(@RequestParam(defaultValue="0") int page) {
        if (page < 0 || page > 10000) throw ApiFailure.invalid("Pagina nu este validă.");
        return contact.list(page);
    }

    @DeleteMapping("/admin/messages/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { contact.delete(id); }
}
