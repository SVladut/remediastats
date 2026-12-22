package ro.remedia;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;

public final class ApiDtos {
    private ApiDtos() {}

    public record Category(@NotBlank @Pattern(regexp="[a-z0-9-]{1,120}") String id,
                           @NotBlank @Size(max=60) String name) {}
    public record Article(
        @NotBlank @Pattern(regexp="[a-z0-9-]{1,120}") String id,
        @NotBlank @Pattern(regexp="[a-z0-9-]{1,120}") String slug,
        @NotBlank @Size(max=180) String title,
        @NotBlank @Size(max=250000) String body,
        @Size(max=2000) String excerpt,
        @NotBlank @Size(max=7000000) String image,
        @NotBlank @Size(max=250) String alt,
        @NotNull @Size(max=50) List<@NotBlank @Pattern(regexp="[a-z0-9-]{1,120}") String> categoryIds,
        @NotBlank @Size(max=100) String author,
        @NotNull LocalDate date,
        @NotNull @Pattern(regexp="draft|published") String status
    ) {}
    public record Content(@Min(1) @Max(1) int version,
                          @NotNull @Size(max=5000) List<@NotNull @Valid Article> articles,
                          @NotNull @Size(max=1000) List<@NotNull @Valid Category> categories) {}
    public record Order(@NotNull @Size(max=1000) List<@NotBlank String> ids) {}
    public record ImageUrl(String url) {}
    public record Login(@NotBlank @Size(max=100) String password) {}
    public record Session(boolean authenticated, long lockUntil, boolean configured) {}
    public record Event(@NotNull @Pattern(regexp="view|call") String type,
                        @NotNull @Pattern(regexp="[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}") String visitor,
                        @Pattern(regexp="loc[1-5]") String pharmacy) {}
    public record Consent(@NotNull Boolean accepted) {}
    public record Counts(long accesses, long visitors, long clicks, long callers) {}
    public record Daily(LocalDate day, long accesses, long visitors, long clicks, long callers) {}
    public record PharmacyCounts(String id, long accesses, long visitors, long clicks, long callers) {}
    public record Report(Counts total, List<Daily> daily, List<PharmacyCounts> pharmacies) {}
    public record Contact(@NotBlank @Size(min=2,max=100) String name,
                          @NotBlank @Email @Size(max=254) String email,
                          @NotBlank @Size(min=10,max=3000) String message) {}
    public record Message(Long id, String name, String email, String message, Instant receivedAt) {}
}
