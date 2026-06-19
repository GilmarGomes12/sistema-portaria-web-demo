package com.ghg.Portaria.domain.morador;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "moradores",
    indexes = {
        @Index(name = "idx_moradores_bloco_apto", columnList = "bloco,apartamento"),
        @Index(name = "idx_moradores_nome",       columnList = "nome"),
        @Index(name = "idx_moradores_ativo",      columnList = "ativo")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Morador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Unidade ──────────────────────────────────────────────────────────────

    @Column(nullable = false, length = 10)
    private String bloco;

    @Column(nullable = false, length = 10)
    private String apartamento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_ocupacao", nullable = false, length = 20)
    private TipoOcupacao tipoOcupacao;

    @Column(length = 150)
    private String imobiliaria;

    // ── Proprietário/Locatário ───────────────────────────────────────────────

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(name = "data_nasc")
    private LocalDate dataNasc;

    @Column(name = "fone_residencial", length = 20)
    private String foneResidencial;

    @Column(name = "fone_comercial", length = 20)
    private String foneComercial;

    @Column(length = 20)
    private String celular;

    @Column(length = 255)
    private String email;

    @Column(length = 100)
    private String profissao;

    // ── Cônjuge ──────────────────────────────────────────────────────────────

    @Column(name = "nome_conjuge", length = 150)
    private String nomeConjuge;

    @Column(name = "data_nasc_conjuge")
    private LocalDate dataNascConjuge;

    @Column(name = "celular_conjuge", length = 20)
    private String celularConjuge;

    @Column(name = "fone_comercial_conjuge", length = 20)
    private String foneComercialConjuge;

    @Column(name = "email_conjuge", length = 255)
    private String emailConjuge;

    // ── Contato de emergência ────────────────────────────────────────────────

    @Column(name = "contato_emergencia", length = 150)
    private String contatoEmergencia;

    @Column(name = "celular_emergencia", length = 20)
    private String celularEmergencia;

    // ── Animais domésticos ───────────────────────────────────────────────────

    @Column(name = "possui_animais", nullable = false)
    @Builder.Default
    private boolean possuiAnimais = false;

    @Column(name = "quantidade_animais")
    private Integer quantidadeAnimais;

    @Column(name = "quais_animais", length = 255)
    private String quaisAnimais;

    // ── Observações ──────────────────────────────────────────────────────────

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    // ── Controle ─────────────────────────────────────────────────────────────

    @Column(nullable = false)
    @Builder.Default
    private boolean ativo = true;

    @Column(name = "data_saida")
    private OffsetDateTime dataSaida;

    @Column(name = "motivo_saida", length = 255)
    private String motivoSaida;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDate dataCadastro;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    // ── Relacionamentos ──────────────────────────────────────────────────────

    @OneToMany(mappedBy = "morador", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OcupanteUnidade> ocupantes = new ArrayList<>();

    @OneToMany(mappedBy = "morador", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Veiculo> veiculos = new ArrayList<>();

    // ── Lifecycle ────────────────────────────────────────────────────────────

    @PrePersist
    void prePersist() {
        if (dataCadastro == null) dataCadastro = LocalDate.now();
        criadoEm = OffsetDateTime.now();
        atualizadoEm = OffsetDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        atualizadoEm = OffsetDateTime.now();
    }
}
