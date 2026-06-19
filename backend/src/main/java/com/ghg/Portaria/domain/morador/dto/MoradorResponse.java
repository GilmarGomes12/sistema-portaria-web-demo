package com.ghg.Portaria.domain.morador.dto;

import com.ghg.Portaria.domain.morador.Morador;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Resposta completa de um morador, incluindo ocupantes e veículos.
 */
public record MoradorResponse(

        Long id,

        // Unidade
        String bloco,
        String apartamento,
        String tipoOcupacao,
        String imobiliaria,

        // Proprietário/Locatário
        String    nome,
        LocalDate dataNasc,
        String    foneResidencial,
        String    foneComercial,
        String    celular,
        String    email,
        String    profissao,

        // Cônjuge
        String    nomeConjuge,
        LocalDate dataNascConjuge,
        String    celularConjuge,
        String    foneComercialConjuge,
        String    emailConjuge,

        // Contato de emergência
        String contatoEmergencia,
        String celularEmergencia,

        // Animais
        boolean possuiAnimais,
        Integer quantidadeAnimais,
        String  quaisAnimais,

        // Observações
        String observacoes,

        // Controle
        boolean       ativo,
        LocalDate     dataCadastro,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm,

        // Relacionamentos
        List<OcupanteDto> ocupantes,
        List<VeiculoDto>  veiculos

) {

    public static MoradorResponse from(Morador m) {
        return new MoradorResponse(
                m.getId(),
                m.getBloco(),
                m.getApartamento(),
                m.getTipoOcupacao().name(),
                m.getImobiliaria(),
                m.getNome(),
                m.getDataNasc(),
                m.getFoneResidencial(),
                m.getFoneComercial(),
                m.getCelular(),
                m.getEmail(),
                m.getProfissao(),
                m.getNomeConjuge(),
                m.getDataNascConjuge(),
                m.getCelularConjuge(),
                m.getFoneComercialConjuge(),
                m.getEmailConjuge(),
                m.getContatoEmergencia(),
                m.getCelularEmergencia(),
                m.isPossuiAnimais(),
                m.getQuantidadeAnimais(),
                m.getQuaisAnimais(),
                m.getObservacoes(),
                m.isAtivo(),
                m.getDataCadastro(),
                m.getCriadoEm(),
                m.getAtualizadoEm(),
                m.getOcupantes().stream()
                        .map(o -> new OcupanteDto(o.getId(), o.getNome(), o.getParentesco(), o.getDataNasc(), o.getCelular()))
                        .toList(),
                m.getVeiculos().stream()
                        .map(v -> new VeiculoDto(v.getId(), v.getMarca(), v.getModelo(), v.getCor(), v.getPlaca()))
                        .toList()
        );
    }
}
