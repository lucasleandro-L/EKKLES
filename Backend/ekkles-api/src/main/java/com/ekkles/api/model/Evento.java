package com.ekkles.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "eventos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    private String descricao;

    private LocalDateTime dataHora;

    private String local;

    @Enumerated(EnumType.STRING)
    private TipoEvento tipo;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatusEvento status = StatusEvento.AGENDADO;

    @ManyToOne
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    @ManyToOne
    @JoinColumn(name = "funcao_id")
    private Funcao funcao;
}