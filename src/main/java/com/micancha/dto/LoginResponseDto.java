package com.micancha.dto;

public record LoginResponseDto(
        String token,
        String tipoToken,
        Long id,
        String nombre,
        String telefono,
        String email,
        String rol
) {
}
