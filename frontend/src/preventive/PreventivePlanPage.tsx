import { useCallback, useEffect, useMemo, useState } from 'react'
import {
  AlertTriangle,
  Calendar,
  Check,
  ChevronDown,
  CirclePlus,
  Clock,
  Filter,
  LoaderCircle,
  Play,
  Search,
  Wrench,
  X,
} from 'lucide-react'
import AppShell from '../AppShell'
import { createOrdenTrabajo, equiposApi } from '../api'
import type { Equipo } from '../types'
import { puedeEditarOT, useAuth } from '../auth/auth'

export interface PlanPreventivo {
  id: number
  codigo: string
  equipoId: number
  equipo?: Equipo
  titulo: string
  frecuenciaDias: number
  ultimaEjecucion?: string
  proximaEjecucion: string
  estado: 'ACTIVO' | 'PAUSADO'
  descripcion: string
}

export default function PreventivePlanPage() {
  const [planes, setPlanes] = useState<PlanPreventivo[]>([])
  const [equipos, setEquipos] = useState<Equipo[]>([])
  const [loading, setLoading] = useState(true)

  // Feedback
  const [notice, setNotice] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  // Filtros
  const [search, setSearch] = useState('')
  const [filtroEstado, setFiltroEstado] = useState<string>('TODOS')

  // Modal de Plan
  const [modalOpen, setModalOpen] = useState(false)
  const [guardando, setGuardando] = useState(false)
  const [equipoId, setEquipoId] = useState<number | ''>('')
  const [titulo, setTitulo] = useState('')
  const [frecuenciaDias, setFrecuenciaDias] = useState<number>(30)
  const [proximaFecha, setProximaFecha] = useState('')
  const [descripcion, setDescripcion] = useState('')

  const { usuario } = useAuth()
  const puedeGestionar = puedeEditarOT(usuario)

  const cargarDatos = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const resEquipos = await equiposApi.listar(new URLSearchParams())
      setEquipos(resEquipos)

      setPlanes([
        {
          id: 1,
          codigo: 'PLN-001',
          equipoId: resEquipos[0]?.id || 1,
          equipo: resEquipos[0],
          titulo: 'Mantenimiento preventivo mensual de motor',
          frecuenciaDias: 30,
          ultimaEjecucion: '2026-09-15',
          proximaEjecucion: '2026-10-15',
          estado: 'ACTIVO',
          descripcion: 'Inspección de rodamientos, lubricación y ajuste de tensiones.',
        },
      ])
    } catch (err) {
      console.error('Error al cargar datos:', err)
      setError('No se pudieron cargar los planes preventivos.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    cargarDatos()
  }, [cargarDatos])

  const handleCrearPlan = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!equipoId || !puedeGestionar) return

    try {
      setGuardando(true)
      const equipoSeleccionado = equipos.find((eq) => eq.id === Number(equipoId))

      const nuevoPlan: PlanPreventivo = {
        id: Date.now(),
        codigo: `PLN-${Math.floor(100 + Math.random() * 900)}`,
        equipoId: Number(equipoId),
        equipo: equipoSeleccionado,
        titulo: titulo.trim(),
        frecuenciaDias: Number(frecuenciaDias),
        proximaEjecucion: proximaFecha,
        estado: 'ACTIVO',
        descripcion: descripcion.trim(),
      }

      setPlanes((prev) => [nuevoPlan, ...prev])
      setModalOpen(false)
      setEquipoId('')
      setTitulo('')
      setFrecuenciaDias(30)
      setProximaFecha('')
      setDescripcion('')
      setNotice(`Plan preventivo ${nuevoPlan.codigo} creado correctamente.`)
    } catch (err) {
      console.error(err)
      setError('Error al registrar el plan preventivo.')
    } finally {
      setGuardando(false)
    }
  }

  const handleGenerarOT = async (plan: PlanPreventivo) => {
    if (!puedeGestionar) return
    try {
      await createOrdenTrabajo({
        equipoId: plan.equipoId,
        tipo: 'PREVENTIVO',
        descripcion: `[Generado desde Plan ${plan.codigo}] ${plan.titulo}: ${plan.descripcion}`,
        fechaProgramada: plan.proximaEjecucion,
      })
      setNotice(`Orden de Trabajo de Mantenimiento Preventivo generada desde ${plan.codigo}.`)
    } catch (err) {
      console.error(err)
      setError('No se pudo generar la OT preventiva.')
    }
  }

  const planesFiltrados = useMemo(() => {
    return planes.filter((p) => {
      const termino = search.toLowerCase().trim()
      const coincideSearch =
        !termino ||
        p.codigo.toLowerCase().includes(termino) ||
        p.titulo.toLowerCase().includes(termino) ||
        (p.equipo?.nombre || '').toLowerCase().includes(termino)

      const coincideEstado = filtroEstado === 'TODOS' || p.estado === filtroEstado
      return coincideSearch && coincideEstado
    })
  }, [planes, search, filtroEstado])

  return (
    <AppShell active="planes">
      <div className="page-heading">
        <div>
          <div className="eyebrow">MÓDULO 2 — PLANIFICACIÓN</div>
          <h1>Planes de mantenimiento preventivo</h1>
          <p>Programación de pautas periódicas e inspecciones rutinarias para activos</p>
        </div>
        {puedeGestionar && (
          <button className="primary-btn" type="button" onClick={() => setModalOpen(true)}>
            <CirclePlus size={16} /> Crear plan preventivo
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
          <div className="stat-icon teal"><Calendar /></div>
          <div className="stat-label">Planes Activos</div>
          <div className="stat-value">{planes.filter((p) => p.estado === 'ACTIVO').length}</div>
          <div className="stat-note">En ciclo de ejecución</div>
        </div>
        <div className="stat-card">
          <div className="stat-icon orange"><Clock /></div>
          <div className="stat-label">Próximos este mes</div>
          <div className="stat-value">{planes.length}</div>
          <div className="stat-note">Mantenimientos agendados</div>
        </div>
      </div>

      <div className="panel">
        <div className="panel-heading">
          <div>
            <h2>Programación de Pautas Preventivas</h2>
            <p>Monitoreo de frecuencias e inicio manual de pautas</p>
          </div>
        </div>

        <div className="filters">
          <div className="search-box">
            <Search size={15} />
            <input
              type="text"
              placeholder="Buscar plan, equipo o actividad…"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>

          <div className="select-box">
            <Filter size={14} />
            <span>Estado:</span>
            <select value={filtroEstado} onChange={(e) => setFiltroEstado(e.target.value)}>
              <option value="TODOS">Todos</option>
              <option value="ACTIVO">Activo</option>
              <option value="PAUSADO">Pausado</option>
            </select>
            <ChevronDown size={14} />
          </div>
        </div>

        <div className="table-wrap">
          {loading ? (
            <div className="admin-loading">
              <LoaderCircle className="spin" size={20} />
              <span>Cargando planes preventivos…</span>
            </div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>CÓDIGO</th>
                  <th>TÍTULO / PAUTA</th>
                  <th>EQUIPO</th>
                  <th>FRECUENCIA</th>
                  <th>PRÓXIMA EJECUCIÓN</th>
                  <th>ESTADO</th>
                  <th>ACCIONES</th>
                </tr>
              </thead>
              <tbody>
                {planesFiltrados.length === 0 ? (
                  <tr>
                    <td colSpan={7}>
                      <div className="empty">
                        <Wrench size={24} />
                        <strong>Sin planes preventivos registrados</strong>
                        <span>Crea un nuevo plan preventivo asociado a un equipo del Catastro.</span>
                      </div>
                    </td>
                  </tr>
                ) : (
                  planesFiltrados.map((plan) => (
                    <tr key={plan.id}>
                      <td><strong>{plan.codigo}</strong></td>
                      <td>
                        <strong>{plan.titulo}</strong>
                        <div style={{ fontSize: '11px', color: '#62747b' }}>{plan.descripcion}</div>
                      </td>
                      <td>
                        <strong>{plan.equipo?.nombre || 'N/A'}</strong>
                        <div style={{ fontSize: '10px', color: '#829198' }}>{plan.equipo?.codigo}</div>
                      </td>
                      <td>Cada {plan.frecuenciaDias} días</td>
                      <td>{plan.proximaEjecucion || '—'}</td>
                      <td>
                        <span className={`pill ${plan.estado === 'ACTIVO' ? 'status-operativo' : 'status-baja'}`}>
                          <span />
                          {plan.estado}
                        </span>
                      </td>
                      <td>
                        {puedeGestionar ? (
                          <button
                            type="button"
                            className="secondary-btn"
                            style={{ padding: '6px 10px', fontSize: '10px' }}
                            onClick={() => handleGenerarOT(plan)}
                            title="Generar Orden de Trabajo ahora"
                          >
                            <Play size={12} /> Generar OT
                          </button>
                        ) : (
                          <span style={{ color: '#9aa6aa', fontSize: '10px' }}>Solo lectura</span>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          )}
        </div>
      </div>

      {modalOpen && (
        <div className="modal-backdrop">
          <div className="modal">
            <div className="modal-header">
              <div>
                <h2>Nuevo plan preventivo</h2>
                <p>Define la pauta rutinaria y la frecuencia de mantenimiento</p>
              </div>
              <button className="icon-btn" type="button" onClick={() => setModalOpen(false)}>
                <X size={16} />
              </button>
            </div>

            <form onSubmit={handleCrearPlan}>
              <div className="form-grid">
                <label className="field wide">
                  <span>EQUIPO DEL CATASTRO *</span>
                  <select
                    required
                    value={equipoId}
                    onChange={(e) => setEquipoId(e.target.value ? Number(e.target.value) : '')}
                  >
                    <option value="">Selecciona un equipo…</option>
                    {equipos.map((eq) => (
                      <option key={eq.id} value={eq.id}>
                        [{eq.codigo}] {eq.nombre} — ({eq.ubicacion})
                      </option>
                    ))}
                  </select>
                </label>

                <label className="field wide">
                  <span>TÍTULO / NOMBRE DE LA PAUTA *</span>
                  <input
                    required
                    type="text"
                    placeholder="Ej. Cambio de filtros y lubricación mensual"
                    value={titulo}
                    onChange={(e) => setTitulo(e.target.value)}
                  />
                </label>

                <label className="field">
                  <span>FRECUENCIA (DÍAS) *</span>
                  <input
                    required
                    type="number"
                    min={1}
                    value={frecuenciaDias}
                    onChange={(e) => setFrecuenciaDias(Number(e.target.value))}
                  />
                </label>

                <label className="field">
                  <span>FECHA DE PRÓXIMA EJECUCIÓN *</span>
                  <input
                    required
                    type="date"
                    value={proximaFecha}
                    onChange={(e) => setProximaFecha(e.target.value)}
                  />
                </label>

                <label className="field wide">
                  <span>DETALLE DE TAREAS Y PROCEDIMIENTO *</span>
                  <textarea
                    required
                    rows={4}
                    placeholder="Lista de verificación, repuestos requeridos o pauta técnica..."
                    value={descripcion}
                    onChange={(e) => setDescripcion(e.target.value)}
                  />
                </label>
              </div>

              <div className="modal-actions">
                <button className="secondary-btn" type="button" onClick={() => setModalOpen(false)}>
                  Cancelar
                </button>
                <button className="primary-btn" type="submit" disabled={guardando}>
                  {guardando ? 'Guardando…' : 'Guardar plan preventivo'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </AppShell>
  )
}