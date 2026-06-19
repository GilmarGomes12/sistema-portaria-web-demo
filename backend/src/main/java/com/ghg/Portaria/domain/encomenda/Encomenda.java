package com.ghg.Portaria.domain.encomenda;

import com.ghg.Portaria.domain.morador.Morador;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "encomendas",
    indexes = {
        @Index(name = "idx_encomendas_protocolo",         columnList = "protocolo"),
        @Index(name = "idx_encomendas_nome_destinatario", columnList = "nome_destinatario"),
        @Index(name = "idx_encomendas_data_recebimento",  columnList = "data_hora_recebimento"),
        @Index(name = "idx_encomendas_morador_id",        columnList = "morador_id"),
        @Index(name = "idx_encomendas_bloco_apto",        columnList = "bloco,apartamento")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Encomenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String protocolo;

    @Column(name = "data_hora_recebimento", nullable = false)
    private OffsetDateTime dataHoraRecebimento;

    // ── Destinatário ─────────────────────────────────────────────────────────

    @Column(name = "nome_destinatario", nullable = false, length = 150)
    private String nomeDestinatario;

    @Column(nullable = false, length = 10)
    private String bloco;

    @Column(nullable = false, length = 10)
    private String apartamento;

    @Column(length = 20)
    private String telefone;

    // ── Dados da encomenda ───────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_encomenda", nullable = false, length = 20)
    private TipoEncomenda tipoEncomenda;

    @Column(name = "codigo_rastreio", length = 100)
    private String codigoRastreio;

    @Column(name = "empresa_entrega", length = 100)
    private String empresaEntrega;

    @Column(name = "nome_entregador", length = 150)
    private String nomeEntregador;

    @Column(name = "rg_entregador", length = 15)
    private String rgEntregador;

    // ── Portaria ─────────────────────────────────────────────────────────────

    @Column(name = "nome_porteiro", nullable = false, length = 150)
    private String nomePorteiro;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    // ── Retirada ─────────────────────────────────────────────────────────────

    @Column(name = "quem_retirou", length = 150)
    private String quemRetirou;

    @Column(name = "data_hora_retirada")
    private OffsetDateTime dataHoraRetirada;

    // ── Relacionamento ───────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "morador_id")
    private Morador morador;

    // ── Controle ─────────────────────────────────────────────────────────────

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @PrePersist
    void prePersist() {
        if (dataHoraRecebimento == null) dataHoraRecebimento = OffsetDateTime.now();
        if (tipoEncomenda == null)       tipoEncomenda = TipoEncomenda.PACOTE;
        criadoEm   = OffsetDateTime.now();
        atualizadoEm = OffsetDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        atualizadoEm = OffsetDateTime.now();
    }
}
