import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { staffApi } from '../services/api'
import { Table, PageLoader, Modal, Pagination, Empty, SearchInput } from '../components/ui'
import { Eye } from 'lucide-react'

const DEPARTMENTS = ['ALL','ADMIN','ACCOUNTS','LIBRARY','LAB','TRANSPORT','SECURITY','HOUSEKEEPING']

export default function StaffPage() {
  const [page,     setPage]     = useState(0)
  const [dept,     setDept]     = useState('ALL')
  const [search,   setSearch]   = useState('')
  const [selected, setSelected] = useState(null)

  const { data, isLoading } = useQuery({
    queryKey: ['staff', page, dept],
    queryFn:  () => staffApi.list({
      page, size: 15,
      ...(dept !== 'ALL' ? { department: dept } : {}),
    }).then(r => r.data.data),
    keepPreviousData: true,
  })

  const staff      = data?.content || []
  const totalPages = data?.totalPages || 0

  const filtered = search
    ? staff.filter(s => s.user?.fullName?.toLowerCase().includes(search.toLowerCase()))
    : staff

  return (
    <div className="space-y-4 animate-slide-up">
      <div className="page-header">
        <div>
          <h2 className="page-title">Staff</h2>
          <p className="text-sm text-slate-400">{data?.totalElements || 0} staff members</p>
        </div>
        <SearchInput value={search} onChange={setSearch} placeholder="Search staff..." />
      </div>

      {/* Department filter */}
      <div className="flex gap-1 overflow-x-auto no-scrollbar p-1 bg-slate-100 rounded-xl w-fit">
        {DEPARTMENTS.map(d => (
          <button key={d} onClick={() => { setDept(d); setPage(0) }}
            className={`px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap transition-all ${
              dept === d ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-500 hover:text-slate-700'}`}>
            {d}
          </button>
        ))}
      </div>

      <div className="card">
        <Table headers={['Code', 'Name', 'Department', 'Designation', 'Joining Date', 'Action']} loading={isLoading}>
          {filtered.length === 0 && !isLoading
            ? <tr><td colSpan={6}><Empty message="No staff found" /></td></tr>
            : filtered.map(s => (
            <tr key={s.id}>
              <td className="font-mono text-xs text-slate-400">{s.employeeCode}</td>
              <td>
                <div className="flex items-center gap-2.5">
                  <div className="w-7 h-7 rounded-full bg-purple-100 text-purple-700 flex items-center justify-center text-xs font-600 flex-shrink-0">
                    {s.user?.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2)}
                  </div>
                  <div>
                    <div className="font-medium text-slate-800 text-sm">{s.user?.fullName}</div>
                    <div className="text-xs text-slate-400">{s.user?.email}</div>
                  </div>
                </div>
              </td>
              <td><span className="badge-purple">{s.department}</span></td>
              <td className="text-slate-600">{s.designation || '—'}</td>
              <td className="text-xs text-slate-400 font-mono">{s.joiningDate}</td>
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

      {selected && (
        <Modal open={!!selected} onClose={() => setSelected(null)} title="Staff Profile">
          <div className="space-y-5">
            <div className="flex items-center gap-4 p-4 bg-slate-50 rounded-xl">
              <div className="w-14 h-14 rounded-full bg-purple-100 text-purple-700 flex items-center justify-center text-lg font-display font-600 flex-shrink-0">
                {selected.user?.fullName?.split(' ').map(w => w[0]).join('').slice(0, 2)}
              </div>
              <div>
                <h3 className="font-display font-600 text-slate-900 text-base">{selected.user?.fullName}</h3>
                <p className="text-sm text-slate-500">{selected.employeeCode} · {selected.department}</p>
              </div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              {[
                ['Designation', selected.designation || '—'],
                ['Department',  selected.department],
                ['Email',       selected.user?.email || '—'],
                ['Phone',       selected.user?.phone || '—'],
                ['Joining Date', selected.joiningDate || '—'],
              ].map(([l, v]) => (
                <div key={l}>
                  <p className="text-xs text-slate-400 mb-0.5">{l}</p>
                  <p className="text-sm font-medium text-slate-800">{v}</p>
                </div>
              ))}
            </div>
          </div>
        </Modal>
      )}
    </div>
  )
}
