package ro.remedia;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.*;
import java.util.Map;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.*;
import tools.jackson.databind.ObjectMapper;

@Configuration
class SecurityConfig {
    @Bean BCryptPasswordEncoder passwords() { return new BCryptPasswordEncoder(12); }
    @Bean HttpSessionSecurityContextRepository contexts() { return new HttpSessionSecurityContextRepository(); }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, HttpSessionSecurityContextRepository contexts, ObjectMapper json) {
        return http
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .requestCache(AbstractHttpConfigurer::disable)
            .securityContext(config -> config.securityContextRepository(contexts))
            .csrf(config -> config.csrfTokenRepository(new HttpSessionCsrfTokenRepository()))
            .authorizeHttpRequests(routes -> routes
                .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/actuator/health","/actuator/health/","/actuator/health/readiness").permitAll()
                .requestMatchers("/actuator/**").denyAll()
                .anyRequest().permitAll())
            .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                "default-src 'self'; base-uri 'self'; object-src 'none'; script-src 'self'; " +
                "style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self'; " +
                "frame-src https://www.google.com; connect-src 'self'; form-action 'self'; frame-ancestors 'none'")))
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((req,res,problem) -> jsonError(res,json,401,"unauthenticated","Autentifică-te pentru a continua."))
                .accessDeniedHandler((req,res,problem) -> jsonError(res,json,403,"forbidden","Acces refuzat. Reîncarcă pagina înainte de a reîncerca.")))
            .build();
    }

    private void jsonError(HttpServletResponse response,ObjectMapper json,int status,String code,String message) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        json.writeValue(response.getOutputStream(), ApiErrors.body(code,message,Map.of()));
    }
}
