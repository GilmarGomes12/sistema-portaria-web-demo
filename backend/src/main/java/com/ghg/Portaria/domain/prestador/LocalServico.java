package com.ghg.Portaria.domain.prestador;

/** Local onde o serviço será executado. */
public enum LocalServico {
    /** Serviço em apartamento específico — requer bloco e apartamento. */
    APARTAMENTO,
    /** Serviço em área comum do condomínio — bloco e apartamento são nulos. */
    CONDOMINIO
}
