package com.ekkles.api.repository;

import com.ekkles.api.model.InscricaoEvento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InscricaoEventoRepository extends JpaRepository<InscricaoEvento, Long> {
    List<InscricaoEvento> findByEventoId(Long eventoId);
    Optional<InscricaoEvento> findByEventoIdAndMembroId(Long eventoId, Long membroId);
    boolean existsByEventoIdAndMembroId(Long eventoId, Long membroId);
    int countByEventoId(Long eventoId);
}