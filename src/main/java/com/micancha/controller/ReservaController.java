package com.micancha.controller;

import com.micancha.dto.ReservaDto;
import com.micancha.service.ReservaServiceJPA;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaServiceJPA reservaServiceJPA;

    public ReservaController(ReservaServiceJPA reservaServiceJPA) {
        this.reservaServiceJPA = reservaServiceJPA;
    }

    @GetMapping
    public ResponseEntity<List<ReservaDto>> getAll(){

        return ResponseEntity.ok(this.reservaServiceJPA.getAll());
    }

    @PostMapping
    public ResponseEntity<ReservaDto> crearReserva(
            @Valid @RequestBody ReservaDto reservaDto,
            Authentication authentication) {
        // authentication.getName() obtiene el email del usuario autenticado vía JWT
        String emailUsuario = authentication.getName();
        ReservaDto creada = this.reservaServiceJPA.crearReserva(reservaDto, emailUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }
}
