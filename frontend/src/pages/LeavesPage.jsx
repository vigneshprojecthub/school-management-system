import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { leavesApi } from '../services/api'
import { PageLoader, Modal, FormField, StatusBadge, Empty } from '../components/ui'
import { Plus, CheckCircle2, XCircle } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'

const LEAVE_TYPES = ['SICK','CASUAL','EARNED','MATERNITY']

function ApplyLeaveModal({ open, onClose }) {
  const qc = useQueryClient()
  const [form, setForm] = useState({ leaveType: 'CASUAL', fromDate: '', toDate: '', reason: '' })
  const set = k => e => setForm(f => ({ ...f, [k]: e.target.value }))

  const mutation = useMutation({
    mutationFn: () => leavesApi.apply({ leaveType: form.leaveType, fromDate: form.fromDate, toDate: form.toDate, reason: form.reason }),
    onSuccess:  () => { toast.success('Leave application submitted'); qc.invalidateQueries(['my-leaves']); onClose() },
    onError:    () => toast.error('Failed to apply for leave'),
  })

  return (
    <Modal open={open} onClose={onClose} title="Apply for Leave" size="sm">
      <div className="space-y-4">
        <FormField label="Leave Type">
          <select className="select" value={form.leaveType} onChange={set('leaveType')}>
            {LEAVE_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
          </select>
        </FormField>
        <div className="grid grid-cols-2 gap-4">
          <FormField label="From Date *">
            <input className="input" type="date" value={form.fromDate} onChange={set('fromDate')} />
          </FormField>
          <FormField label="To Date *">
            <input className="input" type="date" value={form.toDate} onChange={set('toDate')} />
          </FormField>
        </div>
        <FormField label="Reason">
          <textarea className="input resize-none" rows={3} value={form.reason} onChange={set('reason')} placeholder="Reason for leave..." />
        </FormField>
        <div className="flex gap-3">
          <button onClick={onClose} className="btn-secondary flex-1 justify-center">Cancel</button>
          <button onClick={() => mutation.mutate()}
            disabled={mutation.isPending || !form.fromDate || !form.toDate}
            className="btn-primary flex-1 justify-center">
            {mutation.isPending ? 'Applying...' : 'Apply'}
          </button>
        </div>
      </div>
    </Modal>
  )
}

export default function LeavesPage() {
  const [showModal, setShowModal] = useState(false)
  const [activeTab, setActiveTab] = useState('my')
  const { isAdmin } = useAuth()
  const qc = useQueryClient()

  const { data: myLeaves,      isLoading: loadingMy }      = useQuery({
    queryKey: ['my-leaves'],
    queryFn:  () => leavesApi.my().then(r => r.data.data),
  })
  const { data: pendingLeaves, isLoading: loadingPending } = useQuery({
    queryKey: ['pending-leaves'],
    queryFn:  () => leavesApi.pending().then(r => r.data.data),
    enabled:  isAdmin(),
  })
  const { data: balance } = useQuery({
    queryKey: ['leave-balance'],
    queryFn:  () => leavesApi.balance().then(r => r.data.data),
  })

  const approveMutation = useMutation({
    mutationFn: id => leavesApi.approve(id),
    onSuccess:  () => { toast.success('Leave approved'); qc.invalidateQueries(['pending-leaves']) },
    onError:    () => toast.error('Failed to approve'),
  })
  const rejectMutation = useMutation({
    mutationFn: id => leavesApi.reject(id),
    onSuccess:  () => { toast.success('Leave rejected'); qc.invalidateQueries(['pending-leaves']) },
    onError:    () => toast.error('Failed to reject'),
  })

  const leaveList = Array.isArray(activeTab === 'my' ? myLeaves : pendingLeaves)
    ? (activeTab === 'my' ? myLeaves : pendingLeaves)
    : []

  return (
    <div className="space-y-4 animate-slide-up">
      <div className="page-header">
        <h2 className="page-title">Leave Management</h2>
        <button onClick={() => setShowModal(true)} className="btn-primary">
          <Plus className="w-4 h-4" /> Apply Leave
        </button>
      </div>

      {/* Balance cards */}
      {balance && (
        <div className="grid grid-cols-3 gap-4">
          {[
            { label: 'Casual Leave',  val: balance.casual,   color: 'bg-blue-50  text-blue-700' },
            { label: 'Sick Leave',    val: balance.sick,     color: 'bg-green-50 text-green-700' },
            { label: 'Earned Leave',  val: balance.earned,   color: 'bg-purple-50 text-purple-700' },
          ].map(b => (
            <div key={b.label} className={`rounded-2xl p-4 ${b.color} card`}>
              <div className="text-3xl font-display font-600">{b.val ?? '—'}</div>
              <div className="text-xs opacity-70 mt-1">{b.label} remaining</div>
            </div>
          ))}
        </div>
      )}

      {/* Tabs */}
      {isAdmin() && (
        <div className="flex gap-1 p-1 bg-slate-100 rounded-xl w-fit">
          {[['my','My Leaves'],['pending','Pending Approvals']].map(([id, label]) => (
            <button key={id} onClick={() => setActiveTab(id)}
              className={`px-4 py-1.5 rounded-lg text-xs font-medium transition-all ${
                activeTab === id ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-700'}`}>
              {label}
              {id === 'pending' && pendingLeaves?.length > 0 && (
                <span className="ml-1.5 bg-amber-500 text-white text-[10px] font-600 rounded-full px-1.5 py-0.5">
                  {pendingLeaves.length}
                </span>
              )}
            </button>
          ))}
        </div>
      )}

      <div className="card">
        {(activeTab === 'my' ? loadingMy : loadingPending) ? <PageLoader /> :
          !leaveList.length
            ? <div className="p-12"><Empty message="No leave records found" /></div>
            : <div className="divide-y divide-slate-50">
                {leaveList.map(l => (
                  <div key={l.id} className="flex items-center justify-between px-5 py-4">
                    <div className="flex items-start gap-3">
                      <div className="w-9 h-9 rounded-xl bg-slate-100 flex items-center justify-center flex-shrink-0">
                        <span className="text-xs font-600 text-slate-600">{l.days}d</span>
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-medium text-slate-800">{l.leaveType} Leave</span>
                          <StatusBadge status={l.status} />
                        </div>
                        <div className="text-xs text-slate-400 mt-0.5">
                          {l.fromDate} → {l.toDate}
                          {l.reason && <span className="ml-2">· {l.reason}</span>}
                        </div>
                        {activeTab === 'pending' && l.user && (
                          <div className="text-xs text-primary-600 mt-0.5">{l.user.fullName}</div>
                        )}
                      </div>
                    </div>
                    {activeTab === 'pending' && l.status === 'PENDING' && (
                      <div className="flex gap-2">
                        <button onClick={() => approveMutation.mutate(l.id)}
                          className="inline-flex items-center gap-1 text-xs text-green-600 hover:text-green-800 font-medium bg-green-50 px-3 py-1.5 rounded-lg">
                          <CheckCircle2 className="w-3.5 h-3.5" /> Approve
                        </button>
                        <button onClick={() => rejectMutation.mutate(l.id)}
                          className="inline-flex items-center gap-1 text-xs text-red-600 hover:text-red-800 font-medium bg-red-50 px-3 py-1.5 rounded-lg">
                          <XCircle className="w-3.5 h-3.5" /> Reject
                        </button>
                      </div>
                    )}
                  </div>
                ))}
              </div>
        }
      </div>

      <ApplyLeaveModal open={showModal} onClose={() => setShowModal(false)} />
    </div>
  )
}
