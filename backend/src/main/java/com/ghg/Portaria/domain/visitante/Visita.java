package com.ghg.Portaria.domain.visitante;

import com.ghg.Portaria.domain.morador.Morador;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "visitas",
    indexes = {
        @Index(name = "idx_visitas_codigo",     columnList = "codigo"),
        @Index(name = "idx_visitas_data",       columnList = "data_visita"),
        @Index(name = "idx_visitas_nome",       columnList = "nome_visitante"),
        @Index(name = "idx_visitas_bloco_apto", columnList = "bloco,apartamento"),
        @Index(name = "idx_visitas_perfil_id",  columnList = "perfil_id"),
        @Index(name = "idx_visitas_morador_id", columnList = "morador_id")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Visita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    // ── Destino ──────────────────────────────────────────────────────────────

    @Column(nullable = false, length = 10)
    private String bloco;

    @Column(nullable = false, length = 10)
    private String apartamento;

    // ── Temporalidade ────────────────────────────────────────────────────────

    @Column(name = "data_visita", nullable = false)
    private LocalDate dataVisita;

    @Column(name = "hora_entrada", nullable = false)
    private LocalTime horaEntrada;

    @Column(name = "hora_saida")
    private LocalTime horaSaida;

    // ── Autorização ──────────────────────────────────────────────────────────

    @Column(name = "quem_autorizou", nullable = false, length = 150)
    private String quemAutorizou;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    // ── Nome desnormalizado ──────────────────────────────────────────────────

    @Column(name = "nome_visitante", nullable = false, length = 150)
    private String nomeVisitante;

    // ── Relacionamentos ──────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_id")
    private PerfilVisitante perfil;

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
        if (dataVisita == null) dataVisita = LocalDate.now();
        if (horaEntrada == null) horaEntrada = LocalTime.now().withNano(0);
        criadoEm = OffsetDateTime.now();
        atualizadoEm = OffsetDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        atualizadoEm = OffsetDateTime.now();
    }
}
