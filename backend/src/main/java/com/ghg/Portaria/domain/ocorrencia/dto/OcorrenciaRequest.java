package com.ghg.Portaria.domain.ocorrencia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OcorrenciaRequest(
        /** UUID pré-gerado pelo frontend (opcional — backend gera se nulo). */
        String protocolo,

        @NotBlank @Size(max = 150)
        String nomeFuncionario,

        @NotBlank
        String descricao
) {}
