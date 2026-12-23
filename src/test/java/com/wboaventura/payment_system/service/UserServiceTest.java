package com.wboaventura.payment_system.service;

import com.wboaventura.payment_system.entity.User;
import com.wboaventura.payment_system.enums.UserRole;
import com.wboaventura.payment_system.enums.VerificationResult;
import com.wboaventura.payment_system.event.UserRegistered;
import com.wboaventura.payment_system.exception.EmailAlreadyExistsException;
import com.wboaventura.payment_system.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock ApplicationEventPublisher publisher;
    @InjectMocks UserService userService;

    private User user() {
        return new User("Ana", "ana@teste.com", "12345678", UserRole.USER);
    }

    @Test
    void cadastraComSenhaCriptografadaEDesativado() throws Exception {
        User user = user();
        when(passwordEncoder.encode("12345678")).thenReturn("hash");
        when(userRepository.save(user)).thenReturn(user);

        userService.registerUser(user);

        assertEquals("hash", user.getPassword());
        assertFalse(user.isEnabled());
        assertNotNull(user.getVerificationCode());
        verify(publisher).publishEvent(any(UserRegistered.class));
    }

    @Test
    void naoCadastraEmailRepetido() {
        when(userRepository.existsByEmail("ana@teste.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> userService.registerUser(user()));
        verify(userRepository, never()).save(any());
    }

    @Test
    void ativaUsuarioComCodigoValido() {
        User user = user();
        when(userRepository.findByVerificationCode("abc")).thenReturn(user);

        assertEquals(VerificationResult.SUCCESS, userService.verify("abc"));
        assertTrue(user.isEnabled());
        assertNull(user.getVerificationCode());
    }

    @Test
    void recusaCodigoInexistente() {
        assertEquals(VerificationResult.INVALID_CODE, userService.verify("xyz"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void naoReenviaParaContaAtiva() {
        User user = user();
        user.setEnabled(true);
        when(userRepository.findByEmail("ana@teste.com")).thenReturn(Optional.of(user));

        userService.resend("ana@teste.com");

        verifyNoInteractions(publisher);
    }

    @Test
    void naoRebaixaOUnicoAdmin() {
        User alvo = user();
        alvo.setId(1L);
        alvo.setRole(UserRole.ADMIN);
        User logado = user();
        logado.setId(2L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(alvo));
        when(userRepository.countByRole(UserRole.ADMIN)).thenReturn(1L);

        assertThrows(IllegalStateException.class,
                () -> userService.updateUserRole(1L, UserRole.USER, logado));
    }
}
