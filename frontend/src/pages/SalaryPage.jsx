import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { salaryApi } from '../services/api'
import { StatCard, Table, PageLoader, Modal, FormField, Empty } from '../components/ui'
import { Wallet, CheckCircle2, Clock } from 'lucide-react'
import toast from 'react-hot-toast'

export default function SalaryPage() {
  const [month,  setMonth]  = useState(new Date().getMonth() + 1)
  const [year,   setYear]   = useState(new Date().getFullYear())
  const [userId, setUserId] = useState('')
  const qc = useQueryClient()

  const { data: register, isLoading, refetch } = useQuery({
    queryKey: ['salary-register', month, year],
    queryFn:  () => salaryApi.register({ month, year }).then(r => r.data.data),
    keepPreviousData: true,
  })

  const genMutation = useMutation({
    mutationFn: () => salaryApi.generate({ month, year }),
    onSuccess:  res => {
      toast.success(`Generated for ${res.data.data?.generated || 0} employees`)
      qc.invalidateQueries(['salary-register'])
    },
    onError: () => toast.error('Failed to generate salaries'),
  })

  const payMutation = useMutation({
    mutationFn: ({ id }) => salaryApi.pay(id, { mode: 'BANK_TRANSFER' }),
    onSuccess:  () => { toast.success('Salary marked as paid'); refetch() },
    onError:    () => toast.error('Failed to process payment'),
  })

  const list = Array.isArray(register) ? register : []
  const totalGross = list.reduce((s, r) => s + (r.grossSalary || 0), 0)
  const totalNet   = list.reduce((s, r) => s + (r.netSalary   || 0), 0)
  const paid       = list.filter(r => r.status === 'PAID').length

  return (
    <div className="space-y-6 animate-slide-up">
      <div className="page-header">
        <h2 className="page-title">Salary</h2>
        <div className="flex items-center gap-3">
          <select className="select w-28" value={month} onChange={e => setMonth(Number(e.target.value))}>
            {['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'].map((m, i) => (
              <option key={m} value={i + 1}>{m}</option>
            ))}
          </select>
          <input className="input w-24" type="number" value={year} onChange={e => setYear(Number(e.target.value))} />
          <button onClick={() => genMutation.mutate()} disabled={genMutation.isPending} className="btn-primary">
            {genMutation.isPending ? 'Generating...' : 'Generate'}
          </button>
        </div>
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard label="Total Staff"    value={list.length}                                              icon={Wallet}       color="blue" />
        <StatCard label="Gross Payroll"  value={`₹${totalGross.toLocaleString('en-IN')}`}                icon={Wallet}       color="purple" />
        <StatCard label="Net Payroll"    value={`₹${totalNet.toLocaleString('en-IN')}`}                  icon={CheckCircle2} color="green" />
        <StatCard label="Paid"           value={`${paid} / ${list.length}`}                              icon={Clock}        color="amber" />
      </div>

      <div className="card">
        {isLoading ? <PageLoader /> : !list.length
          ? <div className="p-8"><Empty message="No salary records. Click Generate to create them." /></div>
          : (
            <table className="table">
              <thead><tr>
                <th>Employee</th><th>Gross</th><th>Deductions</th><th>Net</th><th>Status</th><th>Action</th>
              </tr></thead>
              <tbody>
                {list.map(r => (
                  <tr key={r.id}>
                    <td>
                      <div className="font-medium text-slate-800 text-sm">{r.user?.fullName || '—'}</div>
                      <div className="text-xs text-slate-400">{r.user?.email}</div>
                    </td>
                    <td className="font-medium">₹{(r.grossSalary || 0).toLocaleString('en-IN')}</td>
                    <td className="text-red-500">-₹{(r.deductions || 0).toLocaleString('en-IN')}</td>
                    <td className="font-display font-600">₹{(r.netSalary || 0).toLocaleString('en-IN')}</td>
                    <td>
                      <span className={r.status === 'PAID' ? 'badge-green' : 'badge-amber'}>
                        {r.status}
                      </span>
                    </td>
                    <td>
                      {r.status !== 'PAID' && (
                        <button onClick={() => payMutation.mutate({ id: r.id })}
                          disabled={payMutation.isPending}
                          className="text-xs text-primary-600 hover:text-primary-800 font-medium">
                          Mark Paid
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )
        }
      </div>
    </div>
  )
}
