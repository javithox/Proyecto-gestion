package cl.mantenimiento.catastro.controller;

import cl.mantenimiento.catastro.dto.OrdenTrabajoRequest;
import cl.mantenimiento.catastro.model.EstadoOT;
import cl.mantenimiento.catastro.model.OrdenTrabajo;
import cl.mantenimiento.catastro.service.OrdenTrabajoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<OrdenTrabajo> actualizarEstado(@PathVariable Long id, @RequestParam EstadoOT estado) {
        return ResponseEntity.ok(ordenTrabajoService.actualizarEstado(id, estado));
    }
}