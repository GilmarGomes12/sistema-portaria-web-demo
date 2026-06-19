package com.ghg.Portaria.domain.prestador.dto;

import com.ghg.Portaria.domain.prestador.CategoriaPrestador;
import com.ghg.Portaria.domain.prestador.PerfilPrestador;
import com.ghg.Portaria.domain.prestador.Periodicidade;

import java.time.OffsetDateTime;

public record PerfilPrestadorResponse(
        Long id,
        String nomeEmpresa,
        String nomePrestador,
        String rg,
        String telefone,
        CategoriaPrestador categoria,
        Periodicidade periodicidade,
        String servicoPadrao,
        String observacoes,
        Boolean ativo,
        Integer totalVisitas,
        OffsetDateTime ultimaVisita,
        OffsetDateTime dataCadastro
) {
    public static PerfilPrestadorResponse from(PerfilPrestador p) {
        return new PerfilPrestadorResponse(
                p.getId(),
                p.getNomeEmpresa(),
                p.getNomePrestador(),
                p.getRg(),
                p.getTelefone(),
                p.getCategoria(),
                p.getPeriodicidade(),
                p.getServicoPadrao(),
                p.getObservacoes(),
                p.getAtivo(),
                p.getTotalVisitas(),
                p.getUltimaVisita(),
                p.getDataCadastro()
        );
    }
}
