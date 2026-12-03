package com.ekkles.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "departamentos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Departamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String descricao;

    @ManyToOne
    @JoinColumn(name = "igreja_id")
    private Igreja igreja;

    @ManyToOne
    @JoinColumn(name = "lider_membro_id")
    private Membro lider;

    @ManyToMany
    @JoinTable(
            name = "departamento_membros",
            joinColumns = @JoinColumn(name = "departamento_id"),
            inverseJoinColumns = @JoinColumn(name = "membro_id")
    )
    @Builder.Default
    private Set<Membro> membros = new HashSet<>();
}
