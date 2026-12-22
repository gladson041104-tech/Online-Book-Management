package com.example.librarymanagement.security;

import com.example.librarymanagement.entity.Member;
import com.example.librarymanagement.repository.MemberRepository;
import jakarta.validation.Validator;
import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class FirstAdmin implements ApplicationRunner {
    private final MemberRepository members;
    private final PasswordEncoder encoder;
    private final Validator validator;
    private final Environment env;
    private final boolean consoleSetup;

    public FirstAdmin(MemberRepository members, PasswordEncoder encoder, Validator validator,
                      Environment env, @Value("${library.console-setup:true}") boolean consoleSetup) {
        this.members = members;
        this.encoder = encoder;
        this.validator = validator;
        this.env = env;
        this.consoleSetup = consoleSetup;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (members.existsByRole("ROLE_ADMIN")) {
            printReady();
            return;
        }
        String email = env.getProperty("LIBRARY_ADMIN_EMAIL", "").trim();
        String password = env.getProperty("LIBRARY_ADMIN_PASSWORD", "");
        Console console = consoleSetup ? System.console() : null;
        if (console != null && email.isEmpty() && password.isEmpty()) {
            console.printf("%nCreate your first LibraryPro administrator.%n");
            email = console.readLine("Email: ").trim();
            char[] input = console.readPassword("New password (12 or more characters): ");
            if (input == null) throw new IllegalStateException("Setup cancelled.");
            password = new String(input);
            Arrays.fill(input, ' ');
        }
        if (email.isBlank() || password.isBlank() || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("First launch requires LIBRARY_ADMIN_EMAIL and "
                    + "LIBRARY_ADMIN_PASSWORD (at least 12 characters, up to 72 UTF-8 bytes). "
                    + "You can also run the packaged JAR from a terminal to set them.");
        }
        if (members.findByEmailIgnoreCase(email).isPresent()) {
            throw new IllegalStateException("Choose a new administrator email. This address is already a member.");
        }
        var admin = new Member("Administrator", email.toLowerCase(Locale.ROOT), null, null);
        admin.setRole("ROLE_ADMIN");
        admin.setPassword(encoder.encode(password));
        if (!email.contains("@") || !validator.validate(admin).isEmpty()) {
            throw new IllegalStateException("Enter a valid email address and restart.");
        }
        members.save(admin);
        System.out.println("Administrator created.");
        printReady();
    }

    private void printReady() {
        String port = env.getProperty("local.server.port", env.getProperty("server.port", "8080"));
        System.out.println("LibraryPro is ready. Open http://127.0.0.1:" + port + " in your browser.");
    }
}
