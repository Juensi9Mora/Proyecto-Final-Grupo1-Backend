package com.micancha.mapper;

import com.micancha.dto.UsuarioDto;
import com.micancha.entity.UsuarioEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = EstadoUsuarioMapper.class)
public interface UsuarioMapper {

    @Mapping(source = "rolId", target = "rolId", qualifiedByName = "stringToEstadoUsuario")
    UsuarioDto toDto(UsuarioEntity usuarioEntity);
    List<UsuarioDto> toDto(List<UsuarioEntity> usuarioEntitys);
}
