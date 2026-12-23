package com.wboaventura.payment_system.controller;

import com.wboaventura.payment_system.exception.PixException;
import com.wboaventura.payment_system.service.PixService;
import org.json.JSONObject;
import com.wboaventura.payment_system.exception.ApiExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PixControllerTest {

    private static final String BODY = """
            {"valor":"10.00","nomeDevedor":"Ana","cpfDevedor":"12345678909"}
            """;

    @Mock PixService pixService;
    @InjectMocks PixController controller;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void criaCobranca() throws Exception {
        when(pixService.pixCreateCharge(any()))
                .thenReturn(new JSONObject().put("txid", "abc"));

        mvc.perform(post("/api/v1/pix")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.txid").value("abc"));
    }

    @Test
    void valorInvalidoRetorna400() throws Exception {
        mvc.perform(post("/api/v1/pix")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("10.00", "10")))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(pixService);
    }

    @Test
    void falhaNaEfiRetorna502() throws Exception {
        when(pixService.pixCreateCharge(any()))
                .thenThrow(new PixException("erro", new RuntimeException()));

        mvc.perform(post("/api/v1/pix")
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadGateway());
    }
}
