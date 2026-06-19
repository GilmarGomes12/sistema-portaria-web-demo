package com.ghg.Portaria.domain.morador;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ocupantes_unidade",
    indexes = @Index(name = "idx_ocupantes_morador", columnList = "morador_id"))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OcupanteUnidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "morador_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Morador morador;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 50)
    private String parentesco;

    @Column(name = "data_nasc")
    private java.time.LocalDate dataNasc;

    @Column(length = 20)
    private String celular;
}
