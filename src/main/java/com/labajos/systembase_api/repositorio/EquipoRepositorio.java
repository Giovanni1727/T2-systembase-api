package com.labajos.systembase_api.repositorio;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.labajos.systembase_api.modelos.Equipo;

public interface EquipoRepositorio extends JpaRepository<Equipo, Long> {
    List<Equipo> findByEmpresaId(Long empresaId);
    Optional<Equipo> findBySerie(String serie);
    boolean existsBySerieIgnoreCase(String serie);
    boolean existsBySerieIgnoreCaseAndIdNot(String serie, Long id);
}