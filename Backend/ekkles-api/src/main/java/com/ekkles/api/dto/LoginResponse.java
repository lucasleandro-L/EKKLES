package com.ekkles.api.dto;

public record LoginResponse(
        String token,
        Long usuarioId,
        String nome,
        String email,
        String telefone,
        String perfil,
        Long igrejaId,
        String igrejaNome,
        String codigoConvite
) {}