import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  Activity,
  AlertTriangle,
  Check,
  ChevronDown,
  CirclePlus,
  Clock,
  Filter,
  LoaderCircle,
  Search,
  Wrench,
  X,
} from 'lucide-react'
import AppShell from '../AppShell'
import { ApiError, createOrdenTrabajo, equiposApi, getOrdenesTrabajo, updateEstadoOrdenTrabajo } from '../api'
import type { Equipo, EstadoOT, OrdenTrabajo, OrdenTrabajoRequest, TipoMantenimiento } from '../types'
import { puedeEditarOT, useAuth } from '../auth/auth'

export default function WorkOrderPage() {
  const [ordenes, setOrdenes] = useState<OrdenTrabajo[]>([])
  const [equipos, setEquipos] = useState<Equipo[]>([])
  const [loading, setLoading] = useState(true)

  // Feedback
  const [notice, setNotice] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  // Filtros
  const [search, setSearch] = useState('')
  const [filtroEstado, setFiltroEstado] = useState<string>('TODOS')
  const [filtroTipo, setFiltroTipo] = useState<string>('TODOS')

  // Modal y formulario
  const [modalOpen, setModalOpen] = useState(false)
  const [guardando, setGuardando] = useState(false)
  const [nuevoEquipoId, setNuevoEquipoId] = useState<number | ''>('')
  const [nuevoTipo, setNuevoTipo] = useState<TipoMantenimiento>('CORRECTIVO')
  const [nuevaDescripcion, setNuevaDescripcion] = useState('')
  const [nuevaFecha, setNuevaFecha] = useState('')

  const { usuario } = useAuth()
  const puedeGestionarOT = puedeEditarOT(usuario)

  const cargarDatos = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const [resOrdenes, resEquipos] = await Promise.all([
        getOrdenesTrabajo(),
        equiposApi.listar(new URLSearchParams()),
      ])
      setOrdenes(resOrdenes)
      setEquipos(resEquipos)
    } catch (err) {
      console.error('Error al obtener datos:', err)
      setError('No se pudieron cargar las órdenes de trabajo. Inténtalo nuevamente.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    cargarDatos()
  }, [cargarDatos])

  const handleCrearOrden = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!nuevoEquipoId || !puedeGestionarOT) return

    try {
      setGuardando(true)
      setError(null)

      const payload: OrdenTrabajoRequest = {
        equipoId: Number(nuevoEquipoId),
        tipo: nuevoTipo,
        descripcion: nuevaDescripcion.trim(),
        fechaProgramada: nuevaFecha || undefined,
      }

      const creada = await createOrdenTrabajo(payload)

      setModalOpen(false)
      setNuevoEquipoId('')
      setNuevoTipo('CORRECTIVO')
      setNuevaDescripcion('')
      setNuevaFecha('')
      setNotice(`Orden de trabajo ${creada.codigo ?? 'registrada'} con éxito.`)

      await cargarDatos()
    } catch (err) {
      console.error(err)
      setError('Ocurrió un error al intentar crear la orden de trabajo.')
    } finally {
      setGuardando(false)
    }
  }

  const handleCambioEstado = async (id: number, nuevoEstado: EstadoOT) => {
    if (!puedeGestionarOT) return
    try {
      setError(null)
      await updateEstadoOrdenTrabajo(id, nuevoEstado)
      setNotice('Estado de la orden actualizado correctamente.')
      await cargarDatos()
    } catch (err) {
      console.error(err)
      setError(err instanceof ApiError ? err.message : 'No se pudo cambiar el estado de la orden.')
    }
  }

  const ordenesFiltradas = useMemo(() => {
    return ordenes.filter((ot) => {
      const termino = search.toLowerCase().trim()
      const codigo = ot.codigo ?? ''
      const nombreEquipo = typeof ot.equipo === 'object' ? (ot.equipo?.nombre ?? '') : (ot.nombreEquipo ?? '')
      const coincideBusqueda =
        !termino ||
        codigo.toLowerCase().includes(termino) ||
        nombreEquipo.toLowerCase().includes(termino) ||
        ot.descripcion.toLowerCase().includes(termino)

      const coincideEstado = filtroEstado === 'TODOS' || ot.estado === filtroEstado
      const coincideTipo = filtroTipo === 'TODOS' || ot.tipo === filtroTipo

      return coincideBusqueda && coincideEstado && coincideTipo
    })
  }, [ordenes, search, filtroEstado, filtroTipo])

  const stats = useMemo(() => {
    const pendientes = ordenes.filter((o) => o.estado === 'PENDIENTE').length
    const enProceso = ordenes.filter((o) => o.estado === 'EN_PROCESO').length
    const completadas = ordenes.filter((o) => o.estado === 'COMPLETADA').length
    return { total: ordenes.length, pendientes, enProceso, completadas }
  }, [ordenes])

  const getPillClass = (estado: EstadoOT) => {
    switch (estado) {
      case 'COMPLETADA': return 'pill status-operativo'
      case 'EN_PROCESO': return 'pill status-en_mantenimiento'
      case 'PENDIENTE': return 'pill status-detenido'
      case 'CANCELADA': return 'pill status-baja'
      default: return 'pill'
    }
  }

  const getTipoClass = (tipo: TipoMantenimiento) => {
    switch (tipo) {
      case 'CORRECTIVO': return 'pill critical-alta'
      case 'PREVENTIVO': return 'pill critical-baja'
      case 'PREDICTIVO': return 'pill critical-media'
      default: return 'pill'
    }
  }

  return (
    <AppShell active="ordenes" workOrderCount={ordenes.length}>
      <div className="page-heading">
        <div>
          <div className="eyebrow">GESTIÓN MANTENIMIENTO</div>
          <h1>Órdenes de trabajo</h1>
          <p>Reporte de fallas, asignación y seguimiento de intervenciones técnicas</p>
        </div>
        {puedeGestionarOT && (
          <button className="primary-btn" type="button" onClick={() => setModalOpen(true)}>
            <CirclePlus size={16} /> Nueva orden de trabajo
          </button>
        )}
      </div>

      {notice && (
        <div className="notice">
          <Check size={16} />
          <span>{notice}</span>
          <button type="button" onClick={() => setNotice(null)}>
            <X size={14} />
          </button>
        </div>
      )}

      {error && (
        <div className="error-banner">
          <AlertTriangle size={16} />
          <span>{error}</span>
          <button type="button" onClick={() => setError(null)}>
            <X size={14} />
          </button>
        </div>
      )}

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon teal"><Activity /></div>
          <div className="stat-label">Total registradas</div>
          <div className="stat-value">{stats.total}</div>
          <div className="stat-note">Órdenes totales</div>
        </div>
        <div className="stat-card">
          <div className="stat-icon red"><AlertTriangle /></div>
          <div className="stat-label">Pendientes</div>
          <div className="stat-value">{stats.pendientes}</div>
          <div className="stat-note">Requieren atención</div>
        </div>
        <div className="stat-card">
          <div className="stat-icon orange"><Clock /></div>
          <div className="stat-label">En proceso</div>
          <div className="stat-value">{stats.enProceso}</div>
          <div className="stat-note">Intervenciones activas</div>
        </div>
        <div className="stat-card">
          <div className="stat-icon green"><Wrench /></div>
          <div className="stat-label">Completadas</div>
          <div className="stat-value">{stats.completadas}</div>
          <div className="stat-note">Finalizadas con éxito</div>
        </div>
      </div>

      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Listado de intervenciones</h2>
            <p>Monitoreo y cambio de estados en tiempo real</p>
          </div>
        </div>

        <div className="filters">
          <div className="search-box">
            <Search size={15} />
            <input
              type="text"
              placeholder="Buscar por código, equipo o falla…"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>

          <div className="select-box">
            <Filter size={14} />
            <span>Estado:</span>
            <select value={filtroEstado} onChange={(e) => setFiltroEstado(e.target.value)}>
              <option value="TODOS">Todos</option>
              <option value="PENDIENTE">Pendiente</option>
              <option value="EN_PROCESO">En proceso</option>
              <option value="COMPLETADA">Completada</option>
              <option value="CANCELADA">Cancelada</option>
            </select>
            <ChevronDown size={14} />
          </div>

          <div className="select-box">
            <Filter size={14} />
            <span>Tipo:</span>
            <select value={filtroTipo} onChange={(e) => setFiltroTipo(e.target.value)}>
              <option value="TODOS">Todos</option>
              <option value="CORRECTIVO">Correctivo</option>
              <option value="PREVENTIVO">Preventivo</option>
              <option value="PREDICTIVO">Predictivo</option>
            </select>
            <ChevronDown size={14} />
          </div>
        </div>

        <div className="table-wrap">
          {loading ? (
            <div className="admin-loading">
              <LoaderCircle className="spin" size={20} />
              <span>Cargando órdenes de trabajo…</span>
            </div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>CÓDIGO</th>
                  <th>EQUIPO EN FALLA</th>
                  <th>TIPO</th>
                  <th>ESTADO</th>
                  <th>FECHA PROGRAMADA</th>
                  <th>DESCRIPCIÓN DE LA FALLA</th>
                  <th>ACCIONES</th>
                </tr>
              </thead>
              <tbody>
                {ordenesFiltradas.length === 0 ? (
                  <tr>
                    <td colSpan={7}>
                      <div className="empty">
                        <Wrench size={24} />
                        <strong>Sin registros</strong>
                        <span>No se encontraron órdenes de trabajo asociadas a los criterios.</span>
                      </div>
                    </td>
                  </tr>
                ) : (
                  ordenesFiltradas.map((ot) => {
                    const eqNombre = typeof ot.equipo === 'object' ? ot.equipo?.nombre : (ot.nombreEquipo ?? 'Equipo no asignado')
                    const eqCodigo = typeof ot.equipo === 'object' ? ot.equipo?.codigo : undefined

                    return (
                      <tr key={ot.id}>
                        <td>
                          <strong>{ot.codigo ?? `OT-${ot.id}`}</strong>
                        </td>
                        <td>
                          <div className="asset-cell">
                            <div>
                              <strong>{eqNombre}</strong>
                              {eqCodigo && <span>{eqCodigo}</span>}
                            </div>
                          </div>
                        </td>
                        <td>
                          <span className={getTipoClass(ot.tipo)}>
                            <span />
                            {ot.tipo}
                          </span>
                        </td>
                        <td>
                          <span className={getPillClass(ot.estado)}>
                            <span />
                            {ot.estado.replace('_', ' ')}
                          </span>
                        </td>
                        <td>
                          {ot.fechaProgramada
                            ? new Date(ot.fechaProgramada + 'T00:00:00').toLocaleDateString()
                            : '—'}
                        </td>
                        <td style={{ maxWidth: '280px', whiteSpace: 'normal' }}>
                          {ot.descripcion}
                        </td>
                        <td>
                          {puedeGestionarOT && ot.estado !== 'COMPLETADA' && ot.estado !== 'CANCELADA' ? (
                            <div className="select-box" style={{ height: '32px' }}>
                              <select
                                value={ot.estado}
                                onChange={(e) => handleCambioEstado(ot.id, e.target.value as EstadoOT)}
                              >
                                <option value="PENDIENTE">PENDIENTE</option>
                                <option value="EN_PROCESO">EN PROCESO</option>
                                <option value="COMPLETADA">COMPLETADA</option>
                                <option value="CANCELADA">CANCELADA</option>
                              </select>
                              <ChevronDown size={12} />
                            </div>
                          ) : (
                            <span style={{ color: '#9aa6aa', fontSize: '10px' }}>
                              {ot.estado === 'COMPLETADA' || ot.estado === 'CANCELADA' ? 'Finalizada' : 'Solo lectura'}
                            </span>
                          )}
                        </td>
                      </tr>
                    )
                  })
                )}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {/* Modal de Creación */}
      {modalOpen && (
        <div className="modal-backdrop">
          <div className="modal">
            <div className="modal-header">
              <div>
                <h2>Registrar orden de trabajo</h2>
                <p>Selecciona el equipo que presentó la anomalía y detalla la intervención requerida</p>
              </div>
              <button className="icon-btn" type="button" onClick={() => setModalOpen(false)}>
                <X size={16} />
              </button>
            </div>

            <form onSubmit={handleCrearOrden}>
              <div className="form-grid">
                <label className="field wide">
                  <span>EQUIPO QUE REGISTRÓ LA FALLA *</span>
                  <select
                    required
                    value={nuevoEquipoId}
                    onChange={(e) => setNuevoEquipoId(e.target.value ? Number(e.target.value) : '')}
                  >
                    <option value="">Selecciona un equipo registrado…</option>
                    {equipos.map((eq) => (
                      <option key={eq.id} value={eq.id}>
                        [{eq.codigo}] {eq.nombre} — ({eq.ubicacion})
                      </option>
                    ))}
                  </select>
                </label>

                <label className="field">
                  <span>TIPO DE MANTENIMIENTO *</span>
                  <select
                    value={nuevoTipo}
                    onChange={(e) => setNuevoTipo(e.target.value as TipoMantenimiento)}
                  >
                    <option value="CORRECTIVO">CORRECTIVO (Reparación de falla)</option>
                    <option value="PREVENTIVO">PREVENTIVO (Programado)</option>
                    <option value="PREDICTIVO">PREDICTIVO (Inspección/Monitoreo)</option>
                  </select>
                </label>

                <label className="field">
                  <span>FECHA PROGRAMADA</span>
                  <input
                    type="date"
                    value={nuevaFecha}
                    onChange={(e) => setNuevaFecha(e.target.value)}
                  />
                </label>

                <label className="field wide">
                  <span>DESCRIPCIÓN DETALLADA DE LA FALLA *</span>
                  <textarea
                    required
                    rows={4}
                    placeholder="Escribe el síntoma observado, código de error o trabajo a realizar..."
                    value={nuevaDescripcion}
                    onChange={(e) => setNuevaDescripcion(e.target.value)}
                  />
                </label>
              </div>

              <p className="form-note">
                * Campos obligatorios. La orden se generará automáticamente en estado <strong>PENDIENTE</strong>.
              </p>

              <div className="modal-actions">
                <button className="secondary-btn" type="button" onClick={() => setModalOpen(false)}>
                  Cancelar
                </button>
                <button className="primary-btn" type="submit" disabled={guardando}>
                  {guardando ? (
                    <>
                      <LoaderCircle className="spin" size={14} /> Guardando…
                    </>
                  ) : (
                    'Crear orden de trabajo'
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </AppShell>
  )
}