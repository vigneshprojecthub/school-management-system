import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'
import { Eye, EyeOff, GraduationCap, BookOpen, Users, BarChart3, AlertCircle } from 'lucide-react'

const DEMO_ACCOUNTS = [
  { role: 'Admin',   email: 'admin@school.com',   password: 'Admin@123',   color: 'bg-blue-500' },
  { role: 'Teacher', email: 'teacher@school.com', password: 'Teacher@123', color: 'bg-green-500' },
  { role: 'Student', email: 'st-2024-0001@student.school.com', password: 'Student@123', color: 'bg-purple-500' },
  { role: 'Parent',  email: 'parent@school.com',  password: 'Parent@123',  color: 'bg-amber-500' },
]

export default function LoginPage() {
  const [email,    setEmail]    = useState('')
  const [password, setPassword] = useState('')
  const [showPw,   setShowPw]   = useState(false)
  const [loading,  setLoading]  = useState(false)
  const [errMsg,   setErrMsg]   = useState('')

  const { login } = useAuth()
  const navigate  = useNavigate()

  const handleSubmit = async e => {
    e.preventDefault()
    if (!email || !password) {
      setErrMsg('Please enter your email and password.')
      return
    }
    setErrMsg('')
    setLoading(true)
    try {
      await login(email.trim(), password)
      toast.success('Welcome back!')
      navigate('/', { replace: true })
    } catch (err) {
      const status = err?.response?.status
      if (status === 401) {
        setErrMsg('Incorrect email or password. Please try again.')
      } else if (status === 0 || !err?.response) {
        setErrMsg('Cannot connect to server. Make sure the Spring Boot backend is running on port 8080.')
      } else {
        setErrMsg(err?.response?.data?.message || 'Login failed. Please try again.')
      }
    } finally {
      setLoading(false)
    }
  }

  const fillDemo = acc => {
    setEmail(acc.email)
    setPassword(acc.password)
    setErrMsg('')
  }

  return (
    <div className="min-h-screen flex">
      {/* Left — branding panel (desktop only) */}
      <div className="hidden lg:flex lg:w-1/2 bg-gradient-to-br from-primary-900 via-primary-800 to-primary-700 flex-col justify-between p-12 relative overflow-hidden">
        {/* Decorative rings */}
        <div className="absolute inset-0 opacity-10 pointer-events-none">
          {[...Array(5)].map((_, i) => (
            <div key={i} className="absolute rounded-full border border-white/30"
              style={{
                width:  `${(i + 2) * 120}px`,
                height: `${(i + 2) * 120}px`,
                top: '50%', left: '50%',
                transform: 'translate(-50%,-50%)',
              }} />
          ))}
        </div>

        <div className="relative z-10">
          <div className="flex items-center gap-3 mb-1">
            <div className="w-10 h-10 bg-white/20 backdrop-blur rounded-xl flex items-center justify-center">
              <GraduationCap className="w-5 h-5 text-white" />
            </div>
            <span className="font-display font-600 text-white text-xl">SchoolERP</span>
          </div>
          <p className="text-primary-300 text-sm ml-1">St. Mary's School Management System</p>
        </div>

        <div className="relative z-10 space-y-8">
          <div>
            <h1 className="text-4xl font-display font-600 text-white leading-tight">
              Smart management for modern schools
            </h1>
            <p className="text-primary-200 mt-3 text-base leading-relaxed">
              Admissions, attendance, fees, AI analytics — all in one place.
            </p>
          </div>
          <div className="grid grid-cols-2 gap-3">
            {[
              { icon: Users,      label: 'Students',        val: '1,248+' },
              { icon: BarChart3,  label: 'Fee Collection',  val: '87%' },
              { icon: BookOpen,   label: 'Attendance Rate', val: '91.2%' },
              { icon: GraduationCap, label: 'Teachers',     val: '84' },
            ].map(({ icon: Icon, label, val }) => (
              <div key={label} className="bg-white/10 backdrop-blur rounded-xl p-4">
                <Icon className="w-4 h-4 text-primary-200 mb-2" />
                <div className="text-white font-display font-600 text-lg">{val}</div>
                <div className="text-primary-300 text-xs">{label}</div>
              </div>
            ))}
          </div>
        </div>

        <p className="relative z-10 text-primary-400 text-xs">
          © 2025 SchoolERP · Spring Boot + React
        </p>
      </div>

      {/* Right — login form */}
      <div className="flex-1 flex flex-col justify-center px-6 sm:px-12 lg:px-16 py-12 bg-white">
        <div className="w-full max-w-sm mx-auto">

          {/* Mobile logo */}
          <div className="flex items-center gap-2 mb-10 lg:hidden">
            <div className="w-8 h-8 bg-primary-600 rounded-xl flex items-center justify-center">
              <GraduationCap className="w-4 h-4 text-white" />
            </div>
            <span className="font-display font-600 text-slate-900">SchoolERP</span>
          </div>

          <h2 className="text-2xl font-display font-600 text-slate-900 mb-1">Sign in</h2>
          <p className="text-slate-500 text-sm mb-8">Enter your credentials to continue</p>

          {/* Error banner */}
          {errMsg && (
            <div className="flex items-start gap-2.5 px-4 py-3 mb-5 rounded-xl bg-red-50 border border-red-100 text-red-700 text-sm animate-slide-up">
              <AlertCircle className="w-4 h-4 mt-0.5 flex-shrink-0" />
              <span>{errMsg}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4" noValidate>
            <div>
              <label className="label">Email address</label>
              <input
                type="email"
                value={email}
                onChange={e => { setEmail(e.target.value); setErrMsg('') }}
                className="input"
                placeholder="admin@school.com"
                autoFocus
                autoComplete="email"
                disabled={loading}
              />
            </div>
            <div>
              <label className="label">Password</label>
              <div className="relative">
                <input
                  type={showPw ? 'text' : 'password'}
                  value={password}
                  onChange={e => { setPassword(e.target.value); setErrMsg('') }}
                  className="input pr-10"
                  placeholder="••••••••"
                  autoComplete="current-password"
                  disabled={loading}
                />
                <button
                  type="button"
                  onClick={() => setShowPw(v => !v)}
                  tabIndex={-1}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 transition-colors">
                  {showPw ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
            </div>

            <button
              type="submit"
              disabled={loading || !email || !password}
              className="btn-primary w-full justify-center py-2.5 text-base mt-2 disabled:opacity-60">
              {loading
                ? <>
                    <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
                    Signing in...
                  </>
                : 'Sign in'}
            </button>
          </form>

          {/* Demo accounts */}
          <div className="mt-8">
            <div className="flex items-center gap-2 mb-3">
              <div className="flex-1 h-px bg-slate-100" />
              <span className="text-xs text-slate-400 px-2 whitespace-nowrap">Quick login (demo)</span>
              <div className="flex-1 h-px bg-slate-100" />
            </div>
            <div className="grid grid-cols-2 gap-2">
              {DEMO_ACCOUNTS.map(acc => (
                <button
                  key={acc.role}
                  type="button"
                  onClick={() => fillDemo(acc)}
                  className="flex items-center gap-2 px-3 py-2 rounded-xl border border-slate-200
                             hover:border-slate-300 hover:bg-slate-50 transition-all text-left group">
                  <div className={`w-2 h-2 rounded-full flex-shrink-0 ${acc.color}`} />
                  <span className="text-xs text-slate-600 font-medium group-hover:text-slate-900 truncate">
                    {acc.role}
                  </span>
                </button>
              ))}
            </div>
            <p className="text-xs text-slate-400 text-center mt-3">
              Click a role to fill credentials, then press Sign in
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}
