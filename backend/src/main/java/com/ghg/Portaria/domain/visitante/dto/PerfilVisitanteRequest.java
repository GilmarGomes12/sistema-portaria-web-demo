package com.ghg.Portaria.domain.visitante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilVisitanteRequest(
        @NotBlank @Size(max = 150) String nome,
        @Size(max = 30) String rg,
        @Size(max = 20) String telefone
) {}
