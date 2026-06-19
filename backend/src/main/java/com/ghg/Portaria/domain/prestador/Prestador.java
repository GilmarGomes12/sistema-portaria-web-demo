package com.ghg.Portaria.domain.prestador;

import com.ghg.Portaria.domain.morador.Morador;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Registro pontual de entrada/saída de um prestador de serviço.
 * Dados do prestador são desnormalizados para preservar o histórico
 * mesmo que o perfil seja alterado ou desativado.
 */
@Entity
@Table(name = "prestadores",
    indexes = {
        @Index(name = "idx_prestadores_rg",         columnList = "rg"),
        @Index(name = "idx_prestadores_nome",       columnList = "nome_prestador"),
        @Index(name = "idx_prestadores_empresa",    columnList = "nome_empresa"),
        @Index(name = "idx_prestadores_entrada",    columnList = "data_hora_entrada"),
        @Index(name = "idx_prestadores_perfil_id",  columnList = "perfil_id"),
        @Index(name = "idx_prestadores_morador_id", columnList = "morador_id"),
        @Index(name = "idx_prestadores_bloco_apto", columnList = "bloco,apartamento")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Prestador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Identificação (desnormalizada) ───────────────────────────────────────

    @Column(name = "nome_prestador", nullable = false, length = 150)
    private String nomePrestador;

    @Column(nullable = false, length = 30)
    private String rg;

    @Column(nullable = false, length = 20)
    private String telefone;

    @Column(name = "nome_empresa", length = 150)
    private String nomeEmpresa;

    @Column(length = 200)
    private String servico;

    // ── Destino ──────────────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "local_servico", nullable = false, length = 20)
    @Builder.Default
    private LocalServico localServico = LocalServico.CONDOMINIO;

    /** Nulo quando localServico = CONDOMINIO. */
    @Column(length = 10)
    private String bloco;

    /** Nulo quando localServico = CONDOMINIO. */
    @Column(length = 10)
    private String apartamento;

    // ── Temporalidade ────────────────────────────────────────────────────────

    @Column(name = "data_hora_entrada", nullable = false)
    private OffsetDateTime dataHoraEntrada;

    @Column(name = "data_hora_saida")
    private OffsetDateTime dataHoraSaida;

    // ── Autorização ──────────────────────────────────────────────────────────

    @Column(name = "quem_autorizou", nullable = false, length = 150)
    private String quemAutorizou;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    // ── Relacionamentos opcionais ─────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_id")
    private PerfilPrestador perfil;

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
        if (dataHoraEntrada == null) dataHoraEntrada = OffsetDateTime.now();
        if (localServico == null)    localServico    = LocalServico.CONDOMINIO;
        criadoEm     = OffsetDateTime.now();
        atualizadoEm = OffsetDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        atualizadoEm = OffsetDateTime.now();
    }
}
