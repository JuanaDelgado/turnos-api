package com.juana.turnos_api.controller;

import com.juana.turnos_api.dto.TurnoRequest;
import com.juana.turnos_api.dto.TurnoResponse;
import com.juana.turnos_api.model.EstadoTurno;
import com.juana.turnos_api.service.TurnoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "Turnos", description = "Reservar, consultar, confirmar y cancelar turnos")
@RestController
@RequestMapping("/turnos")
@RequiredArgsConstructor
public class TurnoController {

    private final TurnoService turnoService;

    @Operation(summary = "Listar turnos", description = "Devuelve todos los turnos. Se puede filtrar por profesional y por estado.")
    @GetMapping
    public List<TurnoResponse> listar(@RequestParam(required = false) Long profesionalId,
                                      @RequestParam(required = false)EstadoTurno estado) {
        return turnoService.listar(profesionalId, estado);
    }

    @Operation(summary = "Listar turnos por páginas", description = "Devuelve los turnos de a partes. Parámetros: page (empieza en 0), size y sort.")
    @GetMapping("/paginado")
    public PagedModel<TurnoResponse> listarPaginado(@PageableDefault(size = 5, sort = "fechaHora")Pageable pageable) {
        return new PagedModel<>(turnoService.listarPaginado(pageable));
    }

    @Operation(summary = "Agenda de un profesional", description = "Turnos de un profesional entre dos fechas, ordenados por fecha. Formato de fecha: 2026-12-01T00:00:00.")
    @GetMapping("/agenda")
    public List<TurnoResponse> agenda(@RequestParam Long profesionalId,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)LocalDateTime desde,
                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return turnoService.buscarAgenda(profesionalId, desde, hasta);
    }

    @Operation(summary = "Buscar un turno por id")
    @GetMapping("/{id}")
    public TurnoResponse buscarPorId(@PathVariable Long id) {
        return turnoService.buscarPorId(id);
    }

    @Operation(summary = "Reservar un turno", description = "El turno nace PENDIENTE. Se rechaza si es en el pasado, fuera del horario de 9 a 18, " + "en un horario ocupado o si el cliente ya tiene 3 turnos pendientes.")
    @PostMapping
    public ResponseEntity<TurnoResponse> crear(@Valid @RequestBody TurnoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(turnoService.crear(request));
    }

    @Operation(summary = "Cancelar un turno", description = "No se puede cancelar un turno ya cancelado ni uno completado. Al cancelarlo, el horario queda libre.")
    @PatchMapping("/{id}/cancelar")
    public TurnoResponse cancelar(@PathVariable Long id) {
        return turnoService.cancelar(id);
    }

    @Operation(summary = "Confirmar un turno", description = "Solo ADMIN o PROFESIONAL. El turno tiene que estar PENDIENTE.")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESIONAL')")
    @PatchMapping("/{id}/confirmar")
    public TurnoResponse confirmar(@PathVariable Long id) {
        return turnoService.confirmar(id);
    }

}
