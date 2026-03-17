import { useQuery } from '@tanstack/react-query'
import { useAuth } from '../context/AuthContext'
import { dashboardApi } from '../services/api'
import { StatCard, PageLoader, Alert } from '../components/ui'
import { Users, GraduationCap, CreditCard, CalendarCheck, TrendingUp, AlertTriangle, Activity } from 'lucide-react'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, LineChart, Line, CartesianGrid } from 'recharts'
import { formatDistanceToNow } from 'date-fns'

// ── Admin Dashboard ────────────────────────────────────────────────────────

function AdminDashboard() {
  const { data, isLoading, error } = useQuery({
    queryKey: ['dashboard-admin'],
    queryFn: () => dashboardApi.admin().then(r => r.data.data),
  })

  if (isLoading) return <PageLoader />
  if (error) return <Alert type="error" message="Failed to load dashboard" />

  const trend = data?.monthlyFeeTrend || []
  const chartData = trend.map(t => ({
    name: t.month,
    amount: Math.round((t.collected || 0) / 1000),
  }))

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Stats */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard label="Total Students"   value={data?.totalStudents?.toLocaleString()} icon={GraduationCap} color="blue" />
        <StatCard label="Total Teachers"   value={data?.totalTeachers?.toLocaleString()} icon={Users}         color="green" />
        <StatCard label="Fee Collected Today" value={`₹${(data?.feeCollectedToday || 0).toLocaleString('en-IN')}`} icon={CreditCard} color="purple" />
        <StatCard label="Pending Admissions" value={data?.pendingAdmissions}           icon={Activity}       color="amber" />
      </div>

      {/* Charts */}
      <div className="grid lg:grid-cols-3 gap-4">
        <div className="card p-5 lg:col-span-2">
          <h3 className="font-display font-600 text-slate-800 text-sm mb-4">Monthly Fee Collection (₹ thousands)</h3>
          {chartData.length > 0 ? (
            <ResponsiveContainer width="100%" height={200}>
              <BarChart data={chartData} barSize={28}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                <YAxis tick={{ fontSize: 12, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                <Tooltip
                  formatter={v => [`₹${v}K`, 'Collected']}
                  contentStyle={{ borderRadius: '12px', border: '1px solid #e2e8f0', fontSize: '13px' }}
                />
                <Bar dataKey="amount" fill="#2563eb" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : <div className="h-48 flex items-center justify-center text-slate-400 text-sm">No data yet</div>}
        </div>

        <div className="card p-5">
          <h3 className="font-display font-600 text-slate-800 text-sm mb-4">Quick Actions</h3>
          <div className="space-y-2">
            {[
              { label: 'New Admission',   href: '/admissions',  color: 'text-blue-600   bg-blue-50   hover:bg-blue-100' },
              { label: 'Mark Attendance', href: '/attendance',  color: 'text-green-600  bg-green-50  hover:bg-green-100' },
              { label: 'Generate Fees',   href: '/fees',        color: 'text-purple-600 bg-purple-50 hover:bg-purple-100' },
              { label: 'View Reports',    href: '/reports',     color: 'text-amber-600  bg-amber-50  hover:bg-amber-100' },
              { label: 'AI Assistant',    href: '/ai',          color: 'text-slate-600  bg-slate-100 hover:bg-slate-200' },
            ].map(q => (
              <a key={q.label} href={q.href}
                className={`flex items-center justify-between px-3 py-2.5 rounded-xl text-sm font-medium transition-colors ${q.color}`}>
                {q.label}
                <span className="text-lg leading-none">→</span>
              </a>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

// ── Teacher Dashboard ──────────────────────────────────────────────────────

function TeacherDashboard() {
  const { user } = useAuth()
  return (
    <div className="space-y-6 animate-fade-in">
      <div className="card p-6">
        <h2 className="font-display font-600 text-slate-900 text-lg mb-1">Welcome back, {user?.fullName?.split(' ')[0]}!</h2>
        <p className="text-slate-500 text-sm">Here's what's happening today.</p>
      </div>
      <div className="grid grid-cols-2 lg:grid-cols-3 gap-4">
        <StatCard label="Today's Classes" value="4"  icon={CalendarCheck} color="blue" />
        <StatCard label="Students"        value="42" icon={GraduationCap} color="green" />
        <StatCard label="Pending Homework" value="3" icon={Activity}      color="amber" />
      </div>
      <div className="grid lg:grid-cols-2 gap-4">
        <div className="card p-5">
          <h3 className="font-display font-600 text-slate-800 text-sm mb-3">Quick Actions</h3>
          <div className="space-y-2">
            {[
              { label: 'Mark Attendance',   href: '/attendance' },
              { label: 'View My Students',  href: '/students' },
              { label: 'Notifications',     href: '/notifications' },
              { label: 'Apply Leave',       href: '/leaves' },
            ].map(q => (
              <a key={q.label} href={q.href}
                className="flex items-center justify-between px-3 py-2.5 rounded-xl text-sm font-medium text-slate-700 bg-slate-50 hover:bg-slate-100 transition-colors">
                {q.label} <span>→</span>
              </a>
            ))}
          </div>
        </div>
        <div className="card p-5">
          <h3 className="font-display font-600 text-slate-800 text-sm mb-3">Today's Schedule</h3>
          <div className="space-y-2">
            {[
              ['9:00 AM',  'Mathematics', 'Class 10A', 'done'],
              ['11:00 AM', 'Mathematics', 'Class 9B',  'upcoming'],
              ['2:00 PM',  'Mathematics', 'Class 8A',  'upcoming'],
            ].map(([time, sub, cls, status]) => (
              <div key={time} className="flex items-center gap-3 p-2.5 rounded-xl bg-slate-50">
                <div className="text-xs text-slate-400 w-16 flex-shrink-0 font-mono">{time}</div>
                <div className="flex-1 min-w-0">
                  <div className="text-sm font-medium text-slate-800 truncate">{sub}</div>
                  <div className="text-xs text-slate-400">{cls}</div>
                </div>
                <span className={status === 'done' ? 'badge-green' : 'badge-blue'}>{status}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

// ── Student Dashboard ──────────────────────────────────────────────────────

function StudentDashboard() {
  const { user } = useAuth()
  return (
    <div className="space-y-6 animate-fade-in">
      <div className="card p-6 bg-gradient-to-r from-primary-600 to-primary-700 text-white">
        <h2 className="font-display font-600 text-xl mb-1">Hello, {user?.fullName?.split(' ')[0]}! 👋</h2>
        <p className="text-primary-200 text-sm">Class 10A · Roll No. 1</p>
      </div>
      <div className="grid grid-cols-2 lg:grid-cols-3 gap-4">
        <StatCard label="Attendance" value="91%" subUp={true}  icon={CalendarCheck} color="green" />
        <StatCard label="Fee Status" value="Paid"               icon={CreditCard}    color="blue" />
        <StatCard label="Homework"   value="3 due"              icon={Activity}      color="amber" />
      </div>
      <div className="grid lg:grid-cols-2 gap-4">
        <div className="card p-5">
          <h3 className="font-display font-600 text-slate-800 text-sm mb-3">Quick Links</h3>
          <div className="space-y-2">
            {[
              { label: 'My Attendance', href: '/attendance' },
              { label: 'Fee Details',   href: '/fees' },
              { label: 'Notifications', href: '/notifications' },
              { label: 'My Profile',    href: '/profile' },
            ].map(q => (
              <a key={q.label} href={q.href}
                className="flex items-center justify-between px-3 py-2.5 rounded-xl text-sm font-medium text-slate-700 bg-slate-50 hover:bg-slate-100 transition-colors">
                {q.label} <span>→</span>
              </a>
            ))}
          </div>
        </div>
        <div className="card p-5">
          <h3 className="font-display font-600 text-slate-800 text-sm mb-3">Today's Classes</h3>
          <div className="space-y-2">
            {[
              ['Mathematics', 'Mr. Sharma', '9:00 AM'],
              ['English',     'Mrs. Kumar', '10:00 AM'],
              ['Science',     'Mrs. Patel', '11:00 AM'],
              ['Hindi',       'Mr. Gupta',  '2:00 PM'],
            ].map(([sub, teacher, time]) => (
              <div key={sub} className="flex items-center gap-3 p-2.5 rounded-xl bg-slate-50">
                <div className="text-xs font-mono text-slate-400 w-16 flex-shrink-0">{time}</div>
                <div><div className="text-sm font-medium text-slate-800">{sub}</div><div className="text-xs text-slate-400">{teacher}</div></div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

// ── Parent Dashboard ───────────────────────────────────────────────────────

function ParentDashboard() {
  const { data, isLoading } = useQuery({
    queryKey: ['dashboard-parent'],
    queryFn: () => dashboardApi.parent().then(r => r.data.data),
  })
  if (isLoading) return <PageLoader />
  return (
    <div className="space-y-6 animate-fade-in">
      <div className="card p-6">
        <h2 className="font-display font-600 text-slate-900 text-lg mb-1">Parent Dashboard</h2>
        <p className="text-slate-500 text-sm">Monitor your child's progress</p>
      </div>
      <div className="grid grid-cols-2 lg:grid-cols-3 gap-4">
        <StatCard label="Pending Fees"    value={data?.pendingFeeCount ?? '—'}                   icon={CreditCard}    color="amber" />
        <StatCard label="Pending Amount"  value={`₹${(data?.pendingFeeAmount ?? 0).toLocaleString('en-IN')}`} icon={AlertTriangle} color="red" />
        <StatCard label="Fee Records"     value={data?.totalFeeRecords ?? '—'}                    icon={TrendingUp}    color="blue" />
      </div>
      <div className="grid lg:grid-cols-2 gap-4">
        <div className="card p-5">
          <h3 className="font-display font-600 text-slate-800 text-sm mb-3">Quick Actions</h3>
          <div className="space-y-2">
            {[
              { label: "Child's Attendance", href: '/attendance' },
              { label: 'Pay Fees',           href: '/fees' },
              { label: 'Notifications',      href: '/notifications' },
            ].map(q => (
              <a key={q.label} href={q.href}
                className="flex items-center justify-between px-3 py-2.5 rounded-xl text-sm font-medium text-slate-700 bg-slate-50 hover:bg-slate-100 transition-colors">
                {q.label} <span>→</span>
              </a>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

// ── Main export ────────────────────────────────────────────────────────────

export default function DashboardPage() {
  const { isAdmin, isTrust, isTeacher, isStudent, isParent } = useAuth()
  if (isAdmin() || isTrust())   return <AdminDashboard />
  if (isTeacher())              return <TeacherDashboard />
  if (isStudent())              return <StudentDashboard />
  if (isParent())               return <ParentDashboard />
  return <AdminDashboard />
}
