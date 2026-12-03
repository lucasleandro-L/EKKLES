package com.ekkles.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "inscricoes_evento",
        uniqueConstraints = @UniqueConstraint(columnNames = {"evento_id", "membro_id"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InscricaoEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "evento_id")
    private Evento evento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "membro_id")
    private Membro membro;

    @Builder.Default
    private LocalDateTime dataConfirmacao = LocalDateTime.now();
}