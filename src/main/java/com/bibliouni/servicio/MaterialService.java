package com.bibliouni.servicio;

import com.bibliouni.excepcion.RecursoNoEncontradoException;
import com.bibliouni.modelo.Material;
import com.bibliouni.repositorio.MaterialRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;

    public MaterialService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    public Material crear(Material material) {
        validar(material);
        return materialRepository.guardar(material);
    }

    public Optional<Material> buscarPorId(Long id) {
        return materialRepository.buscarPorId(id);
    }

    public List<Material> listar() {
        return materialRepository.listarTodos();
    }

    public Material actualizar(Long id, Material datos) {
        Material existente = obtener(id);
        validar(datos);
        existente.setTitulo(datos.getTitulo());
        existente.setAutor(datos.getAutor());
        existente.setIsbn(datos.getIsbn());
        existente.setEjemplaresDisponibles(datos.getEjemplaresDisponibles());
        return materialRepository.guardar(existente);
    }

    public void eliminar(Long id) {
        obtener(id);
        materialRepository.eliminarPorId(id);
    }

    private Material obtener(Long id) {
        return materialRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Material no encontrado: " + id));
    }

    private void validar(Material material) {
        if (material == null || material.getTitulo() == null || material.getTitulo().isBlank()) {
            throw new IllegalArgumentException("El título del material es obligatorio");
        }
        if (material.getEjemplaresDisponibles() < 0) {
            throw new IllegalArgumentException("Los ejemplares no pueden ser negativos");
        }
    }
}
