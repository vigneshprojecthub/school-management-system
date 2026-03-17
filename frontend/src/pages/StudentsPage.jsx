import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { studentsApi } from '../services/api'
import { Table, StatusBadge, PageLoader, SearchInput, Pagination, Modal, FormField, Empty } from '../components/ui'
import { UserPlus, Eye } from 'lucide-react'
import toast from 'react-hot-toast'

function StudentDetailModal({ student, onClose }) {
  if (!student) return null
  return (
    <Modal open={!!student} onClose={onClose} title="Student Profile" size="lg">
      <div className="space-y-5">
        {/* Header */}
        <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
          <div className="w-14 h-14 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center text-lg font-display font-600 flex-shrink-0">
            {student.user?.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2)}
          </div>
          <div>
            <h3 className="font-display font-600 text-slate-900 text-base">{student.user?.fullName}</h3>
            <p className="text-sm text-slate-500">{student.admissionNumber} · {student.classEntity?.name}{student.classEntity?.section}</p>
            <StatusBadge status={student.status} />
          </div>
        </div>

        {/* Details grid */}
        <div className="grid grid-cols-2 gap-4">
          {[
            ['Date of Birth', student.dateOfBirth],
            ['Gender',        student.gender],
            ['Blood Group',   student.bloodGroup || '—'],
            ['Roll Number',   student.rollNumber || '—'],
            ['Email',         student.user?.email],
            ['Phone',         student.user?.phone || '—'],
            ['City',          student.city || '—'],
            ['Admission Date', student.admissionDate],
          ].map(([label, val]) => (
            <div key={label}>
              <p className="text-xs text-slate-400 mb-0.5">{label}</p>
              <p className="text-sm font-medium text-slate-800">{val}</p>
            </div>
          ))}
        </div>

        {student.address && (
          <div>
            <p className="text-xs text-slate-400 mb-0.5">Address</p>
            <p className="text-sm text-slate-800">{student.address}, {student.city}, {student.state} {student.pincode}</p>
          </div>
        )}
      </div>
    </Modal>
  )
}

export default function StudentsPage() {
  const [page,     setPage]     = useState(0)
  const [search,   setSearch]   = useState('')
  const [selected, setSelected] = useState(null)

  const { data, isLoading } = useQuery({
    queryKey: ['students', page, search],
    queryFn:  () => studentsApi.list({ page, size: 15, name: search || undefined }).then(r => r.data.data),
    keepPreviousData: true,
  })

  const students     = data?.content || []
  const totalPages   = data?.totalPages || 0
  const totalElements = data?.totalElements || 0

  return (
    <div className="space-y-4 animate-slide-up">
      {/* Header */}
      <div className="page-header">
        <div>
          <h2 className="page-title">Students</h2>
          <p className="text-sm text-slate-400">{totalElements} students enrolled</p>
        </div>
        <div className="flex items-center gap-3">
          <SearchInput value={search} onChange={v => { setSearch(v); setPage(0) }} placeholder="Search by name..." />
        </div>
      </div>

      {/* Table */}
      <div className="card">
        <Table
          headers={['Admission No', 'Student', 'Class', 'Email', 'Status', 'Action']}
          loading={isLoading}
        >
          {students.length === 0 && !isLoading ? (
            <tr><td colSpan={6}><Empty message="No students found" /></td></tr>
          ) : students.map(s => (
            <tr key={s.id}>
              <td className="font-mono text-xs text-slate-400">{s.admissionNumber}</td>
              <td>
                <div className="flex items-center gap-2.5">
                  <div className="w-7 h-7 rounded-full bg-primary-100 text-primary-700 flex items-center justify-center text-xs font-600 flex-shrink-0">
                    {s.user?.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2)}
                  </div>
                  <div>
                    <div className="font-medium text-slate-800 text-sm">{s.user?.fullName}</div>
                    <div className="text-xs text-slate-400">{s.user?.phone}</div>
                  </div>
                </div>
              </td>
              <td className="font-medium">{s.classEntity?.name}{s.classEntity?.section}</td>
              <td className="text-slate-500 text-xs">{s.user?.email}</td>
              <td><StatusBadge status={s.status} /></td>
              <td>
                <button onClick={() => setSelected(s)}
                  className="inline-flex items-center gap-1 text-xs text-primary-600 hover:text-primary-800 font-medium">
                  <Eye className="w-3.5 h-3.5" /> View
                </button>
              </td>
            </tr>
          ))}
        </Table>
        <div className="p-4 border-t border-slate-50">
          <Pagination page={page} totalPages={totalPages} onChange={setPage} />
        </div>
      </div>

      <StudentDetailModal student={selected} onClose={() => setSelected(null)} />
    </div>
  )
}
