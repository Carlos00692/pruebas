package com.bibliouni.servicio;

import com.bibliouni.dto.ResultadoDevolucion;
import com.bibliouni.excepcion.RecursoNoEncontradoException;
import com.bibliouni.modelo.Material;
import com.bibliouni.modelo.Prestamo;
import com.bibliouni.repositorio.MaterialRepository;
import com.bibliouni.repositorio.PrestamoRepository;
import com.bibliouni.repositorio.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Devolución, consultas y validaciones de entrada nulas (defectos D-01 a D-03 del informe final). */
@ExtendWith(MockitoExtension.class)
class PrestamoServiceDevolucionTest {

    private static final LocalDate PRESTAMO = LocalDate.of(2026, 11, 3);
    private static final LocalDate VENCE = LocalDate.of(2026, 11, 10);

    @Mock
    private PrestamoRepository prestamoRepository;

    @Mock
    private MaterialRepository materialRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PrestamoService prestamoService;

    @ParameterizedTest
    @CsvSource({"2026-11-09, 0", "2026-11-10, 0", "2026-11-11, 1000", "2026-11-20, 10000"})
    void devolver_cuandoPrestamoActivo_cierraElPrestamoYCalculaMulta(LocalDate fecha, long multaEsperada) {
        Prestamo prestamo = new Prestamo(1L, 1L, 10L, PRESTAMO, VENCE);
        Material material = new Material(10L, "T", "A", "1", 0);
        when(prestamoRepository.buscarPorId(1L)).thenReturn(Optional.of(prestamo));
        when(materialRepository.buscarPorId(10L)).thenReturn(Optional.of(material));

        ResultadoDevolucion resultado = prestamoService.devolver(1L, fecha);

        assertEquals(multaEsperada, resultado.multa());
        assertEquals(fecha, resultado.prestamo().getFechaDevolucion());
        assertEquals(1, material.getEjemplaresDisponibles());
        verify(prestamoRepository).guardar(prestamo);
        verify(materialRepository).guardar(material);
    }

    @Test
    void devolver_cuandoYaFueDevuelto_lanzaIllegalStateYNoRepone() {
        Prestamo prestamo = new Prestamo(1L, 1L, 10L, PRESTAMO, VENCE);
        prestamo.setFechaDevolucion(LocalDate.of(2026, 11, 5));
        when(prestamoRepository.buscarPorId(1L)).thenReturn(Optional.of(prestamo));

        assertThrows(IllegalStateException.class, () -> prestamoService.devolver(1L, LocalDate.of(2026, 11, 6)));
        verify(materialRepository, never()).guardar(any());
    }

    @Test
    void devolver_cuandoNoExiste_lanzaExcepcion() {
        when(prestamoRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.devolver(99L, PRESTAMO));
    }

    @Test
    void devolver_cuandoFechaNula_lanzaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> prestamoService.devolver(1L, null));
    }

    @Test
    void buscarPorId_cuandoExiste_retornaElPrestamo() {
        Prestamo prestamo = new Prestamo(1L, 1L, 10L, PRESTAMO, VENCE);
        when(prestamoRepository.buscarPorId(1L)).thenReturn(Optional.of(prestamo));

        assertNotNull(prestamoService.buscarPorId(1L));
    }

    @Test
    void listar_cuandoHayPrestamos_retornaTodos() {
        when(prestamoRepository.listarTodos()).thenReturn(List.of(new Prestamo(1L, 1L, 10L, PRESTAMO, VENCE)));

        assertEquals(1, prestamoService.listar().size());
    }

    // D-02: antes, una fecha nula descontaba el ejemplar y recién después lanzaba NullPointerException.
    @Test
    void registrarPrestamo_cuandoFechaNula_lanzaExcepcionSinDescontarEjemplar() {
        assertThrows(IllegalArgumentException.class, () -> prestamoService.registrarPrestamo(1L, 10L, null));
        verify(materialRepository, never()).guardar(any());
        verify(prestamoRepository, never()).guardar(any());
    }

    // D-03: antes, calcularMulta con fecha nula lanzaba NullPointerException.
    @Test
    void calcularMulta_cuandoFechaNula_lanzaIllegalArgument() {
        when(prestamoRepository.buscarPorId(1L))
                .thenReturn(Optional.of(new Prestamo(1L, 1L, 10L, PRESTAMO, VENCE)));

        assertThrows(IllegalArgumentException.class, () -> prestamoService.calcularMulta(1L, null));
    }
}
