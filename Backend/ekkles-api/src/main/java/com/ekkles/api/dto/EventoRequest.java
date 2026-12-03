package com.ekkles.api.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public record EventoRequest(
        @NotBlank(message = "Título é obrigatório") String titulo,
        String descricao,
        LocalDateTime dataHora,
        String local,
        Long departamentoId,
        Long funcaoId
) {}