package com.ghg.Portaria.domain.prestador.dto;

import com.ghg.Portaria.domain.prestador.CategoriaPrestador;
import com.ghg.Portaria.domain.prestador.Periodicidade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilPrestadorRequest(
        @NotBlank @Size(max = 150) String nomeEmpresa,
        @NotBlank @Size(max = 150) String nomePrestador,
        @NotBlank @Size(max = 30)  String rg,
        @NotBlank @Size(max = 20)  String telefone,
        CategoriaPrestador categoria,
        Periodicidade periodicidade,
        @Size(max = 200) String servicoPadrao,
        String observacoes
) {}
