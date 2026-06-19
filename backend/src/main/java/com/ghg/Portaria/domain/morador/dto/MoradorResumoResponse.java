package com.ghg.Portaria.domain.morador.dto;

import java.time.LocalDate;

/**
 * DTO reduzido para listagem (tabela de busca) — moradores ativos e ex-moradores.
 */
public record MoradorResumoResponse(
        Long      id,
        String    bloco,
        String    apartamento,
        String    nome,
        String    tipoOcupacao,
        LocalDate dataCadastro
) {}
