package com.ghg.Portaria.domain.usuario.dto;

import com.ghg.Portaria.domain.usuario.PerfilUsuario;
import com.ghg.Portaria.domain.usuario.Usuario;

import java.time.OffsetDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        PerfilUsuario perfil,
        boolean ativo,
        OffsetDateTime criadoEm
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
                u.getId(), u.getNome(), u.getEmail(),
                u.getPerfil(), u.isAtivo(), u.getCriadoEm()
        );
    }
}
