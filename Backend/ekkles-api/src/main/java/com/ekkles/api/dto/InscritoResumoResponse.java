package com.ekkles.api.dto;

import java.time.LocalDateTime;

public record InscritoResumoResponse(
        Long membroId,
        String nome,
        String departamento,
        String funcao,
        LocalDateTime dataConfirmacao
) {}