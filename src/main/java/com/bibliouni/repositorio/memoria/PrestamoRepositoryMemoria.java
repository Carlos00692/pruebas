package com.bibliouni.repositorio.memoria;

import com.bibliouni.modelo.Prestamo;
import com.bibliouni.repositorio.PrestamoRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PrestamoRepositoryMemoria implements PrestamoRepository {

    private final Map<Long, Prestamo> datos = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public Prestamo guardar(Prestamo prestamo) {
        if (prestamo.getId() == null) {
            prestamo.setId(secuencia.incrementAndGet());
        }
        datos.put(prestamo.getId(), prestamo);
        return prestamo;
    }

    @Override
    public Optional<Prestamo> buscarPorId(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(datos.get(id));
    }

    @Override
    public long contarActivosPorUsuario(Long usuarioId) {
        return datos.values().stream()
                .filter(p -> p.getUsuarioId().equals(usuarioId) && p.estaActivo())
                .count();
    }

    @Override
    public List<Prestamo> listarTodos() {
        return new ArrayList<>(datos.values());
    }
}
