package com.ghg.Portaria.domain.encomenda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrarRetiradaRequest(
        @NotBlank @Size(max = 150) String quemRetirou
) {}
