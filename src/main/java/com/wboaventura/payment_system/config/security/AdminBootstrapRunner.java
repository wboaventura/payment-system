package com.wboaventura.payment_system.config.security;

import com.wboaventura.payment_system.entity.User;
import com.wboaventura.payment_system.enums.UserRole;
import com.wboaventura.payment_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_NAME:Administrador}")
    private String adminName;

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (userRepository.countByRole(UserRole.ADMIN) > 0) {
            return;
        }

        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("Nenhum ADMIN encontrado e ADMIN_EMAIL/ADMIN_PASSWORD não configurados.");
            return;
        }

        if (userRepository.existsByEmail(adminEmail)) {
            log.warn("Não foi possível criar o ADMIN inicial: o e-mail {} já está cadastrado.", adminEmail);
            return;
        }

        User admin = new User();
        admin.setName(adminName);
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(UserRole.ADMIN);
        admin.setEnabled(true);

        userRepository.save(admin);
        log.info("Usuário ADMIN inicial criado com sucesso: {}", adminEmail);
    }

}
