package com.ghg.Portaria.domain.morador.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ExMoradorResumoResponse(
        Long           id,
        String         bloco,
        String         apartamento,
        String         nome,
        String         tipoOcupacao,
        LocalDate      dataCadastro,
        OffsetDateTime dataSaida,
        String         motivoSaida
) {}
