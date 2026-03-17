import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { notificationsApi } from '../services/api'
import { PageLoader, Modal, FormField, Empty, Pagination } from '../components/ui'
import { Bell, Send, Megaphone, CheckCheck } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { formatDistanceToNow } from 'date-fns'
import toast from 'react-hot-toast'
import clsx from 'clsx'

const TYPE_OPTIONS = ['GENERAL','FEE_REMINDER','ABSENCE_ALERT','ANNOUNCEMENT','EXAM_REMINDER']
const TYPE_COLORS = {
  FEE_REMINDER:   'badge-amber',
  ABSENCE_ALERT:  'badge-red',
  ANNOUNCEMENT:   'badge-blue',
  EXAM_REMINDER:  'badge-purple',
  GENERAL:        'badge-slate',
}

function SendNotificationModal({ open, onClose }) {
  const qc = useQueryClient()
  const [form,       setForm]      = useState({ title: '', body: '', type: 'GENERAL', targetUserId: '' })
  const [isBroadcast, setIsBroadcast] = useState(false)
  const set = k => e => setForm(f => ({ ...f, [k]: e.target.value }))

  const mutation = useMutation({
    mutationFn: () => isBroadcast
      ? notificationsApi.broadcast({ title: form.title, body: form.body, type: form.type })
      : notificationsApi.send({ ...form, targetUserId: form.targetUserId ? Number(form.targetUserId) : undefined }),
    onSuccess: () => {
      toast.success(isBroadcast ? 'Broadcast sent to all users' : 'Notification sent')
      qc.invalidateQueries(['notifications'])
      onClose()
    },
    onError: () => toast.error('Failed to send notification'),
  })

  return (
    <Modal open={open} onClose={onClose} title="Send Notification">
      <div className="space-y-4">
        <div className="flex gap-2 p-1 bg-slate-100 rounded-xl">
          <button onClick={() => setIsBroadcast(false)}
            className={clsx('flex-1 py-1.5 rounded-lg text-xs font-medium transition-all', !isBroadcast ? 'bg-white shadow-sm text-slate-900' : 'text-slate-500')}>
            Single User
          </button>
          <button onClick={() => setIsBroadcast(true)}
            className={clsx('flex-1 py-1.5 rounded-lg text-xs font-medium transition-all', isBroadcast ? 'bg-white shadow-sm text-slate-900' : 'text-slate-500')}>
            Broadcast All
          </button>
        </div>

        {!isBroadcast && (
          <FormField label="Target User ID">
            <input className="input" value={form.targetUserId} onChange={set('targetUserId')} placeholder="User ID" />
          </FormField>
        )}

        <FormField label="Type">
          <select className="select" value={form.type} onChange={set('type')}>
            {TYPE_OPTIONS.map(t => <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>)}
          </select>
        </FormField>
        <FormField label="Title *">
          <input className="input" value={form.title} onChange={set('title')} placeholder="Notification title" />
        </FormField>
        <FormField label="Message *">
          <textarea className="input resize-none" rows={3} value={form.body} onChange={set('body')} placeholder="Notification message..." />
        </FormField>
        <div className="flex gap-3">
          <button onClick={onClose} className="btn-secondary flex-1 justify-center">Cancel</button>
          <button onClick={() => mutation.mutate()} disabled={mutation.isPending || !form.title || !form.body}
            className="btn-primary flex-1 justify-center">
            <Send className="w-3.5 h-3.5" />
            {mutation.isPending ? 'Sending...' : 'Send'}
          </button>
        </div>
      </div>
    </Modal>
  )
}

export default function NotificationsPage() {
  const [page,      setPage]      = useState(0)
  const [showModal, setShowModal] = useState(false)
  const { isAdmin, isTrust } = useAuth()
  const qc = useQueryClient()

  const { data, isLoading } = useQuery({
    queryKey: ['notifications', page],
    queryFn:  () => notificationsApi.my({ page, size: 20 }).then(r => r.data.data),
    keepPreviousData: true,
  })

  const markRead = useMutation({
    mutationFn: id => notificationsApi.markRead(id),
    onSuccess:  () => { qc.invalidateQueries(['notifications']); qc.invalidateQueries(['unread-count']) },
  })

  const items      = data?.content || []
  const totalPages = data?.totalPages || 0
  const unread     = items.filter(n => !n.isRead).length

  return (
    <div className="space-y-4 animate-slide-up">
      <div className="page-header">
        <div>
          <h2 className="page-title">Notifications</h2>
          {unread > 0 && <p className="text-sm text-slate-400">{unread} unread</p>}
        </div>
        {(isAdmin() || isTrust()) && (
          <button onClick={() => setShowModal(true)} className="btn-primary">
            <Send className="w-4 h-4" /> Send Notification
          </button>
        )}
      </div>

      <div className="card">
        {isLoading ? <PageLoader /> : !items.length
          ? <div className="p-12"><Empty message="No notifications" icon={Bell} /></div>
          : <div className="divide-y divide-slate-50">
              {items.map(n => (
                <div key={n.id}
                  className={clsx('flex items-start gap-4 px-5 py-4 transition-colors cursor-pointer',
                    !n.isRead ? 'bg-primary-50/40 hover:bg-primary-50/70' : 'hover:bg-slate-50')}
                  onClick={() => !n.isRead && markRead.mutate(n.id)}>
                  <div className={clsx('w-9 h-9 rounded-xl flex items-center justify-center flex-shrink-0 mt-0.5',
                    n.type === 'ABSENCE_ALERT' ? 'bg-red-100 text-red-600'
                    : n.type === 'FEE_REMINDER' ? 'bg-amber-100 text-amber-600'
                    : n.type === 'ANNOUNCEMENT' ? 'bg-blue-100 text-blue-600'
                    : 'bg-slate-100 text-slate-500')}>
                    <Bell className="w-4 h-4" />
                  </div>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <p className={clsx('text-sm', !n.isRead ? 'font-medium text-slate-900' : 'text-slate-700')}>{n.title}</p>
                        <p className="text-xs text-slate-500 mt-0.5 line-clamp-2">{n.body}</p>
                      </div>
                      <div className="flex flex-col items-end gap-1 flex-shrink-0">
                        <span className={TYPE_COLORS[n.type] || 'badge-slate'}>{n.type?.replace(/_/g, ' ')}</span>
                        <span className="text-xs text-slate-400">
                          {n.sentAt ? formatDistanceToNow(new Date(n.sentAt), { addSuffix: true }) : ''}
                        </span>
                      </div>
                    </div>
                  </div>
                  {!n.isRead && <div className="w-2 h-2 rounded-full bg-primary-500 flex-shrink-0 mt-2" />}
                </div>
              ))}
            </div>
        }
        <div className="p-4 border-t border-slate-50">
          <Pagination page={page} totalPages={totalPages} onChange={setPage} />
        </div>
      </div>

      <SendNotificationModal open={showModal} onClose={() => setShowModal(false)} />
    </div>
  )
}
