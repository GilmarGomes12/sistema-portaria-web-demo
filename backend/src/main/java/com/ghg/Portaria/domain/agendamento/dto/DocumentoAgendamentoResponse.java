package com.ghg.Portaria.domain.agendamento.dto;

import com.ghg.Portaria.domain.agendamento.TipoDocumentoAgendamento;

import java.time.OffsetDateTime;

public record DocumentoAgendamentoResponse(
        Long id,
        TipoDocumentoAgendamento tipo,
        String nomeArquivo,
        Long tamanhoBytes,
        Integer versao,
        Boolean ativo,
        OffsetDateTime dataUpload,
        String usuarioUpload
) {}
