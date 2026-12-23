package com.wboaventura.payment_system.exception;

import org.springframework.security.core.parameters.P;

public class PixException extends RuntimeException{

    public PixException(String message, Throwable cause) {
        super(message, cause);
    }

}
