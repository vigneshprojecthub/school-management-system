import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { accountsApi } from '../services/api'
import { StatCard, PageLoader, Modal, FormField, StatusBadge, Empty } from '../components/ui'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts'
import { TrendingUp, TrendingDown, DollarSign, Plus } from 'lucide-react'
import toast from 'react-hot-toast'
import { format } from 'date-fns'

function AddExpenseModal({ open, onClose }) {
  const qc = useQueryClient()
  const [form, setForm] = useState({
    categoryId: 1, amount: '', description: '', date: format(new Date(), 'yyyy-MM-dd'), vendor: '', billNumber: '',
  })
  const set = k => e => setForm(f => ({ ...f, [k]: e.target.value }))

  const mutation = useMutation({
    mutationFn: () => accountsApi.addExpense({ ...form, amount: parseFloat(form.amount) }),
    onSuccess:  () => { toast.success('Expense recorded'); qc.invalidateQueries(['accounts']); onClose() },
    onError:    () => toast.error('Failed to record expense'),
  })

  return (
    <Modal open={open} onClose={onClose} title="Record Expense" size="sm">
      <div className="space-y-4">
        <div className="grid grid-cols-2 gap-4">
          <FormField label="Amount (₹) *">
            <input className="input" type="number" value={form.amount} onChange={set('amount')} placeholder="0.00" />
          </FormField>
          <FormField label="Date *">
            <input className="input" type="date" value={form.date} onChange={set('date')} />
          </FormField>
          <div className="col-span-2">
            <FormField label="Description">
              <input className="input" value={form.description} onChange={set('description')} placeholder="Expense description" />
            </FormField>
          </div>
          <FormField label="Vendor">
            <input className="input" value={form.vendor} onChange={set('vendor')} placeholder="Vendor name" />
          </FormField>
          <FormField label="Bill Number">
            <input className="input" value={form.billNumber} onChange={set('billNumber')} placeholder="INV-001" />
          </FormField>
        </div>
        <div className="flex gap-3">
          <button onClick={onClose} className="btn-secondary flex-1 justify-center">Cancel</button>
          <button onClick={() => mutation.mutate()} disabled={mutation.isPending || !form.amount}
            className="btn-primary flex-1 justify-center">
            {mutation.isPending ? 'Saving...' : 'Save Expense'}
          </button>
        </div>
      </div>
    </Modal>
  )
}

export default function AccountsPage() {
  const [month,      setMonth]      = useState(new Date().getMonth() + 1)
  const [year,       setYear]       = useState(new Date().getFullYear())
  const [showModal,  setShowModal]  = useState(false)
  const qc = useQueryClient()

  const { data: monthly, isLoading: loadingMonthly } = useQuery({
    queryKey: ['accounts-monthly', month, year],
    queryFn:  () => accountsApi.monthlyReport({ month, year }).then(r => r.data.data),
  })

  const { data: pending, isLoading: loadingPending } = useQuery({
    queryKey: ['accounts-pending'],
    queryFn:  () => accountsApi.pendingExpenses().then(r => r.data.data),
  })

  const approveMutation = useMutation({
    mutationFn: id => accountsApi.approveExpense(id),
    onSuccess:  () => { toast.success('Expense approved'); qc.invalidateQueries(['accounts-pending']) },
    onError:    () => toast.error('Failed to approve'),
  })

  // Build 6-month chart data (static for now since we only have one month endpoint)
  const summaryChartData = monthly ? [
    { name: 'Income',   value: Math.round((monthly.totalIncome   || 0) / 1000) },
    { name: 'Salaries', value: Math.round((monthly.salaries      || 0) / 1000) },
    { name: 'Expenses', value: Math.round((monthly.otherExpenses || 0) / 1000) },
    { name: 'Surplus',  value: Math.round((monthly.surplus       || 0) / 1000) },
  ] : []

  return (
    <div className="space-y-6 animate-slide-up">
      <div className="page-header">
        <h2 className="page-title">Accounts</h2>
        <div className="flex items-center gap-3">
          <select className="select w-28" value={month} onChange={e => setMonth(Number(e.target.value))}>
            {['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'].map((m, i) => (
              <option key={m} value={i + 1}>{m}</option>
            ))}
          </select>
          <input className="input w-24" type="number" value={year} onChange={e => setYear(Number(e.target.value))} />
          <button onClick={() => setShowModal(true)} className="btn-primary">
            <Plus className="w-4 h-4" /> Add Expense
          </button>
        </div>
      </div>

      {/* Monthly stats */}
      {loadingMonthly ? <PageLoader /> : monthly && (
        <>
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
            <StatCard label="Total Income"   value={`₹${(monthly.totalIncome   || 0).toLocaleString('en-IN')}`} icon={TrendingUp}   color="green" subUp={true} />
            <StatCard label="Salaries"       value={`₹${(monthly.salaries      || 0).toLocaleString('en-IN')}`} icon={DollarSign}   color="blue" />
            <StatCard label="Other Expenses" value={`₹${(monthly.otherExpenses || 0).toLocaleString('en-IN')}`} icon={TrendingDown} color="red" subUp={false} />
            <StatCard label="Surplus"        value={`₹${(monthly.surplus       || 0).toLocaleString('en-IN')}`} icon={TrendingUp}   color={monthly.surplus >= 0 ? 'green' : 'red'} />
          </div>

          {/* Chart */}
          <div className="card p-5">
            <h3 className="font-display font-600 text-slate-800 text-sm mb-4">Monthly Breakdown (₹ thousands)</h3>
            <ResponsiveContainer width="100%" height={200}>
              <BarChart data={summaryChartData} barSize={40}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                <YAxis tick={{ fontSize: 12, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
                <Tooltip
                  formatter={v => [`₹${v}K`]}
                  contentStyle={{ borderRadius: '12px', border: '1px solid #e2e8f0', fontSize: '13px' }}
                />
                <Bar dataKey="value" radius={[6, 6, 0, 0]}
                  fill="#2563eb"
                  label={false}
                />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </>
      )}

      {/* Pending approvals */}
      <div className="card p-5">
        <h3 className="font-display font-600 text-slate-800 mb-4">Pending Expense Approvals</h3>
        {loadingPending ? <PageLoader /> : !pending?.length
          ? <Empty message="No pending expenses" />
          : <div className="space-y-2">
              {pending.map(e => (
                <div key={e.id} className="flex items-center justify-between p-3 bg-slate-50 rounded-xl">
                  <div>
                    <div className="text-sm font-medium text-slate-800">{e.description || 'Expense'}</div>
                    <div className="text-xs text-slate-400">{e.vendor && `${e.vendor} · `}{e.date}</div>
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="font-display font-600 text-slate-900">₹{(e.amount || 0).toLocaleString('en-IN')}</span>
                    <button onClick={() => approveMutation.mutate(e.id)}
                      disabled={approveMutation.isPending}
                      className="btn-primary py-1.5 text-xs">Approve</button>
                  </div>
                </div>
              ))}
            </div>
        }
      </div>

      <AddExpenseModal open={showModal} onClose={() => setShowModal(false)} />
    </div>
  )
}
