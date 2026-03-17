import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { attendanceApi } from '../services/api'
import { StatCard, PageLoader, Alert, Empty } from '../components/ui'
import { CalendarCheck, AlertTriangle, Users, CheckCircle2 } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'
import { format } from 'date-fns'

const STATUS_OPTIONS = ['PRESENT','ABSENT','LATE','HALF_DAY']
const STATUS_COLORS  = {
  PRESENT:  'bg-green-500',
  ABSENT:   'bg-red-500',
  LATE:     'bg-amber-500',
  HALF_DAY: 'bg-purple-500',
}

function BulkMarkPanel() {
  const qc = useQueryClient()
  const [classId,  setClassId]  = useState('')
  const [date,     setDate]     = useState(format(new Date(), 'yyyy-MM-dd'))
  const [entries,  setEntries]  = useState([])
  const [fetched,  setFetched]  = useState(false)

  const { data: todayData, refetch, isFetching } = useQuery({
    queryKey: ['class-attendance', classId, date],
    queryFn:  () => attendanceApi.classToday(classId).then(r => r.data.data),
    enabled: false,
  })

  const fetchClass = async () => {
    if (!classId) return toast.error('Enter a class ID')
    const res = await attendanceApi.classToday(classId).catch(() => null)
    // Build entry list — for demo, create 5 placeholder students
    const existing = res?.data?.data || []
    const placeholders = Array.from({ length: 5 }, (_, i) => ({
      studentId: i + 1,
      name: `Student ${i + 1}`,
      status: existing.find(e => e.student?.id === i + 1)?.status || 'PRESENT',
    }))
    setEntries(placeholders)
    setFetched(true)
  }

  const setStatus = (idx, status) => {
    setEntries(prev => prev.map((e, i) => i === idx ? { ...e, status } : e))
  }

  const mutation = useMutation({
    mutationFn: () => attendanceApi.bulkMark({
      classId: parseInt(classId),
      date,
      entries: entries.map(e => ({ studentId: e.studentId, status: e.status })),
    }),
    onSuccess: () => {
      toast.success('Attendance marked successfully')
      setFetched(false)
      setEntries([])
    },
    onError: () => toast.error('Failed to mark attendance'),
  })

  return (
    <div className="card p-5 space-y-4">
      <h3 className="font-display font-600 text-slate-800">Mark Attendance</h3>
      <div className="flex items-end gap-3">
        <div className="flex-1">
          <label className="label">Class ID</label>
          <input className="input" value={classId} onChange={e => setClassId(e.target.value)} placeholder="Enter class ID (e.g. 1)" />
        </div>
        <div className="flex-1">
          <label className="label">Date</label>
          <input className="input" type="date" value={date} onChange={e => setDate(e.target.value)} />
        </div>
        <button onClick={fetchClass} disabled={isFetching} className="btn-secondary">
          {isFetching ? 'Loading...' : 'Load Class'}
        </button>
      </div>

      {fetched && entries.length > 0 && (
        <>
          <div className="space-y-2">
            {entries.map((entry, idx) => (
              <div key={idx} className="flex items-center justify-between p-3 bg-slate-50 rounded-xl">
                <div className="flex items-center gap-2.5">
                  <div className="w-7 h-7 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center text-xs font-600">
                    S{entry.studentId}
                  </div>
                  <span className="text-sm font-medium text-slate-800">{entry.name}</span>
                </div>
                <div className="flex gap-1">
                  {STATUS_OPTIONS.map(s => (
                    <button key={s} onClick={() => setStatus(idx, s)}
                      className={`px-2.5 py-1 rounded-lg text-xs font-medium transition-all border ${
                        entry.status === s
                          ? s === 'PRESENT' ? 'bg-green-100 text-green-700 border-green-200'
                          : s === 'ABSENT'  ? 'bg-red-100 text-red-700 border-red-200'
                          : s === 'LATE'    ? 'bg-amber-100 text-amber-700 border-amber-200'
                          : 'bg-purple-100 text-purple-700 border-purple-200'
                          : 'bg-white text-slate-400 border-slate-200 hover:border-slate-300'
                      }`}>
                      {s === 'HALF_DAY' ? 'H/D' : s.slice(0, 1)}
                    </button>
                  ))}
                </div>
              </div>
            ))}
          </div>
          <div className="flex items-center justify-between pt-2 border-t border-slate-100">
            <div className="flex gap-4 text-xs text-slate-500">
              {STATUS_OPTIONS.map(s => (
                <span key={s} className="flex items-center gap-1">
                  <div className={`w-2 h-2 rounded-full ${STATUS_COLORS[s]}`} />
                  {entries.filter(e => e.status === s).length} {s.toLowerCase()}
                </span>
              ))}
            </div>
            <button onClick={() => mutation.mutate()} disabled={mutation.isPending} className="btn-primary">
              {mutation.isPending ? 'Submitting...' : 'Submit Attendance'}
            </button>
          </div>
        </>
      )}
    </div>
  )
}

function StudentSummaryPanel() {
  const { isStudent, isParent, user } = useAuth()
  const [studentId, setStudentId] = useState('')
  const [month,     setMonth]     = useState(new Date().getMonth() + 1)
  const [year,      setYear]      = useState(new Date().getFullYear())
  const [queried,   setQueried]   = useState(false)

  const { data, isLoading, refetch } = useQuery({
    queryKey: ['student-attendance-summary', studentId, month, year],
    queryFn:  () => attendanceApi.studentSummary(studentId, { month, year }).then(r => r.data.data),
    enabled: false,
  })

  const search = () => {
    if (!studentId) return toast.error('Enter student ID')
    setQueried(true)
    refetch()
  }

  return (
    <div className="card p-5 space-y-4">
      <h3 className="font-display font-600 text-slate-800">Attendance Summary</h3>
      <div className="flex items-end gap-3">
        <div className="flex-1">
          <label className="label">Student ID</label>
          <input className="input" value={studentId} onChange={e => setStudentId(e.target.value)} placeholder="Student ID" />
        </div>
        <div>
          <label className="label">Month</label>
          <select className="select w-28" value={month} onChange={e => setMonth(Number(e.target.value))}>
            {['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'].map((m, i) => (
              <option key={m} value={i + 1}>{m}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="label">Year</label>
          <input className="input w-24" type="number" value={year} onChange={e => setYear(Number(e.target.value))} />
        </div>
        <button onClick={search} className="btn-secondary">View</button>
      </div>

      {queried && isLoading && <PageLoader />}
      {queried && data && !isLoading && (
        <div className="space-y-4">
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
            {[
              { label: 'Total Days', value: data.totalDays,  color: 'bg-slate-50  text-slate-700' },
              { label: 'Present',    value: data.present,    color: 'bg-green-50  text-green-700' },
              { label: 'Absent',     value: data.absent,     color: 'bg-red-50    text-red-700' },
              { label: 'Late',       value: data.late,       color: 'bg-amber-50  text-amber-700' },
            ].map(s => (
              <div key={s.label} className={`rounded-xl p-4 ${s.color}`}>
                <div className="text-2xl font-display font-600">{s.value ?? 0}</div>
                <div className="text-xs opacity-70 mt-0.5">{s.label}</div>
              </div>
            ))}
          </div>
          <div className="flex items-center gap-3 p-4 bg-primary-50 rounded-xl">
            <div className="text-3xl font-display font-600 text-primary-700">{data.percentage?.toFixed(1)}%</div>
            <div>
              <div className="text-sm font-medium text-primary-900">Attendance Percentage</div>
              <div className="text-xs text-primary-600">{data.month}/{data.year}</div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

function AbsenteesToday() {
  const { data, isLoading } = useQuery({
    queryKey: ['absentees-today'],
    queryFn:  () => attendanceApi.absenteesToday().then(r => r.data.data),
  })

  if (isLoading) return <PageLoader />

  return (
    <div className="card p-5">
      <div className="flex items-center justify-between mb-4">
        <h3 className="font-display font-600 text-slate-800">Absentees Today</h3>
        <span className="badge-red">{data?.absentCount || 0} absent</span>
      </div>
      {(!data?.records || data.records.length === 0)
        ? <Empty message="No absences recorded today" icon={CheckCircle2} />
        : <div className="space-y-2">
            {data.records.slice(0, 10).map((r, i) => (
              <div key={i} className="flex items-center gap-3 p-2.5 bg-red-50 rounded-xl">
                <div className="w-7 h-7 rounded-full bg-red-100 text-red-600 flex items-center justify-center text-xs font-600 flex-shrink-0">
                  {r.student?.user?.fullName?.charAt(0) || '?'}
                </div>
                <div className="flex-1 min-w-0">
                  <div className="text-sm font-medium text-slate-800 truncate">{r.student?.user?.fullName || 'Unknown'}</div>
                  <div className="text-xs text-slate-400">{r.student?.classEntity?.name}{r.student?.classEntity?.section}</div>
                </div>
                <span className="badge-red text-xs">Absent</span>
              </div>
            ))}
          </div>
      }
    </div>
  )
}

export default function AttendancePage() {
  const { isAdmin, isTrust, isTeacher } = useAuth()
  const canMark = isAdmin() || isTeacher()

  return (
    <div className="space-y-6 animate-slide-up">
      <div className="page-header">
        <h2 className="page-title">Attendance</h2>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        {canMark && <BulkMarkPanel />}
        <StudentSummaryPanel />
      </div>

      {(isAdmin() || isTrust()) && <AbsenteesToday />}
    </div>
  )
}
