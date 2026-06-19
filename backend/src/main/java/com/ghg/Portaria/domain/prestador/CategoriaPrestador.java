package com.ghg.Portaria.domain.prestador;

/** Categoria do prestador de serviço conforme regra de negócio v1.6.0+. */
public enum CategoriaPrestador {
    /** Trabalha todos os dias — acesso diário regular. */
    FUNCIONARIO_FIXO,
    /** Periodicidade definida — não diária. */
    FUNCIONARIO_EVENTUAL,
    /** Manutenção regular contratada pelo condomínio. */
    PRESTADOR_CONDOMINIO,
    /** Serviços esporádicos em apartamentos. */
    PRESTADOR_MANUTENCAO,
    /** Entregas e serviços rápidos. */
    PRESTADOR_ENTREGA,
    /** Casos especiais não classificados. */
    OUTROS
}
