import { X, ChevronDown, Loader2, AlertCircle, CheckCircle2 } from 'lucide-react'
import clsx from 'clsx'

// ── StatCard ──────────────────────────────────────────────────────────────

export function StatCard({ label, value, sub, subUp, icon: Icon, color = 'blue' }) {
  const colors = {
    blue:   'bg-blue-50  text-blue-600',
    green:  'bg-green-50 text-green-600',
    amber:  'bg-amber-50 text-amber-600',
    red:    'bg-red-50   text-red-600',
    purple: 'bg-purple-50 text-purple-600',
  }
  return (
    <div className="stat-card animate-slide-up">
      <div className="flex items-start justify-between mb-3">
        <span className="text-xs font-medium text-slate-500 uppercase tracking-wide">{label}</span>
        {Icon && <div className={clsx('w-8 h-8 rounded-xl flex items-center justify-center', colors[color])}><Icon className="w-4 h-4" /></div>}
      </div>
      <div className="font-display font-600 text-2xl text-slate-900">{value ?? '—'}</div>
      {sub && (
        <div className={clsx('text-xs mt-1', subUp === true ? 'text-green-600' : subUp === false ? 'text-red-500' : 'text-slate-400')}>
          {subUp === true ? '↑ ' : subUp === false ? '↓ ' : ''}{sub}
        </div>
      )}
    </div>
  )
}

// ── Modal ─────────────────────────────────────────────────────────────────

export function Modal({ open, onClose, title, children, size = 'md' }) {
  if (!open) return null
  const sizes = { sm: 'max-w-sm', md: 'max-w-lg', lg: 'max-w-2xl', xl: 'max-w-3xl' }
  return (
    <div className="modal-overlay" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className={clsx('modal', sizes[size])}>
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100">
          <h3 className="font-display font-600 text-slate-900 text-base">{title}</h3>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-700 p-1 rounded-lg hover:bg-slate-100 transition-colors">
            <X className="w-4 h-4" />
          </button>
        </div>
        <div className="px-6 py-5">{children}</div>
      </div>
    </div>
  )
}

// ── Empty state ────────────────────────────────────────────────────────────

export function Empty({ message = 'No data found', icon: Icon = AlertCircle }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-slate-400">
      <Icon className="w-10 h-10 mb-3 opacity-40" />
      <p className="text-sm">{message}</p>
    </div>
  )
}

// ── Spinner ────────────────────────────────────────────────────────────────

export function Spinner({ size = 'md' }) {
  const s = { sm: 'w-4 h-4', md: 'w-6 h-6', lg: 'w-8 h-8' }
  return <Loader2 className={clsx('animate-spin text-primary-600', s[size])} />
}

export function PageLoader() {
  return (
    <div className="flex items-center justify-center h-64">
      <Spinner size="lg" />
    </div>
  )
}

// ── Table ─────────────────────────────────────────────────────────────────

export function Table({ headers, children, loading }) {
  return (
    <div className="table-wrapper">
      {loading ? <PageLoader /> : (
        <table className="table">
          <thead><tr>{headers.map(h => <th key={h}>{h}</th>)}</tr></thead>
          <tbody>{children}</tbody>
        </table>
      )}
    </div>
  )
}

// ── Pagination ─────────────────────────────────────────────────────────────

export function Pagination({ page, totalPages, onChange }) {
  if (totalPages <= 1) return null
  return (
    <div className="flex items-center justify-center gap-2 pt-4">
      <button disabled={page === 0} onClick={() => onChange(page - 1)} className="btn-secondary px-3 py-1.5 text-xs disabled:opacity-40">← Prev</button>
      <span className="text-sm text-slate-500">{page + 1} / {totalPages}</span>
      <button disabled={page >= totalPages - 1} onClick={() => onChange(page + 1)} className="btn-secondary px-3 py-1.5 text-xs disabled:opacity-40">Next →</button>
    </div>
  )
}

// ── Badge helpers ──────────────────────────────────────────────────────────

export function StatusBadge({ status }) {
  const map = {
    ACTIVE:       'badge-green',  PAID:       'badge-green',  PRESENT: 'badge-green',
    APPROVED:     'badge-green',  SUCCESS:    'badge-green',
    INACTIVE:     'badge-red',    OVERDUE:    'badge-red',    ABSENT:  'badge-red',
    REJECTED:     'badge-red',    FAILED:     'badge-red',
    PENDING:      'badge-amber',  PARTIAL:    'badge-amber',  LATE:    'badge-amber',
    INQUIRY:      'badge-amber',  APPLIED:    'badge-blue',
    UNDER_REVIEW: 'badge-purple', TRANSFERRED:'badge-slate',
    ON_LEAVE:     'badge-slate',  WAIVED:     'badge-slate',
  }
  return <span className={map[status] || 'badge-slate'}>{status?.replace(/_/g, ' ')}</span>
}

// ── Form helpers ───────────────────────────────────────────────────────────

export function FormField({ label, error, children }) {
  return (
    <div>
      {label && <label className="label">{label}</label>}
      {children}
      {error && <p className="text-xs text-red-500 mt-1">{error}</p>}
    </div>
  )
}

// ── Alert ──────────────────────────────────────────────────────────────────

export function Alert({ type = 'info', message }) {
  const styles = {
    info:    'bg-blue-50  text-blue-700  border-blue-100',
    success: 'bg-green-50 text-green-700 border-green-100',
    warning: 'bg-amber-50 text-amber-700 border-amber-100',
    error:   'bg-red-50   text-red-700   border-red-100',
  }
  const icons = { info: AlertCircle, success: CheckCircle2, warning: AlertCircle, error: AlertCircle }
  const Icon = icons[type]
  return (
    <div className={clsx('flex items-start gap-2.5 px-4 py-3 rounded-xl border text-sm', styles[type])}>
      <Icon className="w-4 h-4 mt-0.5 flex-shrink-0" />
      <span>{message}</span>
    </div>
  )
}

// ── Search input ───────────────────────────────────────────────────────────

export function SearchInput({ value, onChange, placeholder = 'Search...' }) {
  return (
    <div className="relative">
      <input type="text" value={value} onChange={e => onChange(e.target.value)}
        placeholder={placeholder}
        className="input pl-9 py-2 text-sm w-60"
      />
      <svg className="absolute left-3 top-1/2 -translate-y-1/2 w-3.5 h-3.5 text-slate-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
      </svg>
    </div>
  )
}
