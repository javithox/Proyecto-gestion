import { describe, expect, it } from 'vitest'
import type { UsuarioPerfil } from '../types'
import { puedeEditarOT } from './auth'

function usuario(rol: string): UsuarioPerfil {
  return {
    id: 1,
    nombre: 'Usuario prueba',
    username: 'prueba',
    correo: null,
    codigoEmpleado: null,
    rol,
    creadoEn: '2026-01-01T00:00:00Z',
  }
}

describe('puedeEditarOT', () => {
  it('permite editar a un administrador', () => {
    expect(puedeEditarOT(usuario('ADMIN'))).toBe(true)
  })

  it('permite editar a un técnico sin distinguir mayúsculas', () => {
    expect(puedeEditarOT(usuario('tecnico'))).toBe(true)
  })

  it('rechaza usuarios sin permisos', () => {
    expect(puedeEditarOT(usuario('EMPLEADO'))).toBe(false)
  })

  it('rechaza una sesión inexistente', () => {
    expect(puedeEditarOT(null)).toBe(false)
  })
})
