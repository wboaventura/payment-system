package com.wboaventura.payment_system.controller;

import com.wboaventura.payment_system.dto.PixChargeRequest;
import com.wboaventura.payment_system.service.PixService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pix")
@RequiredArgsConstructor
@Tag(name = "PIX")
@SecurityRequirement(name = "bearerAuth")
public class PixController {

    private final PixService pixService;


    @Operation(summary = "Cria uma cobrança PIX imediata",
            description = "Retorna o txid, o copia e cola e o QR Code em Base64")
    @ApiResponse(responseCode = "200", description = "Cobrança criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "401", description = "Não autenticado")
    @ApiResponse(responseCode = "502", description = "Falha na Efí")
    @PostMapping
    public ResponseEntity<String> pixCreateCharge(@RequestBody @Valid PixChargeRequest request) {

        JSONObject response = pixService.pixCreateCharge(request);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.toString());

    }

}
