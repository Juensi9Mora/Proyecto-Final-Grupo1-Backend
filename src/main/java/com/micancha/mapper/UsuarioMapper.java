package com.micancha.mapper;

import com.micancha.dto.UsuarioDto;
import com.micancha.entity.UsuarioEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UsuarioMapper.class})
public interface UsuarioMapper {

    @Mapping(source = "rol.id", target = "rolId", qualifiedByName = "stringToEstadoUsuario")
    UsuarioDto toDto(UsuarioEntity usuarioEntity);
    List<UsuarioDto> toDto(List<UsuarioEntity> usuarioEntitys);
}
