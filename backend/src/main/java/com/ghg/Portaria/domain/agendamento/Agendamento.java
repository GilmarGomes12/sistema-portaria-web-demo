package com.ghg.Portaria.domain.agendamento;

import com.ghg.Portaria.domain.morador.Morador;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "agendamentos",
    indexes = {
        @Index(name = "idx_agendamentos_codigo",        columnList = "codigo"),
        @Index(name = "idx_agendamentos_data_reserva",  columnList = "data_reserva"),
        @Index(name = "idx_agendamentos_nome_morador",  columnList = "nome_morador"),
        @Index(name = "idx_agendamentos_morador_id",    columnList = "morador_id"),
        @Index(name = "idx_agendamentos_local_periodo", columnList = "local_reserva,data_reserva,periodo")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    // ── Morador ──────────────────────────────────────────────────────────────

    @Column(name = "nome_morador", nullable = false, length = 150)
    private String nomeMorador;

    @Column(nullable = false, length = 10)
    private String bloco;

    @Column(nullable = false, length = 10)
    private String apartamento;

    // ── Reserva ──────────────────────────────────────────────────────────────

    @Column(name = "data_reserva", nullable = false)
    private LocalDate dataReserva;

    @Column(name = "local_reserva", nullable = false, length = 100)
    private String localReserva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PeriodoReserva periodo;

    // ── Contato ──────────────────────────────────────────────────────────────

    @Column(name = "telefone_contato", length = 20)
    private String telefoneContato;

    @Column(name = "email_contato", length = 255)
    private String emailContato;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    // ── Status ───────────────────────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatusAgendamento status = StatusAgendamento.ATIVO;

    // ── Vínculo morador ───────────────────────────────────────────────────────

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "morador_id")
    private Morador morador;

    // ── Auditoria ─────────────────────────────────────────────────────────────

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @PrePersist
    void prePersist() {
        criadoEm = atualizadoEm = OffsetDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        atualizadoEm = OffsetDateTime.now();
    }
}
