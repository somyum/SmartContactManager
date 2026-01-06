package com.smartcontact.manager.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.smartcontact.manager.domain.entity.Contact;
import com.smartcontact.manager.domain.entity.User;
import com.smartcontact.manager.repository.ContactRepository;
import com.smartcontact.manager.repository.UserRepository;

@Configuration
@Profile("dev")
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner init(UserRepository userRepository, ContactRepository contactRepository, PasswordEncoder encoder) {
        return args -> {
            // Create admin user if doesn't exist
            userRepository.findByEmail("admin@scm.test").ifPresentOrElse(
                u -> log.info("Admin user already exists: {}", u.getEmail()),
                () -> {
                    User admin = new User();
                    admin.setEmail("admin@scm.test");
                    admin.setFullName("Admin User");
                    admin.setPassword(encoder.encode("password"));
                    admin.setRole(User.Role.ADMIN);
                    User savedAdmin = userRepository.save(admin);
                    log.info("Created admin user: {} / password: password", savedAdmin.getEmail());
                    
                    // Create sample contacts for admin
                    Contact c1 = new Contact();
                    c1.setName("John Doe");
                    c1.setEmail("john@example.com");
                    c1.setPhone("+1234567890");
                    c1.setDescription("Sample contact 1");
                    c1.setAddress("123 Main Street, New York");
                    c1.setFavorite(false);
                    c1.setOwner(savedAdmin);
                    contactRepository.save(c1);
                    
                    Contact c2 = new Contact();
                    c2.setName("Jane Smith");
                    c2.setEmail("jane@example.com");
                    c2.setPhone("+1234567891");
                    c2.setDescription("Sample contact 2");
                    c2.setAddress("456 Oak Avenue, Boston");
                    c2.setFavorite(true);
                    c2.setOwner(savedAdmin);
                    contactRepository.save(c2);
                    
                    log.info("Seeded 2 sample contacts for admin");
                }
            );
        };
    }
}
