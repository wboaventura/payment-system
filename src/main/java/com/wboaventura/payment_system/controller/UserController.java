package com.wboaventura.payment_system.controller;

import com.wboaventura.payment_system.dto.UpdateUserRoleRequest;
import com.wboaventura.payment_system.dto.UserRequest;
import com.wboaventura.payment_system.dto.UserResponse;
import com.wboaventura.payment_system.entity.User;
import com.wboaventura.payment_system.enums.VerificationResult;
import com.wboaventura.payment_system.service.TokenService;
import com.wboaventura.payment_system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Usuário")
public class UserController {

    private final UserService userService;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;

    @Operation(summary = "Cadastra um usuário")
    @ApiResponse(responseCode = "200", description = "Usuário cadastrado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "E-mail já cadastrado")
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody @Valid UserRequest userRequest)
            throws MessagingException, UnsupportedEncodingException {
        User user = userRequest.toModel();
        UserResponse userSaved = userService.registerUser(user);

        return ResponseEntity.ok().body(userSaved);
    }

    @Operation(summary = "Ativa a conta pelo códigorecebido")
    @ApiResponse(responseCode = "200", description = "Conta ativa")
    @ApiResponse(responseCode = "400", description = "Código inválido")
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

    @Operation(summary = "Reenvia o e-mail de verificação")
    @ApiResponse(responseCode = "202", description = "Solicitação aceita")
    @PostMapping("/resend")
    public ResponseEntity<Void> resend(@RequestParam String email) {
        userService.resend(email);

        return ResponseEntity.accepted().build();

    }

    @Operation(summary = "Altera o perfil de um usuário (somente ADMIN)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "200", description = "Perfil atualizado")
    @ApiResponse(responseCode = "403", description = "Sem permissão")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    @ApiResponse(responseCode = "409", description = "Regra de negócio violada")
    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateRole(
            @PathVariable long id,
            @RequestBody @Valid UpdateUserRoleRequest roleRequest,
            @Parameter(hidden = true) @AuthenticationPrincipal User authenticatedAdmin) {

        UserResponse response = userService.updateUserRole(id, roleRequest.role(), authenticatedAdmin);
        return ResponseEntity.ok(response);
    }

}

