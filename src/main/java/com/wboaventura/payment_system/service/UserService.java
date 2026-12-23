package com.wboaventura.payment_system.service;

import com.wboaventura.payment_system.dto.UserResponse;
import com.wboaventura.payment_system.entity.User;
import com.wboaventura.payment_system.enums.UserRole;
import com.wboaventura.payment_system.enums.VerificationResult;
import com.wboaventura.payment_system.event.UserRegistered;
import com.wboaventura.payment_system.exception.EmailAlreadyExistsException;
import com.wboaventura.payment_system.repository.UserRepository;
import com.wboaventura.payment_system.util.RandomString;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public UserResponse registerUser(User user) throws MessagingException, UnsupportedEncodingException {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException();
        } else {
            String encodedPassword = passwordEncoder.encode(user.getPassword());
            user.setPassword(encodedPassword);

            String randomCode = RandomString.generateRandomString(64);
            user.setVerificationCode(randomCode);
            user.setEnabled(false);
            user.setRole(UserRole.USER);

            User savedUser = userRepository.save(user);

            UserResponse userResponse = new UserResponse(
                    savedUser.getId(),
                    savedUser.getName(),
                    savedUser.getEmail()
            );

            publisher.publishEvent(new UserRegistered(savedUser));

            return userResponse;
        }
    }

    @Transactional
    public void resend(String email){

        userRepository.findByEmail(email)
                .filter(user -> !user.isEnabled())
                .ifPresent(user -> publisher.publishEvent(new UserRegistered(user)));

    }


    public VerificationResult verify(String verificationCode) {

        if (verificationCode == null || verificationCode.isBlank()) {
            return VerificationResult.INVALID_CODE;
        }

        User user = userRepository.findByVerificationCode(verificationCode);

        if (user == null) {
            return VerificationResult.INVALID_CODE;
        }

        if (user.isEnabled()) {
            return VerificationResult.ALREADY_VERIFIED;
        }

        user.setVerificationCode(null);
        user.setEnabled(true);
        userRepository.save(user);

        return VerificationResult.SUCCESS;

    }

    @Transactional
    public UserResponse updateUserRole(long targetUserId, UserRole newRole, User authenticatedAdmin) {
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado"));

        if (targetUser.getRole() == newRole) {
            return new UserResponse(
                    targetUser.getId(),
                    targetUser.getName(),
                    targetUser.getEmail()
            );
        }

        if (targetUser.getRole() == UserRole.ADMIN && newRole == UserRole.USER) {
            if (authenticatedAdmin.getId() == targetUserId) {
                throw new IllegalArgumentException("Você não pode rebaixar o seu próprio usuário.");
            }

            if (userRepository.countByRole(UserRole.ADMIN) <= 1) {
                throw new IllegalStateException("Não é possível rebaixar o único administrador ativo do sistema.");
            }
        }

        targetUser.setRole(newRole);
        User updatedUser = userRepository.save(targetUser);

        return new UserResponse(
                updatedUser.getId(),
                updatedUser.getName(),
                updatedUser.getEmail()
        );
    }

}
