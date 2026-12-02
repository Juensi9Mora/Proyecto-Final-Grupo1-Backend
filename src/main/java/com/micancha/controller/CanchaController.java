package com.micancha.controller;

import com.micancha.dto.CanchaDTO;
import com.micancha.entity.CanchaEntity;
import com.micancha.service.CanchaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/canchas")
public class CanchaController {

    private final CanchaService canchaService;

    @Autowired
    public CanchaController(CanchaService canchaService) {
        this.canchaService = canchaService;
    }

    @GetMapping
    public List<CanchaDTO> getAllCanchas() {
        return canchaService.findAll()
                .stream()
                .map(CanchaDTO::fromEntity)
                .toList();
    }

    @GetMapping("/activas")
    public List<CanchaDTO> listarActivas() {
        return canchaService.findByEstado("ACTIVA")
                .stream()
                .map(CanchaDTO::fromEntity)
                .toList();
    }

    @GetMapping("/{id}")
    public CanchaDTO getCanchaById(@PathVariable Long id) {
        return CanchaDTO.fromEntity(canchaService.findById(id));
    }

    @GetMapping("/estado/{estado}")
    public List<CanchaDTO> getByEstado(@PathVariable String estado) {
        return canchaService.findByEstado(estado)
                .stream()
                .map(CanchaDTO::fromEntity)
                .toList();
    }

    @GetMapping("/ciudad/{ciudad}")
    public List<CanchaDTO> getCanchasByCiudad(@PathVariable String ciudad) {
        return canchaService.findByCiudad(ciudad)
                .stream()
                .map(CanchaDTO::fromEntity)
                .toList();
    }

    @GetMapping("/categoria/{categoria}")
    public List<CanchaDTO> getCanchasByCategoria(@PathVariable String categoria) {
        return canchaService.findByCategoria(categoria)
                .stream()
                .map(CanchaDTO::fromEntity)
                .toList();
    }

    @GetMapping("/pais/{pais}")
    public List<CanchaDTO> getCanchasByPais(@PathVariable String pais) {
        return canchaService.findByPais(pais)
                .stream()
                .map(CanchaDTO::fromEntity)
                .toList();
    }

    @GetMapping("/buscar")
    public List<CanchaDTO> getCanchasByCiudadAndCategoria(@RequestParam String ciudad, @RequestParam String categoria) {
        return canchaService.findByCiudadAndCategoria(ciudad, categoria)
                .stream()
                .map(CanchaDTO::fromEntity)
                .toList();
    }

    @GetMapping("/precio")
    public List<CanchaDTO> getCanchasByPrecio(@RequestParam BigDecimal maximo) {
        return canchaService.findByPrecioHoraLessThanEqual(maximo)
                .stream()
                .map(CanchaDTO::fromEntity)
                .toList();
    }

    @PostMapping
    public ResponseEntity<CanchaDTO> createCancha(@Valid @RequestBody CanchaDTO canchaDTO) {
        CanchaDTO creada = CanchaDTO.fromEntity(canchaService.save(canchaDTO.toEntity()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.getId()).toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @PutMapping("/{id}")
    public CanchaDTO updateCancha(@PathVariable Long id, @Valid @RequestBody CanchaDTO canchaDTO) {
        CanchaEntity cancha = canchaDTO.toEntity();
        return CanchaDTO.fromEntity(canchaService.update(id, cancha));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCancha(@PathVariable Long id) {
        canchaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
