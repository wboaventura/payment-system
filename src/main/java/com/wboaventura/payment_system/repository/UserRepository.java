package com.wboaventura.payment_system.repository;

import com.wboaventura.payment_system.entity.User;
import com.wboaventura.payment_system.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(UserRole role);

    User findByVerificationCode(String verificationCode);

}
