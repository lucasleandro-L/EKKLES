package com.ekkles.api.controller;

import com.ekkles.api.dto.*;
import com.ekkles.api.service.DepartamentoMembroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/departamentos/{departamentoId}/membros")
@RequiredArgsConstructor
public class DepartamentoMembroController {

    private final DepartamentoMembroService departamentoMembroService;

    // Lista membros cadastrados na mesma igreja para o líder selecionar
    @GetMapping("/disponiveis")
    public ResponseEntity<List<MembroResumo>> listarMembrosIgreja(
            @PathVariable Long departamentoId,
            @RequestParam Long liderMembroId
    ) {
        return ResponseEntity.ok(
                departamentoMembroService.listarMembrosDisponiveisDaIgreja(departamentoId, liderMembroId)
        );
    }

    // Adiciona membro da mesma igreja ao departamento
    @PostMapping
    public ResponseEntity<Void> adicionarMembro(
            @PathVariable Long departamentoId,
            @RequestBody AdicionarMembroDepartamentoRequest request
    ) {
        departamentoMembroService.adicionarMembroAoDepartamento(departamentoId, request);
        return ResponseEntity.ok().build();
    }

    // Remove membro do departamento
    @DeleteMapping("/{membroId}")
    public ResponseEntity<Void> removerMembro(
            @PathVariable Long departamentoId,
            @PathVariable Long membroId,
            @RequestParam Long liderMembroId
    ) {
        departamentoMembroService.removerMembroDoDepartamento(departamentoId, membroId, liderMembroId);
        return ResponseEntity.noContent().build();
    }
}