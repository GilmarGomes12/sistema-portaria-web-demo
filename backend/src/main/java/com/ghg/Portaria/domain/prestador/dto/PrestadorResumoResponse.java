package com.ghg.Portaria.domain.prestador.dto;

import com.ghg.Portaria.domain.prestador.CategoriaPrestador;
import com.ghg.Portaria.domain.prestador.LocalServico;
import com.ghg.Portaria.domain.prestador.Prestador;

import java.time.OffsetDateTime;

/** Projeção resumida usada na tabela de listagem. */
public record PrestadorResumoResponse(
        Long id,
        String nomePrestador,
        String rg,
        String telefone,
        String nomeEmpresa,
        String servico,
        LocalServico localServico,
        String bloco,
        String apartamento,
        OffsetDateTime dataHoraEntrada,
        OffsetDateTime dataHoraSaida,
        String quemAutorizou,
        CategoriaPrestador categoria
) {
    public static PrestadorResumoResponse from(Prestador p) {
        CategoriaPrestador cat = (p.getPerfil() != null) ? p.getPerfil().getCategoria() : null;
        return new PrestadorResumoResponse(
                p.getId(),
                p.getNomePrestador(),
                p.getRg(),
                p.getTelefone(),
                p.getNomeEmpresa(),
                p.getServico(),
                p.getLocalServico(),
                p.getBloco(),
                p.getApartamento(),
                p.getDataHoraEntrada(),
                p.getDataHoraSaida(),
                p.getQuemAutorizou(),
                cat
        );
    }
}
