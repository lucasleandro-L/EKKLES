package com.ekkles.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CriarIgrejaRequest(
        @NotBlank(message = "Nome da igreja é obrigatório") String nomeIgreja,
        String cidadeEstado,
        @NotBlank(message = "Nome do administrador é obrigatório") String nomeAdmin,
        @NotBlank(message = "Telefone do administrador é obrigatório") String telefoneAdmin,
        String emailAdmin,
        String senhaAdmin
) {}