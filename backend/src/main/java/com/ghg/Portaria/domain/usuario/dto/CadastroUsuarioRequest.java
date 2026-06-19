package com.ghg.Portaria.domain.usuario.dto;

import com.ghg.Portaria.domain.usuario.PerfilUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CadastroUsuarioRequest(
        @NotBlank @Size(min = 3, max = 150)
        String nome,

        @NotBlank @Email
        String email,

        @NotBlank @Size(min = 6)
        String senha,

        @NotNull
        PerfilUsuario perfil
) {}
