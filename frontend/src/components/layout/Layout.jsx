import { useState, useEffect } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import { Menu, Bell, Search } from 'lucide-react'
import { useQuery } from '@tanstack/react-query'
import Sidebar from './Sidebar'
import { notificationsApi } from '../../services/api'
import { useAuth } from '../../context/AuthContext'

const PAGE_TITLES = {
  '/':               'Dashboard',
  '/admissions':     'Admissions',
  '/students':       'Students',
  '/teachers':       'Teachers',
  '/staff':          'Staff',
  '/attendance':     'Attendance',
  '/fees':           'Fees',
  '/accounts':       'Accounts',
  '/salary':         'Salary',
  '/transport':      'Transport',
  '/notifications':  'Notifications',
  '/leaves':         'Leave Management',
  '/ai':             'AI Assistant',
  '/reports':        'Reports',
  '/profile':        'Profile',
}

function Topbar({ onMenuClick }) {
  const location = useLocation()
  const title    = PAGE_TITLES[location.pathname] || 'Dashboard'
  const { user } = useAuth()

  const { data: unread } = useQuery({
    queryKey: ['unread-count'],
    queryFn:  () => notificationsApi.unreadCount().then(r => r.data.data),
    refetchInterval: 60_000,
  })

  return (
    <header className="sticky top-0 z-20 bg-white/80 backdrop-blur-md border-b border-slate-100 px-4 lg:px-6 h-14 flex items-center gap-4">
      <button onClick={onMenuClick}
        className="lg:hidden text-slate-500 hover:text-slate-800 p-1 rounded-lg hover:bg-slate-100 transition-colors">
        <Menu className="w-5 h-5" />
      </button>

      <h1 className="font-display font-600 text-slate-900 text-base">{title}</h1>

      <div className="flex-1" />

      {/* Search */}
      <div className="hidden sm:flex items-center gap-2 bg-slate-100 rounded-xl px-3 py-1.5 text-sm text-slate-400 w-48 cursor-pointer hover:bg-slate-200 transition-colors">
        <Search className="w-3.5 h-3.5" />
        <span>Search...</span>
        <span className="ml-auto text-xs bg-white rounded px-1.5 py-0.5 text-slate-400 border border-slate-200">⌘K</span>
      </div>

      {/* Notifications bell */}
      <a href="/notifications" className="relative text-slate-500 hover:text-slate-800 p-2 rounded-xl hover:bg-slate-100 transition-colors">
        <Bell className="w-4.5 h-4.5" style={{ width: '18px', height: '18px' }} />
        {unread > 0 && (
          <span className="absolute top-1 right-1 w-4 h-4 bg-red-500 text-white text-[10px] font-600 rounded-full flex items-center justify-center">
            {unread > 9 ? '9+' : unread}
          </span>
        )}
      </a>

      {/* Avatar */}
      <div className="w-8 h-8 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center text-xs font-600 cursor-pointer">
        {user?.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase()}
      </div>
    </header>
  )
}

export default function Layout() {
  const [sidebarOpen, setSidebarOpen] = useState(false)

  return (
    <div className="flex h-screen bg-slate-50">
      <Sidebar open={sidebarOpen} onClose={() => setSidebarOpen(false)} />

      {/* Main */}
      <div className="flex-1 lg:ml-64 flex flex-col min-h-0 min-w-0">
        <Topbar onMenuClick={() => setSidebarOpen(true)} />
        <main className="flex-1 overflow-y-auto p-4 lg:p-6 animate-fade-in">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
