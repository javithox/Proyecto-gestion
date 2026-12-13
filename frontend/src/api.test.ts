import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, authApi, createOrdenTrabajo } from './api'

const usuario = {
  id: 1,
  nombre: 'Administrador',
  username: 'admin',
  correo: null,
  codigoEmpleado: null,
  rol: 'ADMIN',
  creadoEn: '2026-01-01T00:00:00Z',
}

afterEach(() => vi.restoreAllMocks())

describe('API frontend', () => {
  it('envía las credenciales al iniciar sesión', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(JSON.stringify(usuario), {
      status: 200,
      headers: { 'Content-Type': 'application/json' },
    })))

    await expect(authApi.login('admin', 'clave-segura')).resolves.toEqual(usuario)

    expect(fetch).toHaveBeenCalledWith('/api/auth/login', expect.objectContaining({
      method: 'POST',
      credentials: 'same-origin',
      body: JSON.stringify({ identificador: 'admin', password: 'clave-segura' }),
    }))
  })

  it('convierte una respuesta 409 en ApiError', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(JSON.stringify({ message: 'Ya existe el equipo' }), {
      status: 409,
      headers: { 'Content-Type': 'application/json' },
    })))

    await expect(createOrdenTrabajo({
      equipoId: 10,
      tipo: 'CORRECTIVO',
      descripcion: 'Falla',
      fechaProgramada: null,
    })).rejects.toMatchObject<ApiError>({
      name: 'ApiError',
      status: 409,
      message: 'Ya existe el equipo',
    })
  })

  it('convierte errores de conexión en un mensaje amigable', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('network')))

    await expect(authApi.me()).rejects.toThrow('No se pudo conectar con el servidor')
  })
})
