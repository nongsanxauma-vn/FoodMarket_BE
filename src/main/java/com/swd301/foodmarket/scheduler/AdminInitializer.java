package com.swd301.foodmarket.scheduler;

import com.swd301.foodmarket.entity.Role;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.enums.RoleName;
import com.swd301.foodmarket.repository.RoleRepository;
import com.swd301.foodmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {

        // 1️⃣ Tạo các Role từ enum nếu chưa tồn tại
        for (RoleName roleName : RoleName.values()) {

            if (!roleRepository.existsByName(roleName)) {

                Role role = Role.builder()
                        .name(roleName)
                        .build();

                roleRepository.save(role);
            }
        }

        // 2️⃣ Kiểm tra đã có admin chưa
        boolean adminExists = userRepository.existsByRole_Name(RoleName.ADMIN);

        if (!adminExists) {

            Role roleAdmin = roleRepository.findByName(RoleName.ADMIN)
                    .orElseThrow(() -> new RuntimeException("Role ADMIN not found"));

            User admin = User.builder()
                    .email("admin@gmail.com")
                    .password(passwordEncoder.encode("12345678"))
                    .role(roleAdmin)
                    .fullName("System Admin")
                    .build();

            userRepository.save(admin);

            System.out.println("Admin account created: admin@gmail.com / 12345678");
        }
    }
}