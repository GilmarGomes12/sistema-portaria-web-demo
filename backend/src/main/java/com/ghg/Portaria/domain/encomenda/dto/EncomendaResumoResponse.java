package com.ghg.Portaria.domain.encomenda.dto;

import com.ghg.Portaria.domain.encomenda.Encomenda;
import com.ghg.Portaria.domain.encomenda.TipoEncomenda;

import java.time.OffsetDateTime;

/** DTO resumido usado na tabela de listagem. */
public record EncomendaResumoResponse(
        Long           id,
        String         protocolo,
        OffsetDateTime dataHoraRecebimento,
        String         nomeDestinatario,
        String         bloco,
        String         apartamento,
        TipoEncomenda  tipoEncomenda,
        String         codigoRastreio,
        String         empresaEntrega,
        String         nomeEntregador,
        String         rgEntregador,
        String         nomePorteiro,
        String         quemRetirou,
        OffsetDateTime dataHoraRetirada,
        String         observacoes,
        String         telefone,
        boolean        pendente
) {
    public static EncomendaResumoResponse from(Encomenda e) {
        return new EncomendaResumoResponse(
                e.getId(),
                e.getProtocolo(),
                e.getDataHoraRecebimento(),
                e.getNomeDestinatario(),
                e.getBloco(),
                e.getApartamento(),
                e.getTipoEncomenda(),
                e.getCodigoRastreio(),
                e.getEmpresaEntrega(),
                e.getNomeEntregador(),
                e.getRgEntregador(),
                e.getNomePorteiro(),
                e.getQuemRetirou(),
                e.getDataHoraRetirada(),
                e.getObservacoes(),
                e.getTelefone(),
                e.getQuemRetirou() == null
        );
    }
}
