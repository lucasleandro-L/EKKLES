package com.ekkles.api.controller;

import com.ekkles.api.dto.*;
import com.ekkles.api.service.IgrejaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/igrejas")
@RequiredArgsConstructor
public class IgrejaController {

    private final IgrejaService igrejaService;

    @PostMapping
    public ResponseEntity<IgrejaResponse> criarIgreja(@Valid @RequestBody CriarIgrejaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(igrejaService.cadastrarIgrejaComAdmin(request));
    }

    @PostMapping("/entrar")
    public ResponseEntity<IgrejaResponse> entrarNaIgreja(@Valid @RequestBody EntrarIgrejaRequest request) {
        return ResponseEntity.ok(igrejaService.entrarPorCodigo(request));
    }
}