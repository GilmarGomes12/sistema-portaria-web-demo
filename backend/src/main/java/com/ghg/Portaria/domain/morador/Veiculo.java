package com.ghg.Portaria.domain.morador;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "veiculos",
    indexes = {
        @Index(name = "idx_veiculos_morador", columnList = "morador_id"),
        @Index(name = "idx_veiculos_placa",   columnList = "placa")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "morador_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Morador morador;

    @Column(length = 50)
    private String marca;

    @Column(length = 50)
    private String modelo;

    @Column(length = 30)
    private String cor;

    @Column(length = 10)
    private String placa;
}
