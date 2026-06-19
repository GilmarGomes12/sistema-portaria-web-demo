package com.ghg.Portaria.domain.morador.dto;

/**
 * DTO para veículo (request e response compartilhados).
 */
public record VeiculoDto(
        Long   id,
        String marca,
        String modelo,
        String cor,
        String placa
) {}
