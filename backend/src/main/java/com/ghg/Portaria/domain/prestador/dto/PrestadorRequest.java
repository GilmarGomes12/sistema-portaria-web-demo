package com.ghg.Portaria.domain.prestador.dto;

import com.ghg.Portaria.domain.prestador.LocalServico;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record PrestadorRequest(
        @NotBlank @Size(max = 150) String nomePrestador,
        @NotBlank @Size(max = 30)  String rg,
        @NotBlank @Size(max = 20)  String telefone,

        @Size(max = 150) String nomeEmpresa,
        @Size(max = 200) String servico,

        @NotNull LocalServico localServico,

        /** Obrigatório quando localServico = APARTAMENTO. */
        @Size(max = 10) String bloco,
        @Size(max = 10) String apartamento,

        /** Auto-preenchida no servidor quando null. */
        OffsetDateTime dataHoraEntrada,
        OffsetDateTime dataHoraSaida,

        @NotBlank @Size(max = 150) String quemAutorizou,
        String observacoes,

        /** ID do perfil vinculado (auto-resolvido por RG no servidor). */
        Long perfilId,

        /** ID do morador — auto-buscado por bloco+apartamento quando null. */
        Long moradorId
) {}
