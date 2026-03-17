import { useAuth } from '../context/AuthContext'
import { GraduationCap, Mail, Phone, Shield, Calendar } from 'lucide-react'

export default function ProfilePage() {
  const { user } = useAuth()
  if (!user) return null

  const initials = user.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase() || 'U'
  const role     = user.roles?.[0] || 'USER'

  const ROLE_COLORS = {
    ADMIN:   'bg-primary-100 text-primary-700',
    TRUST:   'bg-purple-100  text-purple-700',
    TEACHER: 'bg-green-100   text-green-700',
    STUDENT: 'bg-blue-100    text-blue-700',
    PARENT:  'bg-amber-100   text-amber-700',
    STAFF:   'bg-slate-100   text-slate-700',
  }

  return (
    <div className="max-w-lg mx-auto space-y-5 animate-slide-up">
      {/* Avatar card */}
      <div className="card p-8 flex flex-col items-center text-center">
        <div className={`w-20 h-20 rounded-2xl flex items-center justify-center text-2xl font-display font-600 mb-4 ${ROLE_COLORS[role] || 'bg-slate-100 text-slate-700'}`}>
          {initials}
        </div>
        <h2 className="font-display font-600 text-slate-900 text-xl">{user.fullName}</h2>
        <p className="text-slate-400 text-sm mt-1">{user.email}</p>
        <div className="mt-3 flex items-center gap-1.5">
          <Shield className="w-3.5 h-3.5 text-slate-400" />
          <span className={`badge ${ROLE_COLORS[role] || 'badge-slate'}`}>{role}</span>
        </div>
      </div>

      {/* Details */}
      <div className="card p-5 space-y-4">
        <h3 className="font-display font-600 text-slate-800 text-sm">Account Information</h3>
        <div className="space-y-3">
          {[
            { icon: Mail,          label: 'Email',  value: user.email        },
            { icon: Phone,         label: 'Phone',  value: user.phone || 'Not provided' },
            { icon: Shield,        label: 'Role',   value: role              },
            { icon: GraduationCap, label: 'User ID', value: `#${user.id}`   },
          ].map(({ icon: Icon, label, value }) => (
            <div key={label} className="flex items-center gap-3 py-2 border-b border-slate-50 last:border-0">
              <div className="w-8 h-8 rounded-xl bg-slate-100 flex items-center justify-center flex-shrink-0">
                <Icon className="w-3.5 h-3.5 text-slate-400" />
              </div>
              <div>
                <p className="text-xs text-slate-400">{label}</p>
                <p className="text-sm font-medium text-slate-800">{value}</p>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* App info */}
      <div className="card p-5">
        <h3 className="font-display font-600 text-slate-800 text-sm mb-3">About</h3>
        <div className="space-y-2 text-sm text-slate-500">
          <p>SchoolERP v1.0.0</p>
          <p>Spring Boot 3.3.5 · React 18 · Tailwind CSS</p>
          <p>© 2025 St. Mary's School</p>
        </div>
      </div>
    </div>
  )
}
