import axios from 'axios'
import toast from 'react-hot-toast'

// ── Axios instance ─────────────────────────────────────────────────────────

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
  timeout: 30_000,
})

// Request: attach JWT
api.interceptors.request.use(cfg => {
  const token = localStorage.getItem('accessToken')
  if (token) cfg.headers.Authorization = `Bearer ${token}`
  return cfg
})

// Response: handle token expiry
api.interceptors.response.use(
  res => res,
  async err => {
    const original = err.config
    const isLoginEndpoint = original?.url?.includes('/auth/login')

    if (err.response?.status === 401 && !original._retry && !isLoginEndpoint) {
      original._retry = true
      const refresh = localStorage.getItem('refreshToken')
      if (refresh) {
        try {
          const { data } = await axios.post('/api/auth/refresh', null, { params: { refreshToken: refresh } })
          const newToken = data.data.accessToken
          localStorage.setItem('accessToken', newToken)
          localStorage.setItem('refreshToken', data.data.refreshToken)
          original.headers.Authorization = `Bearer ${newToken}`
          return api(original)
        } catch {
          localStorage.clear()
          window.location.href = '/login'
        }
      } else {
        localStorage.clear()
        window.location.href = '/login'
      }
    }

    // Don't auto-toast on login page - let the page handle its own errors
    if (!isLoginEndpoint && err.response?.status !== 401) {
      const msg = err.response?.data?.message || err.message || 'Something went wrong'
      toast.error(msg)
    }
    return Promise.reject(err)
  }
)

// ── Auth ───────────────────────────────────────────────────────────────────

export const authApi = {
  login:    (data)  => api.post('/auth/login', data),
  register: (data)  => api.post('/auth/register', data),
  logout:   ()      => api.post('/auth/logout'),
  me:       ()      => api.get('/auth/me'),
}

// ── Dashboard ──────────────────────────────────────────────────────────────

export const dashboardApi = {
  admin:   () => api.get('/dashboard/admin'),
  trust:   () => api.get('/dashboard/trust'),
  student: (id) => api.get(`/dashboard/student/${id}`),
  parent:  ()   => api.get('/dashboard/parent'),
}

// ── Students ───────────────────────────────────────────────────────────────

export const studentsApi = {
  list:       (params) => api.get('/students', { params }),
  get:        (id)     => api.get(`/students/${id}`),
  update:     (id, data) => api.put(`/students/${id}`, data),
  dashboard:  (id)     => api.get(`/students/${id}/dashboard`),
  uploadDoc:  (id, formData) => api.post(`/students/${id}/documents`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }),
}

// ── Admissions ─────────────────────────────────────────────────────────────

export const admissionsApi = {
  list:         (params) => api.get('/admissions', { params }),
  get:          (id)     => api.get(`/admissions/${id}`),
  create:       (data)   => api.post('/admissions', data),
  updateStatus: (id, data) => api.put(`/admissions/${id}/status`, data),
  approve:      (id, data) => api.post(`/admissions/${id}/approve`, data),
}

// ── Teachers ───────────────────────────────────────────────────────────────

export const teachersApi = {
  list:      (params) => api.get('/teachers', { params }),
  get:       (id)     => api.get(`/teachers/${id}`),
  create:    (data)   => api.post('/teachers', data),
  dashboard: (id)     => api.get(`/teachers/${id}/dashboard`),
}

// ── Staff ──────────────────────────────────────────────────────────────────

export const staffApi = {
  list:   (params) => api.get('/staff', { params }),
  get:    (id)     => api.get(`/staff/${id}`),
  update: (id, params) => api.put(`/staff/${id}`, null, { params }),
}

// ── Attendance ─────────────────────────────────────────────────────────────

export const attendanceApi = {
  bulkMark:       (data)      => api.post('/attendance/students/bulk', data),
  studentSummary: (id, params) => api.get(`/attendance/students/${id}`, { params }),
  classToday:     (classId)   => api.get(`/attendance/class/${classId}/today`),
  monthlySheet:   (classId, params) => api.get(`/attendance/class/${classId}/sheet`, { params }),
  absenteesToday: ()          => api.get('/attendance/absentees/today'),
}

// ── Fees ───────────────────────────────────────────────────────────────────

export const feesApi = {
  structures:     ()        => api.get('/fee-structures'),
  structureCreate:(data)    => api.post('/fee-structures', data),
  studentFees:    (id)      => api.get(`/fees/student/${id}`),
  statement:      (id, yearId) => api.get(`/fees/student/${id}/statement`, { params: { academicYearId: yearId } }),
  generate:       (classId, params) => api.post(`/fees/generate/class/${classId}`, null, { params }),
  waive:          (id)      => api.put(`/fees/${id}/waive`),
  cashPayment:    (id, data) => api.post(`/fees/${id}/cash-payment`, data),
}

// ── Payments ───────────────────────────────────────────────────────────────

export const paymentsApi = {
  createOrder: (data)   => api.post('/payment/create-order', data),
  verify:      (data)   => api.post('/payment/verify', data),
}

// ── Accounts ───────────────────────────────────────────────────────────────

export const accountsApi = {
  addExpense:      (data)   => api.post('/accounts/expenses', data),
  approveExpense:  (id)     => api.put(`/accounts/expenses/${id}/approve`),
  pendingExpenses: ()       => api.get('/accounts/expenses/pending'),
  dailyReport:     (params) => api.get('/accounts/report/daily', { params }),
  monthlyReport:   (params) => api.get('/accounts/report/monthly', { params }),
}

// ── Salary ─────────────────────────────────────────────────────────────────

export const salaryApi = {
  setStructure: (userId, data) => api.post(`/salary/structure/${userId}`, data),
  generate:     (params)       => api.post('/salary/generate', null, { params }),
  slip:         (userId, params) => api.get(`/salary/slip/${userId}`, { params }),
  pay:          (id, params)   => api.put(`/salary/${id}/pay`, null, { params }),
  register:     (params)       => api.get('/salary/register', { params }),
}

// ── Transport ──────────────────────────────────────────────────────────────

export const transportApi = {
  routes:    ()      => api.get('/transport/routes'),
  createRoute: (data) => api.post('/transport/routes', data),
  buses:     ()      => api.get('/transport/buses'),
  assign:    (params) => api.post('/transport/assign', null, { params }),
  studentsByBus: (busId) => api.get(`/transport/bus/${busId}/students`),
}

// ── Notifications ──────────────────────────────────────────────────────────

export const notificationsApi = {
  my:          (params) => api.get('/notifications/my', { params }),
  unreadCount: ()       => api.get('/notifications/unread-count'),
  markRead:    (id)     => api.put(`/notifications/${id}/read`),
  send:        (data)   => api.post('/notifications/send', data),
  broadcast:   (data)   => api.post('/notifications/broadcast', data),
}

// ── Leaves ─────────────────────────────────────────────────────────────────

export const leavesApi = {
  apply:   (params) => api.post('/leaves', null, { params }),
  my:      ()       => api.get('/leaves/my'),
  pending: ()       => api.get('/leaves/pending'),
  approve: (id)     => api.put(`/leaves/${id}/approve`),
  reject:  (id)     => api.put(`/leaves/${id}/reject`),
  balance: ()       => api.get('/leaves/balance'),
}

// ── AI ─────────────────────────────────────────────────────────────────────

export const aiApi = {
  chat:             (data)   => api.post('/ai/admin-chat', data),
  studentAnalytics: (id)     => api.post(`/ai/student-analytics/${id}`),
  feeAnalytics:     (params) => api.post('/ai/fee-analytics', null, { params }),
}

// ── Reports ────────────────────────────────────────────────────────────────

export const reportsApi = {
  student:        (id)     => api.get(`/reports/student/${id}/academic`, { responseType: 'blob' }),
  attendance:     (classId, params) => api.get(`/reports/attendance/${classId}`, { params, responseType: 'blob' }),
  feeCollection:  (params) => api.get('/reports/fee-collection', { params, responseType: 'blob' }),
  salaryRegister: (params) => api.get('/reports/salary-register', { params, responseType: 'blob' }),
}

export const downloadBlob = (blob, filename) => {
  const url = URL.createObjectURL(blob)
  const a   = document.createElement('a')
  a.href = url; a.download = filename; a.click()
  URL.revokeObjectURL(url)
}

export default api
