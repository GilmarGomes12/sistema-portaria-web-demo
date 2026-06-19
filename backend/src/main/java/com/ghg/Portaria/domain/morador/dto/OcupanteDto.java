package com.ghg.Portaria.domain.morador.dto;

import java.time.LocalDate;

/**
 * DTO para ocupante adicional da unidade (request e response compartilhados).
 */
public record OcupanteDto(
        Long      id,
        String    nome,
        String    parentesco,
        LocalDate dataNasc,
        String    celular
) {}
