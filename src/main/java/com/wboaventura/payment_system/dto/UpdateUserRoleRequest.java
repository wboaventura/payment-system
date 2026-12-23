package com.wboaventura.payment_system.dto;

import com.wboaventura.payment_system.enums.UserRole;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(

        @NotNull(message = "A role é obrigatória (USER ou ADMIN)")
        UserRole role

) {
}
