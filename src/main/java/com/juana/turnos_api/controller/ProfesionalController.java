package com.juana.turnos_api.controller;

import com.juana.turnos_api.model.Profesional;
import com.juana.turnos_api.service.ProfesionalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "Profesionales", description = "Ver es público. Crear, modificar y borrar es solo para ADMIN.")
@RestController
@RequestMapping("/profesionales")
@RequiredArgsConstructor
public class ProfesionalController {

    private final ProfesionalService profesionalService;

    @Operation(summary = "Listar profesionales", description = "Público: no necesita token.")
    @GetMapping
    public List<Profesional> listar() {
        return profesionalService.listar();
    }

    @Operation(summary = "Buscar un profesional por id", description = "Público: no necesita token.")
    @GetMapping("/{id}")
    public ResponseEntity<Profesional> buscarPorId(@PathVariable Long id) {
        Optional<Profesional> profesional = profesionalService.buscarPorId(id);
        if (profesional.isPresent()) {
            return ResponseEntity.ok(profesional.get());
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crear un profesional", description = "Solo ADMIN.")
    @PostMapping
    public ResponseEntity<Profesional> crear(@Valid @RequestBody Profesional profesional) {
        Profesional creado = profesionalService.crear(profesional);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(summary = "Modificar un profesional", description = "Solo ADMIN.")
    @PutMapping("/{id}")
    public ResponseEntity<Profesional> actualizar (@PathVariable Long id, @Valid @RequestBody Profesional datosNuevos) {
        Optional<Profesional> actualizado = profesionalService.actualizar(id, datosNuevos);
        if (actualizado.isPresent()) {
            return ResponseEntity.ok(actualizado.get());
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Borrar un profesional", description = "Solo ADMIN. No se puede borrar un profesional que tiene turnos.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boolean eliminado = profesionalService.eliminar(id);
        if (eliminado) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}
