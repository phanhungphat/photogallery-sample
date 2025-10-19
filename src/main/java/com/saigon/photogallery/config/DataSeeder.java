package com.saigon.photogallery.config;

import com.saigon.photogallery.entity.Role;
import com.saigon.photogallery.entity.enums.RoleName;
import com.saigon.photogallery.entity.User;
import com.saigon.photogallery.repository.RoleRepository;
import com.saigon.photogallery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initData() {
        return args -> {
            // Ensure roles exist
            Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ROLE_ADMIN).build()));
            Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                    .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ROLE_USER).build()));

            // Ensure default admin user exists
            userRepository.findByEmail("admin@local")
                    .orElseGet(() -> {
                        User admin = User.builder()
                                .email("admin@local")
                                .passwordHash(passwordEncoder.encode("admin123"))
                                .displayName("Administrator")
                                .role(adminRole)
                                .build();
                        return userRepository.save(admin);
                    });
        };
    }
}
