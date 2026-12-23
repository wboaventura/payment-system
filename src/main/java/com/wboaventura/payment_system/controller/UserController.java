package com.wboaventura.payment_system.controller;

import com.wboaventura.payment_system.dto.UpdateUserRoleRequest;
import com.wboaventura.payment_system.dto.UserRequest;
import com.wboaventura.payment_system.dto.UserResponse;
import com.wboaventura.payment_system.entity.User;
import com.wboaventura.payment_system.enums.VerificationResult;
import com.wboaventura.payment_system.service.TokenService;
import com.wboaventura.payment_system.service.UserService;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody @Valid UserRequest userRequest)
            throws MessagingException, UnsupportedEncodingException {
        User user = userRequest.toModel();
        UserResponse userSaved = userService.registerUser(user);

        return ResponseEntity.ok().body(userSaved);
    }

    @GetMapping("/verify")
    public ResponseEntity<Map<String, String>> verifyUser(@RequestParam("code") String code) {
        VerificationResult result = userService.verify(code);

        return switch (result) {
            case SUCCESS -> ResponseEntity.ok(
                    Map.of("message", "Conta verificada com sucesso!")
            );
            case ALREADY_VERIFIED -> ResponseEntity.ok(
                    Map.of("message", "Esta conta já foi verificada anteriormente.")
            );
            case INVALID_CODE -> ResponseEntity.badRequest().body(
                    Map.of("error", "Código de verificação inválido ou expirado.")
            );

        };
    }

    @PostMapping("/resend")
    public ResponseEntity<Void> resend(@RequestParam String email) {
        userService.resend(email);

        return ResponseEntity.accepted().build();

    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateRole(
            @PathVariable long id,
            @RequestBody @Valid UpdateUserRoleRequest roleRequest,
            @AuthenticationPrincipal User authenticatedAdmin) {

        UserResponse response = userService.updateUserRole(id, roleRequest.role(), authenticatedAdmin);
        return ResponseEntity.ok(response);
    }

}

