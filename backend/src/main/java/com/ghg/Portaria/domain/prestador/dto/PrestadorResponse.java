package com.ghg.Portaria.domain.prestador.dto;

import com.ghg.Portaria.domain.prestador.CategoriaPrestador;
import com.ghg.Portaria.domain.prestador.LocalServico;
import com.ghg.Portaria.domain.prestador.Periodicidade;
import com.ghg.Portaria.domain.prestador.Prestador;

import java.time.OffsetDateTime;

/** DTO completo retornado ao visualizar um registro de visita. */
public record PrestadorResponse(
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
        String observacoes,
        // Dados do perfil vinculado
        Long perfilId,
        CategoriaPrestador categoria,
        Periodicidade periodicidade,
        String servicoPadrao,
        Integer totalVisitas,
        OffsetDateTime ultimaVisita,
        // Dados do morador
        Long moradorId,
        String nomeMorador
) {
    public static PrestadorResponse from(Prestador p) {
        String nomeMorador = (p.getMorador() != null) ? p.getMorador().getNome() : null;
        Long moradorId     = (p.getMorador() != null) ? p.getMorador().getId()   : null;

        Long perfilId         = null;
        CategoriaPrestador cat = null;
        Periodicidade per     = null;
        String servPadrao     = null;
        Integer totalVisitas  = null;
        OffsetDateTime ultVis = null;

        if (p.getPerfil() != null) {
            perfilId      = p.getPerfil().getId();
            cat           = p.getPerfil().getCategoria();
            per           = p.getPerfil().getPeriodicidade();
            servPadrao    = p.getPerfil().getServicoPadrao();
            totalVisitas  = p.getPerfil().getTotalVisitas();
            ultVis        = p.getPerfil().getUltimaVisita();
        }

        return new PrestadorResponse(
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
                p.getObservacoes(),
                perfilId,
                cat,
                per,
                servPadrao,
                totalVisitas,
                ultVis,
                moradorId,
                nomeMorador
        );
    }
}
