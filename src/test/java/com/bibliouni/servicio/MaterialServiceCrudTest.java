package com.bibliouni.servicio;

import com.bibliouni.excepcion.RecursoNoEncontradoException;
import com.bibliouni.modelo.Material;
import com.bibliouni.repositorio.MaterialRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaterialServiceCrudTest {

    @Mock
    private MaterialRepository materialRepository;

    @InjectMocks
    private MaterialService materialService;

    @Test
    void listar_cuandoHayMateriales_retornaTodos() {
        List<Material> materiales = List.of(new Material(1L, "A", "X", "1", 1), new Material(2L, "B", "Y", "2", 2));
        when(materialRepository.listarTodos()).thenReturn(materiales);

        assertEquals(2, materialService.listar().size());
    }

    @Test
    void actualizar_cuandoExisteYDatosValidos_copiaLosCamposYGuarda() {
        Material existente = new Material(1L, "Viejo", "Autor", "111", 1);
        when(materialRepository.buscarPorId(1L)).thenReturn(Optional.of(existente));
        when(materialRepository.guardar(any(Material.class))).thenAnswer(i -> i.getArgument(0));

        Material resultado = materialService.actualizar(1L, new Material(null, "Nuevo", "Otro", "222", 7));

        assertEquals(1L, resultado.getId());
        assertEquals("Nuevo", resultado.getTitulo());
        assertEquals("222", resultado.getIsbn());
        assertEquals(7, resultado.getEjemplaresDisponibles());
    }

    @Test
    void actualizar_cuandoNoExiste_lanzaExcepcion() {
        when(materialRepository.buscarPorId(9L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> materialService.actualizar(9L, new Material(null, "T", "A", "1", 1)));
        verify(materialRepository, never()).guardar(any());
    }

    @Test
    void actualizar_cuandoDatosInvalidos_lanzaExcepcionYNoGuarda() {
        when(materialRepository.buscarPorId(1L)).thenReturn(Optional.of(new Material(1L, "T", "A", "1", 1)));

        assertThrows(IllegalArgumentException.class,
                () -> materialService.actualizar(1L, new Material(null, " ", "A", "1", 1)));
        verify(materialRepository, never()).guardar(any());
    }

    @Test
    void eliminar_cuandoExiste_eliminaPorId() {
        when(materialRepository.buscarPorId(1L)).thenReturn(Optional.of(new Material(1L, "T", "A", "1", 1)));

        materialService.eliminar(1L);

        verify(materialRepository).eliminarPorId(1L);
    }

    @Test
    void eliminar_cuandoNoExiste_lanzaExcepcionYNoElimina() {
        when(materialRepository.buscarPorId(5L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> materialService.eliminar(5L));
        verify(materialRepository, never()).eliminarPorId(any());
    }
}
