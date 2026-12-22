package ro.remedia;

import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
class SeedRunner implements ApplicationRunner {
    private final ObjectMapper json;
    private final Validator validator;
    private final BlogService blog;
    private final Imports imports;
    private final boolean enabled;

    SeedRunner(ObjectMapper json,Validator validator,BlogService blog,Imports imports,
               @Value("${remedia.seed-enabled}") boolean enabled) {
        this.json = json;
        this.validator = validator;
        this.blog = blog;
        this.imports = imports;
        this.enabled = enabled;
    }

    @Override public void run(ApplicationArguments args) throws Exception {
        if (!enabled || imports.existsById("original-blog-v1")) return;
        try (var stream = new ClassPathResource("seed/blog.json").getInputStream()) {
            var seed = json.readValue(stream,ApiDtos.Content.class);
            if (!validator.validate(seed).isEmpty()) throw new IllegalStateException("Conținutul inițial nu trece validarea.");
            try { blog.seed(seed); }
            catch (DataIntegrityViolationException conflict) {
                if (!imports.existsById("original-blog-v1")) throw conflict;
            }
        }
    }
}
