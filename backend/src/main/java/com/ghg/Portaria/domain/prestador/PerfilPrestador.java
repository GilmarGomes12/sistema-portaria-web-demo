package com.ghg.Portaria.domain.prestador;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Perfil permanente e reutilizável do prestador de serviço.
 * Permite rastrear histórico de visitas e controlar acesso recorrente.
 */
@Entity
@Table(name = "perfis_prestador",
    indexes = {
        @Index(name = "idx_perfil_prestador_rg",      columnList = "rg"),
        @Index(name = "idx_perfil_prestador_empresa", columnList = "nome_empresa"),
        @Index(name = "idx_perfil_prestador_nome",    columnList = "nome_prestador"),
        @Index(name = "idx_perfil_prestador_ativo",   columnList = "ativo")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerfilPrestador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Identificação ────────────────────────────────────────────────────────

    @Column(name = "nome_empresa", nullable = false, length = 150)
    private String nomeEmpresa;

    @Column(name = "nome_prestador", nullable = false, length = 150)
    private String nomePrestador;

    /** RG é a chave de busca e unicidade do perfil. */
    @Column(nullable = false, unique = true, length = 30)
    private String rg;

    @Column(nullable = false, length = 20)
    private String telefone;

    // ── Classificação ────────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private CategoriaPrestador categoria = CategoriaPrestador.OUTROS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Periodicidade periodicidade = Periodicidade.ESPORADICA;

    @Column(name = "servico_padrao", length = 200)
    private String servicoPadrao;

    // ── Controle ─────────────────────────────────────────────────────────────

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = Boolean.TRUE;

    @Column(name = "total_visitas", nullable = false)
    @Builder.Default
    private Integer totalVisitas = 0;

    @Column(name = "ultima_visita")
    private OffsetDateTime ultimaVisita;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private OffsetDateTime dataCadastro;

    @PrePersist
    void prePersist() {
        if (dataCadastro == null)  dataCadastro  = OffsetDateTime.now();
        if (categoria == null)     categoria     = CategoriaPrestador.OUTROS;
        if (periodicidade == null) periodicidade = Periodicidade.ESPORADICA;
        if (ativo == null)         ativo         = Boolean.TRUE;
        if (totalVisitas == null)  totalVisitas  = 0;
    }
}
