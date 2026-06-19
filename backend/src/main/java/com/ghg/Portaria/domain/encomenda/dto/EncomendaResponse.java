package com.ghg.Portaria.domain.encomenda.dto;

import com.ghg.Portaria.domain.encomenda.Encomenda;
import com.ghg.Portaria.domain.encomenda.TipoEncomenda;

import java.time.OffsetDateTime;

public record EncomendaResponse(
        Long           id,
        String         protocolo,
        OffsetDateTime dataHoraRecebimento,
        String         nomeDestinatario,
        String         bloco,
        String         apartamento,
        String         telefone,
        TipoEncomenda  tipoEncomenda,
        String         codigoRastreio,
        String         empresaEntrega,
        String         nomeEntregador,
        String         rgEntregador,
        String         nomePorteiro,
        String         observacoes,
        String         quemRetirou,
        OffsetDateTime dataHoraRetirada,
        Long           moradorId,
        String         nomeMorador,
        boolean        pendente
) {
    public static EncomendaResponse from(Encomenda e) {
        return new EncomendaResponse(
                e.getId(),
                e.getProtocolo(),
                e.getDataHoraRecebimento(),
                e.getNomeDestinatario(),
                e.getBloco(),
                e.getApartamento(),
                e.getTelefone(),
                e.getTipoEncomenda(),
                e.getCodigoRastreio(),
                e.getEmpresaEntrega(),
                e.getNomeEntregador(),
                e.getRgEntregador(),
                e.getNomePorteiro(),
                e.getObservacoes(),
                e.getQuemRetirou(),
                e.getDataHoraRetirada(),
                e.getMorador() != null ? e.getMorador().getId() : null,
                e.getMorador() != null ? e.getMorador().getNome() : null,
                e.getQuemRetirou() == null
        );
    }
}
