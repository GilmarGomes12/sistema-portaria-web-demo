package com.ghg.Portaria.domain.ocorrencia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnexoOcorrenciaRepository extends JpaRepository<AnexoOcorrencia, Long> {

    List<AnexoOcorrencia> findByOcorrenciaProtocoloOrderByOrdemExibicaoAsc(String protocolo);

    long countByOcorrenciaProtocolo(String protocolo);

    void deleteByOcorrenciaProtocolo(String protocolo);
}
