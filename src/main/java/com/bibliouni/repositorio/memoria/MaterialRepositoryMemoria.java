package com.bibliouni.repositorio.memoria;

import com.bibliouni.modelo.Material;
import com.bibliouni.repositorio.MaterialRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class MaterialRepositoryMemoria implements MaterialRepository {

    private final Map<Long, Material> datos = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public Material guardar(Material material) {
        if (material.getId() == null) {
            material.setId(secuencia.incrementAndGet());
        }
        datos.put(material.getId(), material);
        return material;
    }

    @Override
    public Optional<Material> buscarPorId(Long id) {
        return id == null ? Optional.empty() : Optional.ofNullable(datos.get(id));
    }

    @Override
    public List<Material> listarTodos() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public void eliminarPorId(Long id) {
        datos.remove(id);
    }
}
