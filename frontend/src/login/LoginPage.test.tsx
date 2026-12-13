import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import LoginPage from './LoginPage'

const iniciarSesion = vi.fn()
const crearCuentaInicial = vi.fn()

vi.mock('../auth/auth', () => ({
  useAuth: () => ({
    usuario: null,
    loading: false,
    error: '',
    needsSetup: false,
    iniciarSesion,
    crearCuentaInicial,
  }),
}))

function renderPage() {
  return render(
    <MemoryRouter>
      <LoginPage />
    </MemoryRouter>,
  )
}

describe('LoginPage', () => {
  beforeEach(() => {
    iniciarSesion.mockReset()
    crearCuentaInicial.mockReset()
  })

  it('muestra el formulario de inicio de sesión', () => {
    renderPage()

    expect(screen.getByRole('heading', { name: 'Iniciar Sesion' })).toBeInTheDocument()
    expect(screen.getByLabelText(/Usuario o correo electrónico/i)).toBeInTheDocument()
  })

  it('envía las credenciales ingresadas', async () => {
    iniciarSesion.mockResolvedValue(undefined)
    const user = userEvent.setup()
    renderPage()

    await user.type(screen.getByLabelText(/Usuario o correo electrónico/i), 'admin')
    await user.type(screen.getByLabelText(/^Contraseña$/i), 'clave-muy-segura')
    await user.click(screen.getByRole('button', { name: 'Iniciar sesión' }))

    expect(iniciarSesion).toHaveBeenCalledWith('admin', 'clave-muy-segura')
  })
})
