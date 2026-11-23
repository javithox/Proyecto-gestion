export type EstadoEquipo = 'OPERATIVO' | 'DETENIDO' | 'EN_MANTENIMIENTO' | 'BAJA'
export type Criticidad = 'ALTA' | 'MEDIA' | 'BAJA'

export interface Equipo {
  id: number
  codigo: string
  nombre: string
  descripcion: string | null
  marca: string | null
  modelo: string | null
  numeroSerie: string | null
  fechaAdquisicion: string | null
  criticidad: Criticidad
  estado: EstadoEquipo
  ubicacion: string
  condicionesOperacion: string | null
  creadoEn: string
  actualizadoEn: string
}

export type EquipoInput = Omit<Equipo, 'id' | 'creadoEn' | 'actualizadoEn'>

export interface UsuarioPerfil {
  id: number
  nombre: string
  username: string
  correo: string | null
  codigoEmpleado: string | null
  rol: string
  creadoEn: string
}

export interface UsuarioAdminInput {
  username: string
  nombre: string
  correo: string | null
  codigoEmpleado: string | null
  password: string
}

export type NivelStock = 'NORMAL' | 'BAJO' | 'AGOTADO'

export interface Repuesto {
  id: number
  codigo: string
  nombre: string
  descripcion: string | null
  categoria: string
  unidadMedida: string
  stockActual: number
  stockMinimo: number
  stockMaximo: number
  precioReferencia: number | null
  activo: boolean
  nivelStock: NivelStock
  creadoEn: string
}

export interface RepuestoInput {
  codigo: string
  nombre: string
  descripcion: string | null
  categoria: string
  unidadMedida: string
  stockMinimo: number
  stockMaximo: number
  precioReferencia: number | null
}

export interface Proveedor {
  id: number
  rut: string
  razonSocial: string
  contacto: string | null
  telefono: string | null
  correo: string | null
  direccion: string | null
  activo: boolean
}

export interface ProveedorInput {
  rut: string
  razonSocial: string
  contacto: string | null
  telefono: string | null
  correo: string | null
  direccion: string | null
}

export interface Movimiento {
  id: number
  repuestoId: number
  codigoRepuesto: string
  nombreRepuesto: string
  usuario: string
  tipo: 'ENTRADA' | 'SALIDA' | 'AJUSTE'
  cantidad: number
  stockAnterior: number
  stockResultante: number
  referencia: string | null
  observacion: string | null
  fechaMovimiento: string
}

export interface DetalleSolicitud {
  id: number
  repuestoId: number
  codigoRepuesto: string
  nombreRepuesto: string
  cantidad: number
  precioUnitario: number | null
  subtotal: number
}

export interface SolicitudCompra {
  id: number
  numeroSolicitud: string
  proveedorId: number | null
  proveedor: string
  solicitante: string
  estado: string
  fechaSolicitud: string
  fechaRequerida: string | null
  observaciones: string | null
  detalles: DetalleSolicitud[]
}

export interface InventarioResumen {
  totalRepuestos: number
  bajoStock: number
  agotados: number
  proveedores: number
  solicitudesPendientes: number
}

export interface AsociacionProveedor {
  id: number
  repuestoId: number
  codigoRepuesto: string
  nombreRepuesto: string
  proveedorId: number
  proveedor: string
  codigoProveedor: string | null
  precioCompra: number
  plazoEntregaDias: number | null
  proveedorPrincipal: boolean
}

export type EstadoOT = 'PENDIENTE' | 'EN_PROCESO' | 'COMPLETADA' | 'CANCELADA'
// 1. Se añade 'PREDICTIVO' a los tipos de mantenimiento
export type TipoMantenimiento = 'PREVENTIVO' | 'CORRECTIVO' | 'PREDICTIVO'

export interface OrdenTrabajo {
  id: number
  codigo: string                  // 2. Definido como obligatorio para evitar 'possibly undefined'
  equipoId: number
  equipo?: Equipo | string        // 3. Se añade la propiedad opcional 'equipo'
  nombreEquipo?: string
  tipo: TipoMantenimiento
  estado: EstadoOT
  descripcion: string
  prioridad?: 'ALTA' | 'MEDIA' | 'BAJA'
  responsable?: string | null
  fechaProgramada?: string | null
  creadoEn?: string
  actualizadoEn?: string
}

export interface OrdenTrabajoRequest {
  equipoId: number
  tipo: TipoMantenimiento
  descripcion: string
  prioridad?: 'ALTA' | 'MEDIA' | 'BAJA'
  responsable?: string | null
  fechaProgramada?: string | null
}