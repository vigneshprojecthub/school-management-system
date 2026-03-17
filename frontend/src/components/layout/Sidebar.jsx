import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import {
  LayoutDashboard, Users, UserCheck, UserCog, CalendarCheck, CreditCard,
  BarChart3, Truck, Bell, FileText, Sparkles, LogOut, GraduationCap,
  ClipboardList, Wallet, PocketKnife, User
} from 'lucide-react'
import clsx from 'clsx'
import toast from 'react-hot-toast'

const ALL_NAV = [
  { to: '/',              icon: LayoutDashboard, label: 'Dashboard',     roles: ['ADMIN','TRUST','TEACHER','STUDENT','PARENT','STAFF'] },
  { to: '/admissions',   icon: ClipboardList,   label: 'Admissions',    roles: ['ADMIN','TRUST'] },
  { to: '/students',     icon: GraduationCap,   label: 'Students',      roles: ['ADMIN','TRUST','TEACHER'] },
  { to: '/teachers',     icon: UserCheck,       label: 'Teachers',      roles: ['ADMIN','TRUST'] },
  { to: '/staff',        icon: UserCog,         label: 'Staff',         roles: ['ADMIN','TRUST'] },
  { to: '/attendance',   icon: CalendarCheck,   label: 'Attendance',    roles: ['ADMIN','TRUST','TEACHER','STUDENT','PARENT'] },
  { to: '/fees',         icon: CreditCard,      label: 'Fees',          roles: ['ADMIN','TRUST','STUDENT','PARENT'] },
  { to: '/accounts',     icon: BarChart3,       label: 'Accounts',      roles: ['ADMIN','TRUST'] },
  { to: '/salary',       icon: Wallet,          label: 'Salary',        roles: ['ADMIN','TRUST'] },
  { to: '/transport',    icon: Truck,           label: 'Transport',     roles: ['ADMIN','TRUST'] },
  { to: '/leaves',       icon: PocketKnife,     label: 'Leaves',        roles: ['ADMIN','TEACHER','STAFF'] },
  { to: '/notifications',icon: Bell,            label: 'Notifications', roles: ['ADMIN','TRUST','TEACHER','STUDENT','PARENT','STAFF'] },
  { to: '/ai',           icon: Sparkles,        label: 'AI Assistant',  roles: ['ADMIN','TRUST'] },
  { to: '/reports',      icon: FileText,        label: 'Reports',       roles: ['ADMIN','TRUST','TEACHER'] },
  { to: '/profile',      icon: User,            label: 'Profile',       roles: ['ADMIN','TRUST','TEACHER','STUDENT','PARENT','STAFF'] },
]

export default function Sidebar({ open, onClose }) {
  const { user, logout, hasRole } = useAuth()
  const navigate = useNavigate()

  const visibleNav = ALL_NAV.filter(n => n.roles.some(r => hasRole(r)))

  const handleLogout = async () => {
    await logout()
    toast.success('Logged out')
    navigate('/login')
  }

  const initials = user?.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase() || 'U'
  const role = user?.roles?.[0] || ''

  return (
    <>
      {/* Overlay (mobile) */}
      {open && (
        <div className="fixed inset-0 bg-black/40 z-30 lg:hidden" onClick={onClose} />
      )}

      {/* Sidebar */}
      <aside className={clsx(
        'fixed top-0 left-0 h-full w-64 bg-white border-r border-slate-100 z-40 flex flex-col',
        'transition-transform duration-300 ease-in-out',
        open ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'
      )}>
        {/* Logo */}
        <div className="px-5 py-5 border-b border-slate-100 flex-shrink-0">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 bg-primary-600 rounded-xl flex items-center justify-center flex-shrink-0">
              <GraduationCap className="w-5 h-5 text-white" />
            </div>
            <div>
              <div className="font-display font-600 text-slate-900 text-base leading-tight">SchoolERP</div>
              <div className="text-xs text-slate-400">St. Mary's School</div>
            </div>
          </div>
        </div>

        {/* Nav */}
        <nav className="flex-1 overflow-y-auto no-scrollbar px-3 py-4 space-y-0.5">
          {visibleNav.map(({ to, icon: Icon, label }) => (
            <NavLink key={to} to={to} end={to === '/'}
              onClick={() => onClose?.()}
              className={({ isActive }) => clsx('sidebar-link', isActive && 'active')}>
              <Icon className="w-4 h-4 flex-shrink-0" />
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>

        {/* User */}
        <div className="border-t border-slate-100 p-3 flex-shrink-0">
          <div className="flex items-center gap-3 px-2 py-2 rounded-xl hover:bg-slate-50 transition-colors">
            <div className="w-8 h-8 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center text-xs font-600 flex-shrink-0">
              {initials}
            </div>
            <div className="flex-1 min-w-0">
              <div className="text-sm font-medium text-slate-800 truncate">{user?.fullName}</div>
              <div className="text-xs text-slate-400 truncate">{role}</div>
            </div>
            <button onClick={handleLogout} title="Logout"
              className="text-slate-400 hover:text-red-500 transition-colors p-1">
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        </div>
      </aside>
    </>
  )
}
