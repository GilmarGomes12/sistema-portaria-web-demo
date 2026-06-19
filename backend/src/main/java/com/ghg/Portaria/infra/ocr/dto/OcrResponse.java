package com.ghg.Portaria.infra.ocr.dto;

public record OcrResponse(
    String placa,
    String confianca,
    String processado_por
) {}
