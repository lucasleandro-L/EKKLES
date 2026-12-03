package com.ekkles.api.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "igrejas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Igreja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String cidadeEstado;

    @Column(nullable = false, unique = true, length = 16)
    private String codigoConvite;

    // Telefone normalizado apenas com dígitos (Chave única do Admin titular)
    @Column(nullable = false, unique = true, length = 15)
    private String adminTelefone;
}