import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { feesApi, paymentsApi } from '../services/api'
import { StatCard, Table, StatusBadge, PageLoader, Modal, FormField, Empty } from '../components/ui'
import { CreditCard, DollarSign, AlertTriangle, CheckCircle2 } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'

function FeeStructuresPanel() {
  const { data, isLoading } = useQuery({
    queryKey: ['fee-structures'],
    queryFn:  () => feesApi.structures().then(r => r.data.data),
  })

  if (isLoading) return <PageLoader />

  return (
    <div className="card p-5">
      <h3 className="font-display font-600 text-slate-800 mb-4">Fee Structures</h3>
      {!data?.length
        ? <Empty message="No fee structures created yet" />
        : <div className="space-y-3">
            {data.map(s => (
              <div key={s.id} className="p-4 bg-slate-50 rounded-xl">
                <div className="flex items-center justify-between mb-2">
                  <span className="font-medium text-slate-800 text-sm">{s.name}</span>
                  <span className="badge-blue">{s.frequency}</span>
                </div>
                <div className="flex gap-2 flex-wrap">
                  {s.components?.map(c => (
                    <span key={c.id} className="text-xs bg-white border border-slate-200 px-2 py-0.5 rounded-lg text-slate-600">
                      {c.componentName}: ₹{c.amount?.toLocaleString('en-IN')}
                    </span>
                  ))}
                </div>
              </div>
            ))}
          </div>
      }
    </div>
  )
}

function StudentFeesPanel() {
  const [studentId, setStudentId] = useState('')
  const [searched,  setSearched]  = useState(false)
  const [cashModal, setCashModal] = useState(null)
  const qc = useQueryClient()

  const { data, isLoading, refetch } = useQuery({
    queryKey: ['student-fees', studentId],
    queryFn:  () => feesApi.studentFees(studentId).then(r => r.data.data),
    enabled:  false,
  })

  const search = () => {
    if (!studentId) return toast.error('Enter student ID')
    setSearched(true)
    refetch()
  }

  const waiverMutation = useMutation({
    mutationFn: id => feesApi.waive(id),
    onSuccess:  () => { toast.success('Fee waived'); refetch() },
    onError:    () => toast.error('Failed to waive fee'),
  })

  const cashMutation = useMutation({
    mutationFn: ({ id, amount }) => feesApi.cashPayment(id, { amount }),
    onSuccess:  () => { toast.success('Cash payment recorded'); setCashModal(null); refetch() },
    onError:    () => toast.error('Failed to record payment'),
  })

  const fees = Array.isArray(data) ? data : []

  const totalBilled   = fees.reduce((s, f) => s + (f.netAmount || 0), 0)
  const totalPaid     = fees.filter(f => f.status === 'PAID').reduce((s, f) => s + (f.netAmount || 0), 0)
  const totalPending  = totalBilled - totalPaid

  return (
    <div className="space-y-4">
      <div className="card p-5">
        <h3 className="font-display font-600 text-slate-800 mb-3">Student Fee Lookup</h3>
        <div className="flex gap-3">
          <input className="input flex-1" value={studentId} onChange={e => setStudentId(e.target.value)}
            placeholder="Enter Student ID" onKeyDown={e => e.key === 'Enter' && search()} />
          <button onClick={search} className="btn-primary">Search</button>
        </div>
      </div>

      {searched && isLoading && <PageLoader />}

      {searched && !isLoading && fees.length > 0 && (
        <>
          <div className="grid grid-cols-3 gap-4">
            <StatCard label="Total Billed"  value={`₹${totalBilled.toLocaleString('en-IN')}`}  icon={DollarSign}   color="blue" />
            <StatCard label="Total Paid"    value={`₹${totalPaid.toLocaleString('en-IN')}`}    icon={CheckCircle2} color="green" />
            <StatCard label="Pending"       value={`₹${totalPending.toLocaleString('en-IN')}`} icon={AlertTriangle} color="amber" />
          </div>

          <div className="card overflow-hidden">
            <table className="table">
              <thead><tr>
                <th>Period</th><th>Total</th><th>Discount</th><th>Late Fee</th><th>Net</th><th>Due Date</th><th>Status</th><th>Actions</th>
              </tr></thead>
              <tbody>
                {fees.map(f => (
                  <tr key={f.id}>
                    <td className="font-mono text-xs">{f.month ? `${f.month}/${f.year}` : f.year}</td>
                    <td>₹{(f.totalAmount || 0).toLocaleString('en-IN')}</td>
                    <td className="text-green-600">{f.discount > 0 ? `-₹${f.discount}` : '—'}</td>
                    <td className="text-red-500">{f.lateFee > 0 ? `+₹${f.lateFee}` : '—'}</td>
                    <td className="font-medium">₹{(f.netAmount || 0).toLocaleString('en-IN')}</td>
                    <td className="text-xs font-mono">{f.dueDate}</td>
                    <td><StatusBadge status={f.status} /></td>
                    <td>
                      {f.status !== 'PAID' && f.status !== 'WAIVED' && (
                        <div className="flex gap-2">
                          <button onClick={() => setCashModal(f)}
                            className="text-xs text-primary-600 hover:text-primary-800 font-medium">Cash</button>
                          <button onClick={() => waiverMutation.mutate(f.id)}
                            className="text-xs text-slate-500 hover:text-slate-700">Waive</button>
                        </div>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {searched && !isLoading && fees.length === 0 && (
        <div className="card p-8"><Empty message="No fees found for this student" /></div>
      )}

      {/* Cash payment modal */}
      <Modal open={!!cashModal} onClose={() => setCashModal(null)} title="Record Cash Payment" size="sm">
        {cashModal && (
          <div className="space-y-4">
            <div className="p-3 bg-slate-50 rounded-xl text-sm">
              <div className="text-slate-500">Net Amount Due</div>
              <div className="text-xl font-display font-600 text-slate-900">₹{cashModal.netAmount?.toLocaleString('en-IN')}</div>
            </div>
            <FormField label="Amount to collect">
              <input className="input" type="number" defaultValue={cashModal.netAmount} id="cashAmt" />
            </FormField>
            <div className="flex gap-3">
              <button onClick={() => setCashModal(null)} className="btn-secondary flex-1 justify-center">Cancel</button>
              <button onClick={() => {
                const amt = parseFloat(document.getElementById('cashAmt').value)
                cashMutation.mutate({ id: cashModal.id, amount: amt })
              }} disabled={cashMutation.isPending} className="btn-primary flex-1 justify-center">
                {cashMutation.isPending ? 'Recording...' : 'Confirm Payment'}
              </button>
            </div>
          </div>
        )}
      </Modal>
    </div>
  )
}

function GenerateFeesPanel() {
  const [classId, setClassId] = useState('')
  const [month,   setMonth]   = useState(new Date().getMonth() + 1)
  const [year,    setYear]    = useState(new Date().getFullYear())

  const mutation = useMutation({
    mutationFn: () => feesApi.generate(classId, { month, year }),
    onSuccess:  res => toast.success(`Generated fees for ${res.data.data?.generated || 0} students`),
    onError:    () => toast.error('Failed to generate fees'),
  })

  return (
    <div className="card p-5">
      <h3 className="font-display font-600 text-slate-800 mb-4">Generate Fees</h3>
      <div className="grid grid-cols-3 gap-3 mb-4">
        <FormField label="Class ID">
          <input className="input" value={classId} onChange={e => setClassId(e.target.value)} placeholder="Class ID" />
        </FormField>
        <FormField label="Month">
          <select className="select" value={month} onChange={e => setMonth(Number(e.target.value))}>
            {['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'].map((m, i) => (
              <option key={m} value={i + 1}>{m}</option>
            ))}
          </select>
        </FormField>
        <FormField label="Year">
          <input className="input" type="number" value={year} onChange={e => setYear(Number(e.target.value))} />
        </FormField>
      </div>
      <button onClick={() => mutation.mutate()} disabled={mutation.isPending || !classId} className="btn-primary w-full justify-center">
        {mutation.isPending ? 'Generating...' : 'Generate Monthly Fees'}
      </button>
    </div>
  )
}

export default function FeesPage() {
  const { isAdmin, isTrust, isStudent, isParent } = useAuth()
  const canManage = isAdmin() || isTrust()

  return (
    <div className="space-y-6 animate-slide-up">
      <div className="page-header">
        <h2 className="page-title">Fees</h2>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <StudentFeesPanel />
        <div className="space-y-4">
          {canManage && <GenerateFeesPanel />}
          <FeeStructuresPanel />
        </div>
      </div>
    </div>
  )
}
