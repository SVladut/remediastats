package ro.remedia;

import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class StackTest {
    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String HASH = new BCryptPasswordEncoder(4).encode(PASSWORD);
    @Container static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4")
        .withTmpFs(Map.of("/var/lib/mysql","rw,size=300m"))
        .withCommand("--innodb-buffer-pool-size=64M","--performance-schema=OFF")
        .withDatabaseName("remedia_web").withUsername("remedia").withPassword(UUID.randomUUID().toString());
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired BlogService blog;
    @Autowired Articles articles;
    @Autowired Analytics analytics;
    @Autowired Contacts contacts;
    @Autowired StatsService stats;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username",MYSQL::getUsername);
        registry.add("spring.datasource.password",MYSQL::getPassword);
        registry.add("remedia.admin-password-hash",() -> HASH);
        registry.add("remedia.site-url",() -> "https://farmaciaremedia.test");
    }

    private MockHttpSession login() throws Exception {
        var result = mvc.perform(post("/api/v1/auth/session").with(csrf())
            .contentType("application/json").content(json.writeValueAsString(new ApiDtos.Login(PASSWORD))))
            .andExpect(status().isNoContent()).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    void authorizationCsrfAndThrottling() throws Exception {
        mvc.perform(get("/api/v1/admin/content")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("unauthenticated"));
        mvc.perform(post("/api/v1/auth/session").contentType("application/json").content("{}")).andExpect(status().isForbidden());
        String failed = json.writeValueAsString(new ApiDtos.Login(UUID.randomUUID().toString()));
        for (int attempt=1; attempt<=5; attempt++) {
            mvc.perform(post("/api/v1/auth/session").with(csrf()).with(request -> { request.setRemoteAddr("127.0.0.2"); return request; })
                .contentType("application/json").content(failed))
                .andExpect(status().is(attempt == 5 ? 429 : 401));
        }
        var admin = login();
        mvc.perform(get("/api/v1/auth/session").session(admin)).andExpect(jsonPath("$.authenticated").value(true));
        mvc.perform(delete("/api/v1/auth/session").session(admin).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/admin/content")).andExpect(status().isUnauthorized());
    }

    @Test
    void flywayAndSeedAreIdempotent() {
        var initial = blog.content(false);
        var original = initial.articles().stream().filter(article -> article.id().matches("[3-7]")).toList();
        assertThat(original).hasSize(5);
        blog.seed(initial);
        assertThat(articles.count()).isEqualTo(initial.articles().size());
        assertThat(initial.categories()).extracting(ApiDtos.Category::id).contains("sanatate","dieta");
    }

    @Test
    void publishesSanitizedArticlesAndRendersMetadataOnDirectNavigation() throws Exception {
        var admin = login();
        var original = blog.published(null).getFirst();
        String id = UUID.randomUUID().toString();
        String slug = "test-" + id;
        var draft = new ApiDtos.Article(id,slug,"Test de publicare","<h2>Subtitlu</h2><p>Text</p><iframe title='exclus'></iframe>",
            "Descriere pentru motoare de cautare",original.image(),"Fotografie",List.of("sanatate"),"Redacție",LocalDate.now(),"draft");
        try {
            mvc.perform(post("/api/v1/admin/articles").session(admin).with(csrf()).contentType("application/json")
                .content(json.writeValueAsString(draft))).andExpect(status().isCreated());
            mvc.perform(get("/blog/" + slug)).andExpect(status().isNotFound());
            mvc.perform(get("/api/v1/blog/articles/" + slug)).andExpect(status().isNotFound());
            var published = new ApiDtos.Article(id,slug,draft.title(),draft.body(),draft.excerpt(),draft.image(),
                draft.alt(),draft.categoryIds(),draft.author(),draft.date(),"published");
            mvc.perform(put("/api/v1/admin/articles/" + id).session(admin).with(csrf()).contentType("application/json")
                .content(json.writeValueAsString(published))).andExpect(status().isNoContent());
            mvc.perform(get("/blog/" + slug)).andExpect(status().isOk())
                .andExpect(content().string(containsString("<title>Test de publicare | Farmacia Remedia</title>")))
                .andExpect(content().string(containsString(draft.excerpt())))
                .andExpect(content().string(containsString("<meta property=\"og:image\" content=\"https://farmaciaremedia.test" + published.image() + "/share\">")))
                .andExpect(content().string(containsString("<meta property=\"og:url\" content=\"https://farmaciaremedia.test/blog/" + slug + "\">")))
                .andExpect(content().string(containsString("<h2>Subtitlu</h2>")));
            mvc.perform(get(published.image() + "/share")).andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"));
            mvc.perform(get("/api/v1/blog/articles/" + slug)).andExpect(jsonPath("$.body").value("<h2>Subtitlu</h2><p>Text</p>"));
            mvc.perform(get("/sitemap.xml")).andExpect(content().string(containsString(slug)));
            mvc.perform(multipart("/api/v1/admin/images").file(new MockMultipartFile("file","invalid.png",
                "image/png","Text simplu".getBytes(StandardCharsets.UTF_8))).session(admin).with(csrf()))
                .andExpect(status().isBadRequest());
        } finally {
            if (articles.existsById(id)) blog.removeArticle(id);
        }
    }

    @Test
    void analyticsDeduplicatesCallersAndRequiresConsent() throws Exception {
        LocalDate today = LocalDate.now(StatsService.BUCHAREST);
        var baseline = stats.report(today,today).total();
        var visitor = UUID.randomUUID().toString();
        var view = new ApiDtos.Event("view",visitor,null);
        var call = new ApiDtos.Event("call",visitor,"loc1");
        mvc.perform(post("/api/v1/analytics/events").with(csrf()).contentType("application/json").content(json.writeValueAsString(view)))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("consent_required"));
        stats.record(view);
        stats.record(call);
        stats.record(call);
        var report = stats.report(today,today);
        assertThat(report.total().accesses()).isEqualTo(baseline.accesses()+1);
        assertThat(report.total().clicks()).isEqualTo(baseline.clicks()+2);
        assertThat(report.total().callers()).isEqualTo(baseline.callers()+1);
        assertThat(report.daily()).hasSize(1);
        assertThat(report.pharmacies()).extracting(ApiDtos.PharmacyCounts::id)
            .containsExactly("loc1","loc2","loc3","loc4","loc5");
    }

    @Test
    void contactIsOnlyVisibleInAdmin() throws Exception {
        var admin = login();
        var message = new ApiDtos.Contact("Persoană de test","test@example.org","Mesaj de verificare a formularului.");
        mvc.perform(post("/api/v1/contact").with(csrf()).contentType("application/json")
            .content(json.writeValueAsString(message))).andExpect(status().isAccepted());
        mvc.perform(get("/api/v1/admin/messages")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/admin/messages").session(admin)).andExpect(jsonPath("$[0].email").value(message.email()));
        long id = contacts.findAll().getLast().id;
        mvc.perform(delete("/api/v1/admin/messages/" + id).session(admin).with(csrf())).andExpect(status().isNoContent());
        assertThat(contacts.existsById(id)).isFalse();
    }
}
