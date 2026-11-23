package cl.mantenimiento.catastro.controller;

import cl.mantenimiento.catastro.dto.inventario.InventarioDtos.*;
import cl.mantenimiento.catastro.model.inventario.SolicitudCompra;
import cl.mantenimiento.catastro.service.inventario.InventarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/inventario")
public class InventarioController {
 private final InventarioService service;
 public InventarioController(InventarioService service){this.service=service;}
 @GetMapping("/resumen") public Resumen resumen(){return service.resumen();}
 @GetMapping("/repuestos") public List<RepuestoView> repuestos(@RequestParam(required=false) String q){return service.listarRepuestos(q);}
 @PostMapping("/repuestos") @ResponseStatus(HttpStatus.CREATED) public RepuestoView crearRepuesto(@Valid @RequestBody RepuestoRequest x){return service.crearRepuesto(x);}
 @PutMapping("/repuestos/{id}") public RepuestoView actualizarRepuesto(@PathVariable Long id,@Valid @RequestBody RepuestoRequest x){return service.actualizarRepuesto(id,x);}
 @PatchMapping("/repuestos/{id}/activo") public RepuestoView activarRepuesto(@PathVariable Long id,@RequestBody EstadoActivo x){return service.activarRepuesto(id,x.activo());}
 @GetMapping("/proveedores") public List<ProveedorView> proveedores(){return service.listarProveedores();}
 @PostMapping("/proveedores") @ResponseStatus(HttpStatus.CREATED) public ProveedorView crearProveedor(@Valid @RequestBody ProveedorRequest x){return service.crearProveedor(x);}
 @PutMapping("/proveedores/{id}") public ProveedorView actualizarProveedor(@PathVariable Long id,@Valid @RequestBody ProveedorRequest x){return service.actualizarProveedor(id,x);}
 @PatchMapping("/proveedores/{id}/activo") public ProveedorView activarProveedor(@PathVariable Long id,@RequestBody EstadoActivo x){return service.activarProveedor(id,x.activo());}
 @GetMapping("/asociaciones") public List<AsociacionView> asociaciones(){return service.listarAsociaciones();}
 @PostMapping("/asociaciones") @ResponseStatus(HttpStatus.NO_CONTENT) public void asociar(@Valid @RequestBody AsociacionRequest x){service.asociarProveedor(x);}
 @GetMapping("/movimientos") public List<MovimientoView> movimientos(@RequestParam(required=false) Long repuestoId){return service.listarMovimientos(repuestoId);}
 @PostMapping("/movimientos") @ResponseStatus(HttpStatus.CREATED) public MovimientoView movimiento(@Valid @RequestBody MovimientoRequest x,HttpServletRequest request){return service.registrarMovimiento(x,request);}
 @GetMapping("/solicitudes") public List<SolicitudView> solicitudes(){return service.listarSolicitudes();}
 @PostMapping("/solicitudes") @ResponseStatus(HttpStatus.CREATED) public SolicitudView crearSolicitud(@Valid @RequestBody SolicitudRequest x,HttpServletRequest request){return service.crearSolicitud(x,request);}
 @PatchMapping("/solicitudes/{id}/estado") public SolicitudView estadoSolicitud(@PathVariable Long id,@RequestBody EstadoSolicitudRequest x,HttpServletRequest request){try{if(x==null||x.estado()==null)throw new IllegalArgumentException();return service.cambiarEstadoSolicitud(id,SolicitudCompra.EstadoSolicitud.valueOf(x.estado()),request);}catch(IllegalArgumentException e){throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Estado de solicitud no válido.");}}
 public record EstadoActivo(boolean activo){} public record EstadoSolicitudRequest(String estado){}
}
