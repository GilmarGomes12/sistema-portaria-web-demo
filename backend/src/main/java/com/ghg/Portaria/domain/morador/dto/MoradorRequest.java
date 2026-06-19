package com.ghg.Portaria.domain.morador.dto;

import com.ghg.Portaria.domain.morador.TipoOcupacao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Payload para criação e atualização de morador.
 * Todos os campos de texto são validados quanto ao tamanho máximo para
 * prevenir ataques de payload excessivamente grande.
 */
public record MoradorRequest(

        // ── Unidade ─────────────────────────────────────────────────────────

        @NotBlank
        @Size(max = 10)
        String bloco,

        @NotBlank
        @Size(max = 10)
        String apartamento,

        @NotNull
        TipoOcupacao tipoOcupacao,

        @Size(max = 150)
        String imobiliaria,

        // ── Proprietário/Locatário ───────────────────────────────────────────

        @NotBlank
        @Size(max = 150)
        String nome,

        LocalDate dataNasc,

        @Size(max = 20)
        String foneResidencial,

        @Size(max = 20)
        String foneComercial,

        @Size(max = 20)
        String celular,

        @Email
        @Size(max = 255)
        String email,

        @Size(max = 100)
        String profissao,

        // ── Cônjuge ──────────────────────────────────────────────────────────

        @Size(max = 150)
        String nomeConjuge,

        LocalDate dataNascConjuge,

        @Size(max = 20)
        String celularConjuge,

        @Size(max = 20)
        String foneComercialConjuge,

        @Email
        @Size(max = 255)
        String emailConjuge,

        // ── Contato de emergência ────────────────────────────────────────────

        @Size(max = 150)
        String contatoEmergencia,

        @Size(max = 20)
        String celularEmergencia,

        // ── Animais domésticos ───────────────────────────────────────────────

        boolean possuiAnimais,

        @Min(0) @Max(99)
        Integer quantidadeAnimais,

        @Size(max = 255)
        String quaisAnimais,

        // ── Observações ──────────────────────────────────────────────────────

        @Size(max = 2000)
        String observacoes,

        // ── Relacionamentos ──────────────────────────────────────────────────

        @Valid
        List<OcupanteDto> ocupantes,

        @Valid
        List<VeiculoDto> veiculos

) {}
