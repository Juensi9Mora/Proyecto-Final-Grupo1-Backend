package com.micancha.controller;

import com.micancha.dto.DetalleReservaDto;
import com.micancha.dto.ReservaDto;
import com.micancha.entity.UsuarioEntity;
import com.micancha.repository.UsuarioRepository;
import com.micancha.service.DetalleReservaServiceJPA;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/reservas")
public class DetalleReservaController {

    private final DetalleReservaServiceJPA detalleReservaServiceJPA;
    private final UsuarioRepository usuarioRepository;

    public DetalleReservaController(DetalleReservaServiceJPA detalleReservaServiceJPA,
                                    UsuarioRepository usuarioRepository) {
        this.detalleReservaServiceJPA = detalleReservaServiceJPA;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public PagedModel<DetalleReservaDto> getAll(@PageableDefault(size = 100, sort = "fechaReserva",
            direction = Sort.Direction.ASC) Pageable pageable) {
        return new PagedModel<>(detalleReservaServiceJPA.getAll(pageable));
    }

    @GetMapping("/{id}")
    public DetalleReservaDto getById(@PathVariable Long id) {
        return detalleReservaServiceJPA.getById(id);
    }

    @PostMapping
    public ResponseEntity<DetalleReservaDto> save(@Valid @RequestBody ReservaDto dto,
                                                  Authentication authentication) {
        String email = authentication.getName();
        UsuarioEntity usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado: " + email));

        DetalleReservaDto creada = detalleReservaServiceJPA.save(dto, usuario.getId());
        return ResponseEntity.created(URI.create("/mi-cancha/api/reservas/" + creada.canchaId())).body(creada);
    }

    @PutMapping("/{id}")
    public DetalleReservaDto update(@PathVariable Long id, @Valid @RequestBody ReservaDto dto) {
        return detalleReservaServiceJPA.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        detalleReservaServiceJPA.delete(id);
        return ResponseEntity.noContent().build();
    }
}
