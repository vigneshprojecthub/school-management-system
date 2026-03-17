import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { admissionsApi } from '../services/api'
import { Table, StatusBadge, PageLoader, Modal, FormField, Pagination, Empty } from '../components/ui'
import { Plus, Eye, CheckCircle2, XCircle, ClipboardCheck } from 'lucide-react'
import toast from 'react-hot-toast'

const STATUS_TABS = [null, 'INQUIRY', 'APPLIED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED']

function NewAdmissionModal({ open, onClose }) {
  const qc = useQueryClient()
  const [form, setForm] = useState({
    applicantName:'', classApplyingFor:'', parentName:'',
    parentPhone:'', parentEmail:'', address:'', previousSchool:'',
  })
  const set = k => e => setForm(f => ({ ...f, [k]: e.target.value }))
  const mutation = useMutation({
    mutationFn: () => admissionsApi.create(form),
    onSuccess: () => { toast.success('Admission inquiry created'); qc.invalidateQueries(['admissions']); onClose() },
    onError: () => toast.error('Failed to create admission'),
  })
  return (
    <Modal open={open} onClose={onClose} title="New Admission Inquiry">
      <div className="space-y-4">
        <div className="grid grid-cols-2 gap-4">
          <div className="col-span-2"><FormField label="Applicant Name *"><input className="input" value={form.applicantName} onChange={set('applicantName')} placeholder="Full name" /></FormField></div>
          <FormField label="Class Applying *"><input className="input" value={form.classApplyingFor} onChange={set('classApplyingFor')} placeholder="e.g. 10" /></FormField>
          <FormField label="Previous School"><input className="input" value={form.previousSchool} onChange={set('previousSchool')} /></FormField>
          <FormField label="Parent Name *"><input className="input" value={form.parentName} onChange={set('parentName')} /></FormField>
          <FormField label="Phone *"><input className="input" value={form.parentPhone} onChange={set('parentPhone')} placeholder="10-digit" /></FormField>
          <div className="col-span-2"><FormField label="Email"><input className="input" type="email" value={form.parentEmail} onChange={set('parentEmail')} /></FormField></div>
          <div className="col-span-2"><FormField label="Address"><textarea className="input resize-none" rows={2} value={form.address} onChange={set('address')} /></FormField></div>
        </div>
        <div className="flex gap-3">
          <button onClick={onClose} className="btn-secondary flex-1 justify-center">Cancel</button>
          <button onClick={() => mutation.mutate()} disabled={mutation.isPending || !form.applicantName || !form.parentName || !form.parentPhone} className="btn-primary flex-1 justify-center">
            {mutation.isPending ? 'Submitting...' : 'Submit'}
          </button>
        </div>
      </div>
    </Modal>
  )
}

function AdmissionDetailModal({ admission, onClose }) {
  const qc = useQueryClient()
  const [showApprove, setShowApprove] = useState(false)
  const [classId, setClassId] = useState('')
  const [rollNo, setRollNo] = useState('')
  const [admDate, setAdmDate] = useState(new Date().toISOString().split('T')[0])

  const statusMut = useMutation({
    mutationFn: ({ status, remarks }) => admissionsApi.updateStatus(admission.id, { status, remarks }),
    onSuccess: (_, v) => { toast.success('Status → ' + v.status); qc.invalidateQueries(['admissions']); onClose() },
    onError: () => toast.error('Update failed'),
  })

  const approveMut = useMutation({
    mutationFn: () => admissionsApi.approve(admission.id, {
      admissionId: admission.id,
      classId: parseInt(classId),
      rollNumber: rollNo ? parseInt(rollNo) : undefined,
      admissionDate: admDate,
    }),
    onSuccess: () => { toast.success('Student account created successfully!'); qc.invalidateQueries(['admissions']); qc.invalidateQueries(['students']); onClose() },
    onError: err => toast.error(err?.response?.data?.message || 'Approval failed'),
  })

  if (!admission) return null
  const isOpen = ['INQUIRY','APPLIED','UNDER_REVIEW'].includes(admission.status)

  return (
    <Modal open={!!admission} onClose={onClose} title="Review Admission" size="lg">
      <div className="space-y-5">
        {/* Status bar */}
        <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
          <div><p className="text-xs text-slate-400 mb-1">Status</p><StatusBadge status={admission.status} /></div>
          <div><p className="text-xs text-slate-400 mb-1">Date</p><p className="text-sm font-medium">{admission.inquiryDate}</p></div>
          <div className="ml-auto text-right"><p className="text-xs text-slate-400 mb-1">Admission ID</p><p className="text-sm font-mono text-slate-600">#{admission.id}</p></div>
        </div>

        {/* Applicant */}
        <div>
          <p className="text-xs font-medium text-slate-500 uppercase tracking-wider mb-3">Student Details</p>
          <div className="grid grid-cols-2 gap-3">
            {[['Name', admission.applicantName],['Class', 'Class ' + admission.classApplyingFor],
              ['DOB', admission.dob||'—'],['Gender', admission.gender||'—'],
              ['Previous School', admission.previousSchool||'—'],['Address', admission.address||'—']
            ].map(([l,v]) => (
              <div key={l} className="bg-slate-50 rounded-xl p-3">
                <p className="text-xs text-slate-400 mb-0.5">{l}</p>
                <p className="text-sm font-medium text-slate-800">{v}</p>
              </div>
            ))}
          </div>
        </div>

        {/* Parent */}
        <div>
          <p className="text-xs font-medium text-slate-500 uppercase tracking-wider mb-3">Parent / Guardian</p>
          <div className="grid grid-cols-3 gap-3">
            {[['Name', admission.parentName],['Phone', admission.parentPhone],['Email', admission.parentEmail||'—']].map(([l,v]) => (
              <div key={l} className="bg-slate-50 rounded-xl p-3">
                <p className="text-xs text-slate-400 mb-0.5">{l}</p>
                <p className="text-sm font-medium text-slate-800">{v}</p>
              </div>
            ))}
          </div>
        </div>

        {/* Approve form */}
        {showApprove && (
          <div className="border-2 border-green-200 bg-green-50/40 rounded-xl p-4 space-y-3">
            <p className="text-sm font-medium text-green-800 flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4" /> Approve & Create Student Account
            </p>
            <p className="text-xs text-green-700">This will create a login account for the student and add them to the student register.</p>
            <div className="grid grid-cols-3 gap-3">
              <FormField label="Class ID *">
                <input className="input bg-white" value={classId} onChange={e => setClassId(e.target.value)} placeholder="e.g. 1" />
              </FormField>
              <FormField label="Roll Number">
                <input className="input bg-white" value={rollNo} onChange={e => setRollNo(e.target.value)} placeholder="Optional" />
              </FormField>
              <FormField label="Admission Date *">
                <input className="input bg-white" type="date" value={admDate} onChange={e => setAdmDate(e.target.value)} />
              </FormField>
            </div>
            <div className="flex gap-2">
              <button onClick={() => setShowApprove(false)} className="btn-secondary py-2 text-xs flex-1 justify-center">Back</button>
              <button onClick={() => approveMut.mutate()} disabled={approveMut.isPending || !classId}
                className="flex-1 py-2 text-xs font-medium rounded-xl bg-green-600 text-white hover:bg-green-700 disabled:opacity-50 transition-colors justify-center flex items-center gap-1.5">
                {approveMut.isPending ? 'Creating student...' : '✓ Confirm Approval'}
              </button>
            </div>
          </div>
        )}

        {/* Actions */}
        {!showApprove && isOpen && (
          <div className="flex flex-wrap gap-2 pt-2 border-t border-slate-100">
            {admission.status === 'INQUIRY' && (
              <button onClick={() => statusMut.mutate({ status: 'APPLIED', remarks: 'Application received' })}
                disabled={statusMut.isPending}
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium bg-blue-50 text-blue-700 border border-blue-100 hover:bg-blue-100 transition-colors">
                Mark as Applied
              </button>
            )}
            {(admission.status === 'INQUIRY' || admission.status === 'APPLIED') && (
              <button onClick={() => statusMut.mutate({ status: 'UNDER_REVIEW', remarks: 'Documents under review' })}
                disabled={statusMut.isPending}
                className="inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium bg-purple-50 text-purple-700 border border-purple-100 hover:bg-purple-100 transition-colors">
                <ClipboardCheck className="w-4 h-4" /> Under Review
              </button>
            )}
            <button onClick={() => setShowApprove(true)}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium bg-green-50 text-green-700 border border-green-100 hover:bg-green-100 transition-colors">
              <CheckCircle2 className="w-4 h-4" /> Approve & Create Student
            </button>
            <button onClick={() => { const r = window.prompt('Rejection reason (optional):') ?? ''; statusMut.mutate({ status: 'REJECTED', remarks: r }) }}
              disabled={statusMut.isPending}
              className="inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-medium bg-red-50 text-red-600 border border-red-100 hover:bg-red-100 transition-colors">
              <XCircle className="w-4 h-4" /> Reject
            </button>
          </div>
        )}
        {admission.status === 'APPROVED' && (
          <div className="p-4 bg-green-50 rounded-xl text-sm text-green-800 flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4" /> This admission has been approved. Student account has been created.
          </div>
        )}
      </div>
    </Modal>
  )
}

export default function AdmissionsPage() {
  const [page, setPage]   = useState(0)
  const [status, setStatus] = useState(null)
  const [showNew, setShowNew] = useState(false)
  const [selected, setSelected] = useState(null)

  const { data, isLoading } = useQuery({
    queryKey: ['admissions', page, status],
    queryFn: () => admissionsApi.list({ page, size: 20, ...(status ? { status } : {}) }).then(r => r.data.data),
    keepPreviousData: true,
  })

  const items = data?.content || []
  const totalPages = data?.totalPages || 0

  return (
    <div className="space-y-4 animate-slide-up">
      <div className="page-header">
        <div>
          <h2 className="page-title">Admissions</h2>
          <p className="text-sm text-slate-400">{data?.totalElements || 0} total records</p>
        </div>
        <button onClick={() => setShowNew(true)} className="btn-primary"><Plus className="w-4 h-4" /> New Inquiry</button>
      </div>

      {/* Workflow banner */}
      <div className="card p-4 border-blue-100 bg-blue-50/50">
        <p className="text-xs font-medium text-blue-700 mb-2">How to approve an admission</p>
        <div className="flex items-center gap-2 flex-wrap text-xs">
          {['INQUIRY','→','APPLIED','→','UNDER REVIEW','→','APPROVED'].map((s,i) => (
            s === '→'
              ? <span key={i} className="text-slate-400">→</span>
              : <span key={i} className={`px-2.5 py-1 rounded-full font-medium ${
                  s==='APPROVED' ? 'bg-green-100 text-green-700' :
                  s==='UNDER REVIEW' ? 'bg-purple-100 text-purple-700' :
                  'bg-amber-100 text-amber-700'}`}>{s}</span>
          ))}
          <span className="ml-2 text-blue-600">← Click any row → Review → Approve & Create Student</span>
        </div>
      </div>

      {/* Status tabs */}
      <div className="flex gap-1 p-1 bg-slate-100 rounded-xl w-fit overflow-x-auto no-scrollbar">
        {STATUS_TABS.map(s => (
          <button key={s||'all'} onClick={() => { setStatus(s); setPage(0) }}
            className={`px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap transition-all ${
              status===s ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-700'}`}>
            {s || 'All'}
          </button>
        ))}
      </div>

      <div className="card">
        <Table headers={['Date','Applicant','Class','Parent','Phone','Status','Action']} loading={isLoading}>
          {items.length === 0 && !isLoading
            ? <tr><td colSpan={7}><Empty message="No admissions found" /></td></tr>
            : items.map(a => (
              <tr key={a.id} className="cursor-pointer" onClick={() => setSelected(a)}>
                <td className="text-xs font-mono text-slate-400">{a.inquiryDate}</td>
                <td className="font-medium text-slate-800">{a.applicantName}</td>
                <td>Class {a.classApplyingFor}</td>
                <td className="text-slate-600">{a.parentName}</td>
                <td className="font-mono text-xs">{a.parentPhone}</td>
                <td><StatusBadge status={a.status} /></td>
                <td>
                  <button className="inline-flex items-center gap-1 text-xs text-primary-600 hover:text-primary-800 font-medium">
                    <Eye className="w-3.5 h-3.5" /> Review
                  </button>
                </td>
              </tr>
            ))
          }
        </Table>
        <div className="p-4 border-t border-slate-50">
          <Pagination page={page} totalPages={totalPages} onChange={setPage} />
        </div>
      </div>

      <NewAdmissionModal open={showNew} onClose={() => setShowNew(false)} />
      <AdmissionDetailModal admission={selected} onClose={() => setSelected(null)} />
    </div>
  )
}
