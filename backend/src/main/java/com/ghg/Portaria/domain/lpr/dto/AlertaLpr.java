package com.ghg.Portaria.domain.lpr.dto;

public record AlertaLpr(
    String placa,
    boolean autorizado,
    String proprietario,
    String unidade,
    String mensagem
) {}
