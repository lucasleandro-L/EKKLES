package com.ekkles.api.dto;

import jakarta.validation.constraints.NotBlank;

public record EntrarIgrejaRequest(
        @NotBlank(message = "Código de convite é obrigatório") String codigoConvite,
        Long usuarioId
) {}
