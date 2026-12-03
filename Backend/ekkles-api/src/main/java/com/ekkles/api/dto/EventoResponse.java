package com.ekkles.api.dto;

import java.time.LocalDateTime;

public record EventoResponse(
        Long id,
        String titulo,
        String descricao,
        LocalDateTime dataHora,
        String local,
        String publicoAlvo,
        Long departamentoId,
        Long funcaoId,
        int totalInscritos,
        boolean inscritoPeloUsuarioAtual
) {}