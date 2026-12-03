package com.ekkles.api.controller;

import com.ekkles.api.dto.*;
import com.ekkles.api.service.EventoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
public class EventoController {

    private final EventoService eventoService;

    @GetMapping
    public ResponseEntity<List<EventoResponse>> listar(
            @RequestParam(required = false) Long membroId,
            @RequestParam(defaultValue = "false") boolean apenasMeusDepartamentos
    ) {
        return ResponseEntity.ok(eventoService.listarEventos(membroId, apenasMeusDepartamentos));
    }

    @PostMapping
    public ResponseEntity<EventoResponse> criar(@Valid @RequestBody EventoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.criar(request));
    }

    @PostMapping("/{eventoId}/inscrever")
    public ResponseEntity<Void> inscrever(
            @PathVariable Long eventoId,
            @RequestParam Long membroId
    ) {
        eventoService.inscreverMembro(eventoId, membroId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{eventoId}/inscrever")
    public ResponseEntity<Void> cancelarInscricao(
            @PathVariable Long eventoId,
            @RequestParam Long membroId
    ) {
        eventoService.cancelarInscricao(eventoId, membroId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{eventoId}/inscritos")
    public ResponseEntity<List<InscritoResumoResponse>> listarInscritos(@PathVariable Long eventoId) {
        return ResponseEntity.ok(eventoService.listarInscritos(eventoId));
    }
}