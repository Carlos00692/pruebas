package com.bibliouni.controlador;

import com.bibliouni.dto.ResultadoDevolucion;
import com.bibliouni.dto.SolicitudDevolucion;
import com.bibliouni.dto.SolicitudPrestamo;
import com.bibliouni.modelo.Prestamo;
import com.bibliouni.servicio.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public List<Prestamo> listar() {
        return prestamoService.listar();
    }

    @GetMapping("/{id}")
    public Prestamo obtener(@PathVariable Long id) {
        return prestamoService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prestamo registrar(@Valid @RequestBody SolicitudPrestamo solicitud) {
        LocalDate fecha = solicitud.fechaPrestamo() != null ? solicitud.fechaPrestamo() : LocalDate.now();
        return prestamoService.registrarPrestamo(solicitud.usuarioId(), solicitud.materialId(), fecha);
    }

    @PutMapping("/{id}/devolucion")
    public ResultadoDevolucion devolver(@PathVariable Long id,
                                        @RequestBody(required = false) SolicitudDevolucion solicitud) {
        LocalDate fecha = solicitud != null && solicitud.fechaDevolucion() != null
                ? solicitud.fechaDevolucion() : LocalDate.now();
        return prestamoService.devolver(id, fecha);
    }
}
