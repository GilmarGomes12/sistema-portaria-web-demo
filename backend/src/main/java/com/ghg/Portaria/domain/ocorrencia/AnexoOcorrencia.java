package com.ghg.Portaria.domain.ocorrencia;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "anexos_ocorrencias",
    indexes = {
        @Index(name = "idx_anexos_protocolo", columnList = "protocolo_ocorrencia")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnexoOcorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "protocolo_ocorrencia", nullable = false)
    private Ocorrencia ocorrencia;

    /** Bytes da imagem armazenados como BYTEA no PostgreSQL. */
    @Column(name = "imagem_blob", nullable = false)
    private byte[] imagemBlob;

    @Column(name = "nome_arquivo", nullable = false, length = 255)
    private String nomeArquivo;

    /** Detectado por magic bytes — nunca pela extensão do arquivo. */
    @Column(name = "tipo_mime", nullable = false, length = 100)
    private String tipoMime;

    @Column(name = "tamanho_bytes", nullable = false)
    private Long tamanhoBytes;

    @Column(name = "data_upload", nullable = false, updatable = false)
    private OffsetDateTime dataUpload;

    @Column(name = "descricao_anexo", length = 500)
    private String descricaoAnexo;

    @Column(name = "ordem_exibicao", nullable = false)
    private Integer ordemExibicao;

    @PrePersist
    void prePersist() {
        if (dataUpload     == null) dataUpload     = OffsetDateTime.now();
        if (ordemExibicao  == null) ordemExibicao  = 0;
    }
}
