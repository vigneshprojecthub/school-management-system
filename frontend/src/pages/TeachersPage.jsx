import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { teachersApi } from '../services/api'
import { Table, StatusBadge, PageLoader, Modal, FormField, Pagination, Empty, SearchInput } from '../components/ui'
import { Plus, Eye } from 'lucide-react'
import toast from 'react-hot-toast'

function TeacherDetailModal({ teacher, onClose }) {
  if (!teacher) return null
  return (
    <Modal open={!!teacher} onClose={onClose} title="Teacher Profile">
      <div className="space-y-5">
        <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
          <div className="w-14 h-14 rounded-full bg-green-100 text-green-700 flex items-center justify-center text-lg font-display font-600 flex-shrink-0">
            {teacher.user?.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2)}
          </div>
          <div>
            <h3 className="font-display font-600 text-slate-900 text-base">{teacher.user?.fullName}</h3>
            <p className="text-sm text-slate-500">{teacher.employeeCode} · {teacher.designation || 'Teacher'}</p>
            {teacher.isClassTeacher && <span className="badge-blue mt-1">Class Teacher</span>}
          </div>
        </div>
        <div className="grid grid-cols-2 gap-4">
          {[
            ['Department',    teacher.department || '—'],
            ['Qualification', teacher.qualification || '—'],
            ['Experience',    teacher.experienceYears ? `${teacher.experienceYears} years` : '—'],
            ['Joining Date',  teacher.joiningDate || '—'],
            ['Email',         teacher.user?.email || '—'],
            ['Phone',         teacher.user?.phone || '—'],
          ].map(([l, v]) => (
            <div key={l}>
              <p className="text-xs text-slate-400 mb-0.5">{l}</p>
              <p className="text-sm font-medium text-slate-800">{v}</p>
            </div>
          ))}
        </div>
      </div>
    </Modal>
  )
}

function NewTeacherModal({ open, onClose }) {
  const qc = useQueryClient()
  const [form, setForm] = useState({
    email: '', fullName: '', phone: '', employeeCode: '',
    department: '', designation: '', qualification: '', experienceYears: 0,
    joiningDate: '', isClassTeacher: false, classId: '',
  })
  const set = k => e => setForm(f => ({ ...f, [k]: e.target.value }))

  const mutation = useMutation({
    mutationFn: () => teachersApi.create(form),
    onSuccess: () => {
      toast.success('Teacher created successfully')
      qc.invalidateQueries(['teachers'])
      onClose()
    },
    onError: () => toast.error('Failed to create teacher'),
  })

  return (
    <Modal open={open} onClose={onClose} title="Add New Teacher" size="lg">
      <div className="space-y-4">
        <div className="grid grid-cols-2 gap-4">
          <div className="col-span-2">
            <FormField label="Full Name *">
              <input className="input" value={form.fullName} onChange={set('fullName')} placeholder="Teacher full name" />
            </FormField>
          </div>
          <FormField label="Email *">
            <input className="input" type="email" value={form.email} onChange={set('email')} placeholder="teacher@school.com" />
          </FormField>
          <FormField label="Employee Code *">
            <input className="input" value={form.employeeCode} onChange={set('employeeCode')} placeholder="T001" />
          </FormField>
          <FormField label="Phone">
            <input className="input" value={form.phone} onChange={set('phone')} placeholder="10-digit mobile" />
          </FormField>
          <FormField label="Department">
            <input className="input" value={form.department} onChange={set('department')} placeholder="e.g. Mathematics" />
          </FormField>
          <FormField label="Designation">
            <input className="input" value={form.designation} onChange={set('designation')} placeholder="e.g. Senior Teacher" />
          </FormField>
          <FormField label="Qualification">
            <input className="input" value={form.qualification} onChange={set('qualification')} placeholder="e.g. M.Sc, B.Ed" />
          </FormField>
          <FormField label="Experience (years)">
            <input className="input" type="number" min="0" value={form.experienceYears} onChange={set('experienceYears')} />
          </FormField>
          <FormField label="Joining Date *">
            <input className="input" type="date" value={form.joiningDate} onChange={set('joiningDate')} />
          </FormField>
        </div>
        <div className="flex items-center gap-2">
          <input type="checkbox" id="classTeacher" checked={form.isClassTeacher}
            onChange={e => setForm(f => ({ ...f, isClassTeacher: e.target.checked }))}
            className="rounded border-slate-300" />
          <label htmlFor="classTeacher" className="text-sm text-slate-700">Assign as Class Teacher</label>
        </div>
        <div className="flex gap-3 pt-2">
          <button onClick={onClose} className="btn-secondary flex-1 justify-center">Cancel</button>
          <button onClick={() => mutation.mutate()}
            disabled={mutation.isPending || !form.fullName || !form.email || !form.employeeCode || !form.joiningDate}
            className="btn-primary flex-1 justify-center">
            {mutation.isPending ? 'Creating...' : 'Create Teacher'}
          </button>
        </div>
      </div>
    </Modal>
  )
}

export default function TeachersPage() {
  const [page,     setPage]     = useState(0)
  const [search,   setSearch]   = useState('')
  const [selected, setSelected] = useState(null)
  const [showNew,  setShowNew]  = useState(false)

  const { data, isLoading } = useQuery({
    queryKey: ['teachers', page],
    queryFn:  () => teachersApi.list({ page, size: 15 }).then(r => r.data.data),
    keepPreviousData: true,
  })

  const teachers   = data?.content || []
  const totalPages = data?.totalPages || 0

  const filtered = search
    ? teachers.filter(t => t.user?.fullName?.toLowerCase().includes(search.toLowerCase()))
    : teachers

  return (
    <div className="space-y-4 animate-slide-up">
      <div className="page-header">
        <div>
          <h2 className="page-title">Teachers</h2>
          <p className="text-sm text-slate-400">{data?.totalElements || 0} teachers on staff</p>
        </div>
        <div className="flex items-center gap-3">
          <SearchInput value={search} onChange={setSearch} placeholder="Search teachers..." />
          <button onClick={() => setShowNew(true)} className="btn-primary">
            <Plus className="w-4 h-4" /> Add Teacher
          </button>
        </div>
      </div>

      <div className="card">
        <Table headers={['Code', 'Name', 'Department', 'Designation', 'Experience', 'Class Teacher', 'Action']} loading={isLoading}>
          {filtered.length === 0 && !isLoading
            ? <tr><td colSpan={7}><Empty message="No teachers found" /></td></tr>
            : filtered.map(t => (
            <tr key={t.id}>
              <td className="font-mono text-xs text-slate-400">{t.employeeCode}</td>
              <td>
                <div className="flex items-center gap-2.5">
                  <div className="w-7 h-7 rounded-full bg-green-100 text-green-700 flex items-center justify-center text-xs font-600 flex-shrink-0">
                    {t.user?.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2)}
                  </div>
                  <div>
                    <div className="font-medium text-slate-800 text-sm">{t.user?.fullName}</div>
                    <div className="text-xs text-slate-400">{t.user?.email}</div>
                  </div>
                </div>
              </td>
              <td className="text-slate-600">{t.department || '—'}</td>
              <td className="text-slate-600">{t.designation || '—'}</td>
              <td className="text-slate-600">{t.experienceYears ? `${t.experienceYears} yrs` : '—'}</td>
              <td>{t.isClassTeacher ? <span className="badge-blue">Yes</span> : <span className="text-slate-400 text-xs">No</span>}</td>
              <td>
                <button onClick={() => setSelected(t)}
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

      <TeacherDetailModal teacher={selected} onClose={() => setSelected(null)} />
      <NewTeacherModal open={showNew} onClose={() => setShowNew(false)} />
    </div>
  )
}
