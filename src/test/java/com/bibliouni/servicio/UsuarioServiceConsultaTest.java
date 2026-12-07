package com.bibliouni.servicio;

import com.bibliouni.excepcion.RecursoNoEncontradoException;
import com.bibliouni.modelo.Usuario;
import com.bibliouni.repositorio.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceConsultaTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    // D-01: antes, registrar(null) lanzaba NullPointerException.
    @Test
    void registrar_cuandoUsuarioNulo_lanzaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrar(null));
    }

    // D-04: antes se aceptaban dominios con guion al inicio o al final y con guion bajo.
    @ParameterizedTest
    @ValueSource(strings = {"ana@-uni.edu.co", "ana@uni-.edu.co", "ana@uni_x.edu.co", "ana@x.c-"})
    void registrar_cuandoDominioMalFormado_lanzaIllegalArgument(String correo) {
        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrar(new Usuario(null, "Ana", correo)));
        verify(usuarioRepository, never()).guardar(any());
    }

    @Test
    void buscarPorId_cuandoExiste_retornaElUsuario() {
        when(usuarioRepository.buscarPorId(1L)).thenReturn(Optional.of(new Usuario(1L, "Ana", "ana@mail.com")));

        assertEquals("Ana", usuarioService.buscarPorId(1L).getNombre());
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaExcepcion() {
        when(usuarioRepository.buscarPorId(2L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> usuarioService.buscarPorId(2L));
    }
}
