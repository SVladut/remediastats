package ro.remedia;

import java.nio.charset.StandardCharsets;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class RemediaApplication {
    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--hash-password")) {
            hashPassword();
            return;
        }
        SpringApplication.run(RemediaApplication.class, args);
    }

    private static void hashPassword() {
        var console = System.console();
        char[] input = console == null ? readStdin() : console.readPassword("Parola nouă: ");
        if (input == null) return;
        try {
            String password = new String(input);
            if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("Alege minimum 12 caractere și maximum 72 de octeți UTF-8.");
            }
            System.out.println(new BCryptPasswordEncoder(12).encode(password));
        } finally {
            Arrays.fill(input, '\0');
        }
    }

    private static char[] readStdin() {
        try {
            String line = new BufferedReader(new InputStreamReader(System.in,StandardCharsets.UTF_8)).readLine();
            return line == null ? null : line.toCharArray();
        } catch (IOException error) { throw new IllegalStateException("Parola nu a putut fi citită.",error); }
    }
}
