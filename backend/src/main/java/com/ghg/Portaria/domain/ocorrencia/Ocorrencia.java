package com.ghg.Portaria.domain.ocorrencia;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "ocorrencias",
    indexes = {
        @Index(name = "idx_ocorrencias_data_hora",        columnList = "data_hora"),
        @Index(name = "idx_ocorrencias_nome_funcionario",  columnList = "nome_funcionario"),
        @Index(name = "idx_ocorrencias_status",            columnList = "status")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ocorrencia {

    /** UUID v4 gerado pelo backend (ou fornecido pelo frontend). */
    @Id
    @Column(name = "protocolo", length = 36, nullable = false, updatable = false)
    private String protocolo;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private OffsetDateTime dataHora;

    @Column(name = "nome_funcionario", nullable = false, length = 150)
    private String nomeFuncionario;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OcorrenciaStatus status;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @PrePersist
    void prePersist() {
        if (dataHora == null) dataHora = OffsetDateTime.now();
        if (status   == null) status   = OcorrenciaStatus.ATIVO;
        criadoEm = OffsetDateTime.now();
    }
}
