package com.micancha.mapper;

import com.micancha.emuns.EstadoRol;
import org.mapstruct.Named;

public class EstadoUsuarioMapper {

    @Named("stringToEstadoUsuario")
    public static EstadoRol stringToEstadoUsuario(String estadoUsuario){
        if(estadoUsuario == null) return null;

        return switch (estadoUsuario.toUpperCase()){
            case "ACTIVO" -> EstadoRol.ACTIVO;
            case "INACTIVO" -> EstadoRol.INACTIVO;
            default -> null;
        };
    }
}
