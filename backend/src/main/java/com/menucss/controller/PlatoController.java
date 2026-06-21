package com.menucss.controller;

import com.menucss.model.Plato;
import com.menucss.repository.PlatoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/platos")
public class PlatoController {

    @Autowired
    private PlatoRepository platoRepository;

    // Obtener todos los platos (Catálogo y Admin)
    @GetMapping
    public List<Plato> getAllPlatos() {
        return platoRepository.findAll();
    }

    // Obtener un plato
    @GetMapping("/{id}")
    public ResponseEntity<Plato> getPlatoById(@PathVariable Long id) {
        Optional<Plato> plato = platoRepository.findById(id);
        return plato.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Crear un plato (Admin CRUD)
    @PostMapping
    public Plato createPlato(@RequestBody Plato plato) {
        return platoRepository.save(plato);
    }

    // Actualizar un plato (Admin CRUD)
    @PutMapping("/{id}")
    public ResponseEntity<Plato> updatePlato(@PathVariable Long id, @RequestBody Plato platoDetails) {
        Optional<Plato> platoOpt = platoRepository.findById(id);
        if (platoOpt.isPresent()) {
            Plato plato = platoOpt.get();
            plato.setNombre(platoDetails.getNombre());
            plato.setDescripcion(platoDetails.getDescripcion());
            plato.setPrecio(platoDetails.getPrecio());
            plato.setCategoria(platoDetails.getCategoria());
            plato.setVariantesFijas(platoDetails.getVariantesFijas());
            plato.setImagen(platoDetails.getImagen());
            plato.setMostrar(platoDetails.getMostrar());
            return ResponseEntity.ok(platoRepository.save(plato));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Cambiar estado "mostrar" (Toggle visibility)
    @PatchMapping("/{id}/toggle-mostrar")
    public ResponseEntity<Plato> toggleMostrar(@PathVariable Long id) {
        Optional<Plato> platoOpt = platoRepository.findById(id);
        if (platoOpt.isPresent()) {
            Plato plato = platoOpt.get();
            plato.setMostrar(!plato.getMostrar());
            return ResponseEntity.ok(platoRepository.save(plato));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Eliminar un plato (Admin CRUD)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlato(@PathVariable Long id) {
        if (platoRepository.existsById(id)) {
            platoRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
