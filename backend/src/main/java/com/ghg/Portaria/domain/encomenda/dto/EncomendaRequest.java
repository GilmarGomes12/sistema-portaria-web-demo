package com.ghg.Portaria.domain.encomenda.dto;

import com.ghg.Portaria.domain.encomenda.TipoEncomenda;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EncomendaRequest(
        @NotBlank @Size(max = 150) String nomeDestinatario,
        @NotBlank @Size(max = 10)  String bloco,
        @NotBlank @Size(max = 10)  String apartamento,
        @Size(max = 20)            String telefone,

        /** Tipo da encomenda; padrão PACOTE se null. */
        TipoEncomenda tipoEncomenda,

        @Size(max = 100) String codigoRastreio,
        @Size(max = 100) String empresaEntrega,
        @Size(max = 150) String nomeEntregador,

        /** RG do entregador — 8 a 15 caracteres se informado. */
        @Size(max = 15)            String rgEntregador,

        @NotBlank @Size(max = 150) String nomePorteiro,
        String                     observacoes,

        /** FK do morador destinatário — resolvido automaticamente por bloco+apartamento se null. */
        Long moradorId
) {}
