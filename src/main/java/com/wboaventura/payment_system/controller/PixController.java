package com.wboaventura.payment_system.controller;

import com.wboaventura.payment_system.dto.PixChargeRequest;
import com.wboaventura.payment_system.service.PixService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pix")
@RequiredArgsConstructor
public class PixController {

    private final PixService pixService;

    @PostMapping
    public ResponseEntity<String> pixCreateCharge(@RequestBody @Valid PixChargeRequest request) {

        JSONObject response = pixService.pixCreateCharge(request);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response.toString());

    }

}
