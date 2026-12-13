import { LoaderCircle } from 'lucide-react'
import { Navigate, Outlet, Route, Routes } from 'react-router-dom'
import EquipmentPage from './EquipmentPage'
import LoginPage from './login/LoginPage'
import ProfilePage from './profile/ProfilePage'
import AdminUsersPage from './admin/AdminUsersPage'
import InventoryPage from './InventoryPage'
import { useAuth } from './auth/auth'
import WorkOrderPage from './Order/WorkOrderPage'
import PreventivePlanPage from './preventive/PreventivePlanPage'

function RequireUser() {
  const { usuario, loading } = useAuth()
  if (loading) return <div className="auth-screen"><LoaderCircle className="spin" size={25} /><span>Verificando sesión…</span></div>
  if (!usuario) return <Navigate to="/login" replace />
  return <Outlet />
}
export type Tab = 'equipos' | 'perfil' | 'inventario' | 'ordenes' | 'planes'
export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<RequireUser />}>
        <Route path="/catrastro" element={<EquipmentPage />} />
        <Route path="/planes" element={<PreventivePlanPage />} />
        <Route path="/ordenes" element={<WorkOrderPage />} />
        <Route path="/inventario" element={<InventoryPage />} />
        <Route path="/perfil" element={<ProfilePage />} />
        <Route path="/admin/usuarios" element={<AdminUsersPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
