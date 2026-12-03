package com.ekkles.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank String nome,
        @Email @NotBlank String email,
        String telefone,
        @NotBlank String senha
) {}