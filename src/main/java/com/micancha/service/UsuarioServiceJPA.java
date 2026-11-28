package com.micancha.service;

import com.micancha.dto.UsuarioDto;
import com.micancha.dto.UsuarioRequestDto;
import com.micancha.emuns.EstadoUsuario;
import com.micancha.entity.RolEntity;
import com.micancha.entity.UsuarioEntity;
import com.micancha.exception.DatosInvalidosException;
import com.micancha.exception.UsuarioDuplicadoException;
import com.micancha.exception.UsuarioNoEncontradoException;
import com.micancha.mapper.UsuarioRequestMapper;
import com.micancha.mapper.UsuarioMapper;
import com.micancha.repository.RolRepository;
import com.micancha.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UsuarioServiceJPA implements UsuarioService {

    private static final String ROL_POR_DEFECTO = "CLIENTE";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final UsuarioRequestMapper usuarioRequestMapper;
    private final PasswordEncoder passwordEncoder;


    public UsuarioServiceJPA(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper, RolRepository rolRepository, UsuarioRequestMapper usuarioRequestMapper, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioMapper = usuarioMapper;
        this.rolRepository = rolRepository;
        this.usuarioRequestMapper = usuarioRequestMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UsuarioDto> findAll(Pageable pageable) {
        return this.usuarioRepository.findAll(pageable)
                .map(usuarioMapper::toDto);
    }

    @Override
    public UsuarioDto findById(Long id) {
        return this.usuarioMapper.toDto(usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioNoEncontradoException("Usuario con encontrado con Id " + id)));
    }

    @Override
    @Transactional
    public UsuarioDto save(UsuarioRequestDto dto) {

        if (!dto.contrasena().equals(dto.confirmarContrasena())) {
            throw new DatosInvalidosException("Las contraseñas no coinciden");
        }

        String email = dto.email().trim().toLowerCase();
        String telefono = dto.telefono().replaceAll("\\s+", "");

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new UsuarioDuplicadoException("Ya existe un usuario con el correo " + email);
        }
        if (usuarioRepository.existsByTelefono(telefono)) {
            throw new UsuarioDuplicadoException("Ya existe un usuario con el teléfono " + telefono);
        }

        RolEntity rolCliente = rolRepository.findByTipo(ROL_POR_DEFECTO)
                .orElseThrow(() -> new IllegalStateException("No existe el rol " + ROL_POR_DEFECTO +  " en la base de datos"));

        UsuarioEntity usuario = usuarioRequestMapper.toEntity(dto);
        usuario.setNombre(dto.nombre().trim());
        usuario.setEmail(email);
        usuario.setTelefono(telefono);
        usuario.setContrasena(passwordEncoder.encode(dto.contrasena()));
        usuario.setEstado(EstadoUsuario.ACTIVO.name());
        usuario.setRol(rolCliente);

        return usuarioMapper.toDto(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioDto update(Long id, UsuarioDto usuarioDto) {
        return null;
    }

    @Override
    public void deleteById(Long id) {

    }

    @Override
    public Optional<UsuarioDto> findByEmail(String email) {
        return Optional.empty();
    }



/*    @Override
    public List<UsuarioEntity> findAll() {
        return usuarioRepository.findAll();

    }

    @Override
    public UsuarioEntity findById(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));
    }

    @Override
    public UsuarioEntity save(UsuarioEntity usuarioEntity) {
        if (findByEmail(usuarioEntity.getEmail()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario con el email: " + usuarioEntity.getEmail());
        }
        if (usuarioEntity.getEstado() == null || usuarioEntity.getEstado().isBlank()) {
            usuarioEntity.setEstado("ACTIVO");
        }
        return usuarioRepository.save(usuarioEntity);
    }

    @Override
    public UsuarioEntity update(Long id, UsuarioEntity usuarioEntity) {
        UsuarioEntity existente = findById(id);
        if (!existente.getEmail().equalsIgnoreCase(usuarioEntity.getEmail())
                && findByEmail(usuarioEntity.getEmail()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario con el email: " + usuarioEntity.getEmail());
        }
        //Cambiar un set por atributo
        existente.setNombre(usuarioEntity.getNombre());
        existente.setTelefono(usuarioEntity.getTelefono());
        existente.setEmail(usuarioEntity.getEmail());
        existente.setEstado(usuarioEntity.getEstado());
        existente.setRol(usuarioEntity.getRol());

        if (usuarioEntity.getContrasena() != null && !usuarioEntity.getContrasena().isBlank()) {
            existente.setContrasena(usuarioEntity.getContrasena());
        }
        return usuarioRepository.save(existente);
    }


    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado con ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }

    @Override
    public Optional<UsuarioEntity> findByEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email);
    }*/
}

