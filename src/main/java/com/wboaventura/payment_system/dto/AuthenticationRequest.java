package com.wboaventura.payment_system.dto;

public record AuthenticationRequest(

        String email,

        String password

) {
}
