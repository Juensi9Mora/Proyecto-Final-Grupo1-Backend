package com.micancha.service;

import com.micancha.dto.DetalleReservaDto;
import com.micancha.dto.ReservaDto;
import com.micancha.emuns.MetodoPago;
import com.micancha.entity.CanchaEntity;
import com.micancha.entity.DetalleReservaEntity;
import com.micancha.entity.ReservaEntity;
import com.micancha.entity.UsuarioEntity;
import com.micancha.repository.CanchaRepository;
import com.micancha.repository.DetalleReservaRepository;
import com.micancha.repository.ReservaRepository;
import com.micancha.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.micancha.validator.ReservaValidator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservaServiceJPA implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final DetalleReservaRepository detalleReservaRepository;
    private final CanchaRepository canchaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ReservaValidator reservaValidator;

    public ReservaServiceJPA(
            ReservaRepository reservaRepository,
            DetalleReservaRepository detalleReservaRepository,
            CanchaRepository canchaRepository,
            UsuarioRepository usuarioRepository,
            ReservaValidator reservaValidator) {
        this.reservaRepository = reservaRepository;
        this.detalleReservaRepository = detalleReservaRepository;
        this.canchaRepository = canchaRepository;
        this.usuarioRepository = usuarioRepository;
        this.reservaValidator = reservaValidator;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservaDto> getAll() {
        return detalleReservaRepository.findAll()
                .stream()
                .map(d -> new ReservaDto(
                        d.getCancha().getId(),
                        d.getFechaReserva(),
                        d.getHoraInicio(),
                        d.getCantidadHoras(),
                        MetodoPago.valueOf(d.getMetodoPago())
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservaDto getById(Long id) {
        DetalleReservaEntity d = detalleReservaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reserva no encontrada con id: " + id));
        return new ReservaDto(
                d.getCancha().getId(),
                d.getFechaReserva(),
                d.getHoraInicio(),
                d.getCantidadHoras(),
                MetodoPago.valueOf(d.getMetodoPago())
        );
    }

    @Override
    @Transactional
    public ReservaDto crearReserva(ReservaDto dto, String emailUsuario) {
        UsuarioEntity usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado: " + emailUsuario));

        CanchaEntity cancha = canchaRepository.findById(dto.canchaId())
                .orElseThrow(() -> new EntityNotFoundException("Cancha no encontrada con id: " + dto.canchaId()));

        // Valida cancha activa, horario de 06:00 a 22:00 y evita cruces con otras reservas en Aiven.io
        reservaValidator.validar(cancha, dto, null);


        // 1. Crear y guardar cabecera de reserva
        ReservaEntity reserva = new ReservaEntity();
        reserva.setFechaCreacion(LocalDateTime.now());
        reserva.setUsuarioEntity(usuario);
        ReservaEntity reservaGuardada = reservaRepository.save(reserva);

        // 2. Calcular total, moneda y guardar detalle de reserva
        BigDecimal total = cancha.getPrecioHora().multiply(BigDecimal.valueOf(dto.cantidadHoras()));
        String moneda = cancha.getPais() != null && cancha.getPais().toLowerCase().contains("per")
                ? "PEN"
                : "COP";

        DetalleReservaEntity detalle = new DetalleReservaEntity();
        detalle.setReserva(reservaGuardada);
        detalle.setCancha(cancha);
        detalle.setFechaReserva(dto.fechaReserva());
        detalle.setHoraInicio(dto.horaInicio());
        detalle.setCantidadHoras(dto.cantidadHoras());
        detalle.setMetodoPago(dto.metodoPago().name());
        detalle.setTotal(total);
        detalle.setMoneda(moneda);
        detalle.setEstado("CONFIRMADA");

        detalleReservaRepository.save(detalle);

        return dto;
    }

    @Override
    public DetalleReservaDto save(DetalleReservaDto detalleReservaDto) {
        return null;
    }

    @Override
    public DetalleReservaDto update(DetalleReservaDto detalleReservaDto) {
        return null;
    }

    @Override
    public void delete(Long id) {
        detalleReservaRepository.deleteById(id);
    }
}
