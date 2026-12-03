package com.ekkles.api.dto;

public record IgrejaResponse(
        Long id,
        String nome,
        String cidadeEstado,
        String codigoConvite,
        String adminTelefone,
        Long adminUsuarioId
) {}
