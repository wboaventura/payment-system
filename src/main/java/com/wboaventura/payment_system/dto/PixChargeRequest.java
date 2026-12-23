package com.wboaventura.payment_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PixChargeRequest(

        @NotBlank(message = "O valor é obrigatório")
        @Pattern(regexp = "^\\d+\\.\\d{2}$", message = "O valor deve estar no formato 0.00")
        String valor,

        @NotBlank(message = "O nome do pagador é obrigatório")
        String nomeDevedor,

        @NotBlank(message = "O CPF do pagador é obrigatório")
        @Pattern(regexp = "^\\d{11}$", message = "O CPF deve conter 11 dígitos numéricos")
        String cpfDevedor,

        @Size(max = 140, message = "A descrição deve ter no máximo 140 caracteres")
        String solicitacaoPagador,

        List<InfoAdicionalDTO> infoAdicionais

) {

    public record InfoAdicionalDTO(String nome, String valor) {}

}
