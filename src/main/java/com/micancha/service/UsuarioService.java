package com.micancha.service;

import com.micancha.dto.UsuarioDto;
import com.micancha.entity.UsuarioEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    Page<UsuarioDto> findAll(Pageable pageable);
    UsuarioDto findById (Long id);
    UsuarioDto save(UsuarioDto usuarioDto);
    UsuarioDto update(Long id, UsuarioDto usuarioDto);
    void deleteById(Long id);
    Optional<UsuarioDto> findByEmail(String email);}

