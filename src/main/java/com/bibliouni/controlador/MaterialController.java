package com.bibliouni.controlador;

import com.bibliouni.excepcion.RecursoNoEncontradoException;
import com.bibliouni.modelo.Material;
import com.bibliouni.servicio.MaterialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public List<Material> listar() {
        return materialService.listar();
    }

    @GetMapping("/{id}")
    public Material obtener(@PathVariable Long id) {
        return materialService.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Material no encontrado: " + id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Material crear(@Valid @RequestBody Material material) {
        return materialService.crear(material);
    }

    @PutMapping("/{id}")
    public Material actualizar(@PathVariable Long id, @Valid @RequestBody Material material) {
        return materialService.actualizar(id, material);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        materialService.eliminar(id);
    }
}
