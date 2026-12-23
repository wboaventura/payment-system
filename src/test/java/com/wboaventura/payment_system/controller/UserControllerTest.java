package com.wboaventura.payment_system.controller;

import com.wboaventura.payment_system.enums.VerificationResult;
import com.wboaventura.payment_system.exception.ApiExceptionHandler;
import com.wboaventura.payment_system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock UserService userService;
    @InjectMocks UserController controller;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void cadastroInvalidoRetorna400() throws Exception {
        mvc.perform(post("/api/v1/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ana","email":"invalido","password":"123"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void codigoInvalidoRetorna400() throws Exception {
        when(userService.verify("x")).thenReturn(VerificationResult.INVALID_CODE);

        mvc.perform(get("/api/v1/user/verify").param("code", "x"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reenvioRetorna202() throws Exception {
        mvc.perform(post("/api/v1/user/resend").param("email", "ana@teste.com"))
                .andExpect(status().isAccepted());

        verify(userService).resend("ana@teste.com");
    }
}
