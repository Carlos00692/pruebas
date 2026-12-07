package com.bibliouni.servicio;

import org.springframework.stereotype.Service;
import com.bibliouni.excepcion.RecursoNoEncontradoException;
import com.bibliouni.modelo.Usuario;
import com.bibliouni.repositorio.UsuarioRepository;

import java.util.regex.Pattern;

@Service
public class UsuarioService {

    private static final Pattern PATRON_CORREO = Pattern.compile(
            "^[\\w.+-]+@[A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?(\\.[A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?)+$");

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario registrar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario es obligatorio");
        }
        if (!esCorreoValido(usuario.getCorreo())) {
            throw new IllegalArgumentException("El correo no tiene un formato válido");
        }
        return usuarioRepository.guardar(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    private boolean esCorreoValido(String correo) {
        return correo != null && PATRON_CORREO.matcher(correo).matches();
    }
}
