import type { 
  AsociacionProveedor, 
  Equipo, 
  EquipoInput, 
  EstadoOT,
  InventarioResumen, 
  Movimiento, 
  OrdenTrabajo,
  OrdenTrabajoRequest,
  Proveedor, 
  ProveedorInput, 
  Repuesto, 
  RepuestoInput, 
  SolicitudCompra, 
  UsuarioAdminInput, 
  UsuarioPerfil 
} from './types'

export class ApiError extends Error {
  constructor(message: string, readonly status: number) {
    super(message)
    this.name = 'ApiError'
  }
}

async function request<T>(url: string, init: RequestInit = {}): Promise<T> {
  let response: Response
  try {
    const headers = new Headers(init.headers)
    headers.set('Accept', 'application/json')
    if (init.body !== undefined && !headers.has('Content-Type')) headers.set('Content-Type', 'application/json')
    response = await fetch(url, { ...init, headers, credentials: 'same-origin' })
  } catch {
    throw new Error('No se pudo conectar con el servidor. Revisa la conexión e inténtalo nuevamente.')
  }

  if (response.status === 204) return undefined as T
  const text = await response.text()
  let body: Record<string, unknown> | undefined
  if (text) {
    try { body = JSON.parse(text) as Record<string, unknown> } catch { body = undefined }
  }
  if (!response.ok) {
    if (response.status === 401) window.dispatchEvent(new Event('catastro:unauthorized'))
    const message = typeof body?.message === 'string' ? body.message
      : typeof body?.detail === 'string' ? body.detail
        : typeof body?.error === 'string' ? body.error
          : text && !body ? text : `No fue posible completar la solicitud (${response.status})`
    throw new ApiError(message, response.status)
  }
  return (body ?? (text ? JSON.parse(text) : undefined)) as T
}

export const authApi = {
  setupStatus: () => request<{ setupRequired: boolean }>('/api/auth/setup-status'),
  setupInicial: (data: { username: string; nombre: string; correo: string | null; codigoEmpleado: string | null; password: string }) =>
    request<UsuarioPerfil>('/api/auth/setup', { method: 'POST', body: JSON.stringify(data) }),
  login: (identificador: string, password: string) => request<UsuarioPerfil>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ identificador, password }),
  }),
  me: () => request<UsuarioPerfil>('/api/auth/me'),
  cerrar: () => request<void>('/api/auth/logout', { method: 'POST' }),
}

const base = '/api/equipos'
export const equiposApi = {
  listar: (params: URLSearchParams, signal?: AbortSignal) => request<Equipo[]>(`${base}?${params.toString()}`, { signal }),
  obtener: (id: number) => request<Equipo>(`${base}/${id}`),
  crear: (data: EquipoInput) => request<Equipo>(base, { method: 'POST', body: JSON.stringify(data) }),
  actualizar: (id: number, data: EquipoInput) => request<Equipo>(`${base}/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  baja: (id: number) => request<Equipo>(`${base}/${id}`, { method: 'DELETE' }),
}

export const usuariosAdminApi = {
  listar: () => request<UsuarioPerfil[]>('/api/admin/usuarios'),
  crear: (data: UsuarioAdminInput) => request<UsuarioPerfil>('/api/admin/usuarios', { method: 'POST', body: JSON.stringify(data) }),
  actualizar: (id: number, data: UsuarioAdminInput) => request<UsuarioPerfil>(`/api/admin/usuarios/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  eliminar: (id: number) => request<void>(`/api/admin/usuarios/${id}`, { method: 'DELETE' }),
}

const inventoryBase = '/api/inventario'
export const inventarioApi = {
  resumen: () => request<InventarioResumen>(`${inventoryBase}/resumen`),
  repuestos: (q = '') => request<Repuesto[]>(`${inventoryBase}/repuestos${q ? `?q=${encodeURIComponent(q)}` : ''}`),
  crearRepuesto: (data: RepuestoInput) => request<Repuesto>(`${inventoryBase}/repuestos`, {method:'POST',body:JSON.stringify(data)}),
  actualizarRepuesto: (id:number,data:RepuestoInput) => request<Repuesto>(`${inventoryBase}/repuestos/${id}`, {method:'PUT',body:JSON.stringify(data)}),
  activarRepuesto: (id:number,activo:boolean) => request<Repuesto>(`${inventoryBase}/repuestos/${id}/activo`, {method:'PATCH',body:JSON.stringify({activo})}),
  proveedores: () => request<Proveedor[]>(`${inventoryBase}/proveedores`),
  crearProveedor: (data:ProveedorInput) => request<Proveedor>(`${inventoryBase}/proveedores`, {method:'POST',body:JSON.stringify(data)}),
  actualizarProveedor: (id:number,data:ProveedorInput) => request<Proveedor>(`${inventoryBase}/proveedores/${id}`, {method:'PUT',body:JSON.stringify(data)}),
  activarProveedor: (id:number,activo:boolean) => request<Proveedor>(`${inventoryBase}/proveedores/${id}/activo`, {method:'PATCH',body:JSON.stringify({activo})}),
  asociaciones: () => request<AsociacionProveedor[]>(`${inventoryBase}/asociaciones`),
  asociarProveedor: (data:{repuestoId:number;proveedorId:number;codigoProveedor:string|null;precioCompra:number;plazoEntregaDias:number|null;proveedorPrincipal:boolean}) => request<void>(`${inventoryBase}/asociaciones`,{method:'POST',body:JSON.stringify(data)}),
  movimientos: (repuestoId?:number) => request<Movimiento[]>(`${inventoryBase}/movimientos${repuestoId ? `?repuestoId=${repuestoId}` : ''}`),
  registrarMovimiento: (data:{repuestoId:number;tipo:'ENTRADA'|'SALIDA'|'AJUSTE';cantidad:number;referencia:string|null;observacion:string|null}) => request<Movimiento>(`${inventoryBase}/movimientos`,{method:'POST',body:JSON.stringify(data)}),
  solicitudes: () => request<SolicitudCompra[]>(`${inventoryBase}/solicitudes`),
  crearSolicitud: (data:{proveedorId:number|null;fechaRequerida:string|null;observaciones:string|null;detalles:{repuestoId:number;cantidad:number;precioUnitario:number|null}[]}) => request<SolicitudCompra>(`${inventoryBase}/solicitudes`,{method:'POST',body:JSON.stringify(data)}),
  estadoSolicitud: (id:number,estado:string) => request<SolicitudCompra>(`${inventoryBase}/solicitudes/${id}/estado`,{method:'PATCH',body:JSON.stringify({estado})}),
}

const workOrderBase = '/api/ordenes-trabajo'
export const getOrdenesTrabajo = (params?: URLSearchParams) => 
  request<OrdenTrabajo[]>(params ? `${workOrderBase}?${params.toString()}` : workOrderBase)

export const createOrdenTrabajo = (data: OrdenTrabajoRequest) => 
  request<OrdenTrabajo>(workOrderBase, { method: 'POST', body: JSON.stringify(data) })

export const updateEstadoOrdenTrabajo = (id: number, estado: EstadoOT) => 
  request<OrdenTrabajo>(`${workOrderBase}/${id}/estado`, { method: 'PATCH', body: JSON.stringify({ estado }) })