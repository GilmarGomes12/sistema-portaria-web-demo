package com.ghg.Portaria.domain.agendamento;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "documentos_agendamento",
    indexes = {
        @Index(name = "idx_doc_agendamento_tipo",  columnList = "tipo"),
        @Index(name = "idx_doc_agendamento_ativo", columnList = "ativo")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentoAgendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoDocumentoAgendamento tipo;

    @Column(name = "nome_arquivo", nullable = false, length = 255)
    private String nomeArquivo;

    @Lob
    @Column(name = "conteudo_pdf", nullable = false)
    private byte[] conteudoPdf;

    @Column(name = "tamanho_bytes")
    private Long tamanhoBytes;

    @Column(name = "data_upload", nullable = false)
    private OffsetDateTime dataUpload;

    @Column(name = "usuario_upload", nullable = false, length = 150)
    private String usuarioUpload;

    @Column(nullable = false)
    @Builder.Default
    private Integer versao = 1;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;
}
