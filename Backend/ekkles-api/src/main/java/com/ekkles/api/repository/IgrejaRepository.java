package com.ekkles.api.repository;

import com.ekkles.api.model.Igreja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IgrejaRepository extends JpaRepository<Igreja, Long> {
    Optional<Igreja> findByCodigoConviteIgnoreCase(String codigoConvite);
    boolean existsByAdminTelefone(String adminTelefone);
    boolean existsByCodigoConviteIgnoreCase(String codigoConvite);
}
