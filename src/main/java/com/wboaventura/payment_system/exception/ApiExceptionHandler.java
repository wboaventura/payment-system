package com.wboaventura.payment_system.exception;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistsException.class)
    ProblemDetail emailDuplicado() {

        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "E-mail já cadastrado");

    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail falhaDeLogin() {

        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Não foi possivel autenticar");

    }

    @ExceptionHandler(PixException.class)
    ProblemDetail falhaNoPix(PixException e) {
        log.error("Falha no PIX", e);

        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Falha ao processar o PIX");

    }

    @ExceptionHandler(EntityNotFoundException.class)
    ProblemDetail naoEncontrado(EntityNotFoundException e) {

        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    ProblemDetail regraViolada(RuntimeException e) {

        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

}
