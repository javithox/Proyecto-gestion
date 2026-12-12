package cl.mantenimiento.catastro.controller;

import cl.mantenimiento.catastro.dto.OrdenTrabajoRequest;
import cl.mantenimiento.catastro.model.EstadoOT;
import cl.mantenimiento.catastro.model.OrdenTrabajo;
import cl.mantenimiento.catastro.service.OrdenTrabajoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ordenes-trabajo")
public class OrdenTrabajoController {

    private final OrdenTrabajoService ordenTrabajoService;

    public OrdenTrabajoController(OrdenTrabajoService ordenTrabajoService) {
        this.ordenTrabajoService = ordenTrabajoService;
    }

    @GetMapping
    public ResponseEntity<List<OrdenTrabajo>> obtenerTodas() {
        return ResponseEntity.ok(ordenTrabajoService.listarTodas());
    }

    @PostMapping
    public ResponseEntity<OrdenTrabajo> crear(@RequestBody OrdenTrabajoRequest request) {
        return ResponseEntity.ok(ordenTrabajoService.crearOrden(request));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<OrdenTrabajo> actualizarEstado(@PathVariable Long id,
                                                         @RequestBody Map<String, String> body) {
        String valor = body == null ? null : body.get("estado");
        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el campo estado.");
        }

        try {
            EstadoOT nuevoEstado = EstadoOT.valueOf(valor.trim().toUpperCase());
            return ResponseEntity.ok(ordenTrabajoService.actualizarEstado(id, nuevoEstado));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de orden no válido.");
        }
    }
}