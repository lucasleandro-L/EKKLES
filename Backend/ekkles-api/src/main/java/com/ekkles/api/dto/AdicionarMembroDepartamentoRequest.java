package com.ekkles.api.dto;

public record AdicionarMembroDepartamentoRequest(
        Long liderMembroId,
        Long membroId,
        Long funcaoId // opcional: já pode vincular à função dentro do departamento
) {}