package com.ghg.Portaria.domain.ocorrencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, String> {

    List<Ocorrencia> findAllByOrderByDataHoraDesc();

    @Query("SELECT o FROM Ocorrencia o WHERE o.dataHora >= :inicio AND o.dataHora < :fim ORDER BY o.dataHora DESC")
    List<Ocorrencia> findByDataRange(
            @Param("inicio") OffsetDateTime inicio,
            @Param("fim")    OffsetDateTime fim);
}
