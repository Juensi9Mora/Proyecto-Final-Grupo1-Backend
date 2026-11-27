package com.micancha.dto;

import com.micancha.entity.UsuarioEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioDto(
        Long id,
        @NotNull @NotBlank String nombre,
        @NotNull @NotBlank String telefono,
        @NotNull @NotBlank String email,
        @NotNull @NotBlank String estado,
        @NotNull Long rolId
) {
    /*public static UsuarioDto fromEntity(UsuarioEntity usuario) {
        return new UsuarioDto(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getTelefono(),
                usuario.getEmail(),
                usuario.getEstado(),
                usuario.getRol() != null ? RolDto.fromEntity(usuario.getRol()) : null
        );
    }*/
}
