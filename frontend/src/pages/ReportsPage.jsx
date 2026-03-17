import { useState } from 'react'
import { useMutation } from '@tanstack/react-query'
import { reportsApi, downloadBlob } from '../services/api'
import { FileText, Download, Loader2 } from 'lucide-react'
import { FormField } from '../components/ui'
import toast from 'react-hot-toast'

function ReportCard({ title, description, fields, onGenerate, loading }) {
  return (
    <div className="card p-5 space-y-4">
      <div className="flex items-start gap-3">
        <div className="w-10 h-10 rounded-xl bg-primary-50 text-primary-600 flex items-center justify-center flex-shrink-0">
          <FileText className="w-5 h-5" />
        </div>
        <div>
          <h3 className="font-display font-600 text-slate-900 text-sm">{title}</h3>
          <p className="text-xs text-slate-400 mt-0.5">{description}</p>
        </div>
      </div>
      {fields}
      <button onClick={onGenerate} disabled={loading}
        className="btn-primary w-full justify-center">
        {loading
          ? <><Loader2 className="w-4 h-4 animate-spin" /> Generating...</>
          : <><Download className="w-4 h-4" /> Download PDF</>}
      </button>
    </div>
  )
}

export default function ReportsPage() {
  const [studentId, setStudentId] = useState('')
  const [classId,   setClassId]   = useState('')
  const [month,     setMonth]     = useState(new Date().getMonth() + 1)
  const [year,      setYear]      = useState(new Date().getFullYear())

  const MONTHS = ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec']

  const MonthYear = () => (
    <div className="grid grid-cols-2 gap-3">
      <FormField label="Month">
        <select className="select" value={month} onChange={e => setMonth(Number(e.target.value))}>
          {MONTHS.map((m, i) => <option key={m} value={i + 1}>{m}</option>)}
        </select>
      </FormField>
      <FormField label="Year">
        <input className="input" type="number" value={year} onChange={e => setYear(Number(e.target.value))} />
      </FormField>
    </div>
  )

  const studentReport = useMutation({
    mutationFn: () => {
      if (!studentId) throw new Error('Enter student ID')
      return reportsApi.student(studentId)
    },
    onSuccess: res => downloadBlob(res.data, `student-report-${studentId}.pdf`),
    onError:   err => toast.error(err.message || 'Failed to generate report'),
  })

  const attendanceReport = useMutation({
    mutationFn: () => {
      if (!classId) throw new Error('Enter class ID')
      return reportsApi.attendance(classId, { month, year })
    },
    onSuccess: res => downloadBlob(res.data, `attendance-${classId}-${month}-${year}.pdf`),
    onError:   err => toast.error(err.message || 'Failed to generate report'),
  })

  const feeReport = useMutation({
    mutationFn: () => reportsApi.feeCollection({ month, year }),
    onSuccess: res => downloadBlob(res.data, `fee-collection-${month}-${year}.pdf`),
    onError:   () => toast.error('Failed to generate fee report'),
  })

  const salaryReport = useMutation({
    mutationFn: () => reportsApi.salaryRegister({ month, year }),
    onSuccess: res => downloadBlob(res.data, `salary-${month}-${year}.pdf`),
    onError:   () => toast.error('Failed to generate salary report'),
  })

  return (
    <div className="space-y-6 animate-slide-up">
      <div className="page-header">
        <h2 className="page-title">Reports</h2>
        <p className="text-sm text-slate-400">Download PDF reports</p>
      </div>

      <div className="grid md:grid-cols-2 gap-5">
        <ReportCard
          title="Student Academic Report"
          description="Full academic profile with attendance and fee summary"
          loading={studentReport.isPending}
          onGenerate={() => studentReport.mutate()}
          fields={
            <FormField label="Student ID">
              <input className="input" value={studentId} onChange={e => setStudentId(e.target.value)} placeholder="Enter student ID" />
            </FormField>
          }
        />

        <ReportCard
          title="Class Attendance Report"
          description="Monthly attendance sheet for an entire class"
          loading={attendanceReport.isPending}
          onGenerate={() => attendanceReport.mutate()}
          fields={
            <div className="space-y-3">
              <FormField label="Class ID">
                <input className="input" value={classId} onChange={e => setClassId(e.target.value)} placeholder="Enter class ID" />
              </FormField>
              <MonthYear />
            </div>
          }
        />

        <ReportCard
          title="Fee Collection Report"
          description="Monthly fee collection summary with pending defaulters"
          loading={feeReport.isPending}
          onGenerate={() => feeReport.mutate()}
          fields={<MonthYear />}
        />

        <ReportCard
          title="Salary Register"
          description="Complete payroll register for all staff members"
          loading={salaryReport.isPending}
          onGenerate={() => salaryReport.mutate()}
          fields={<MonthYear />}
        />
      </div>
    </div>
  )
}
