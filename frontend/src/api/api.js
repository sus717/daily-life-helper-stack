import request from './index'
import { getCurrentUserId } from '../utils/auth'

const getUserId = () => getCurrentUserId()

export const billApi = {
  add: (data) => request.post('/bill/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/bill/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/bill/${id}?userId=${getUserId()}`),
  deleteBatch: (ids) => request.delete('/bill/batch', { data: ids, params: { userId: getUserId() } }),
  list: (params) => request.get('/bill/list', { params: { ...params, userId: getUserId() } }),
  stats: (params) => request.get('/bill/stats', { params: { ...params, userId: getUserId() } }),
  incomeByParent: (params) => request.get('/bill/income/parent', { params: { ...params, userId: getUserId() } }),
  expenseByParent: (params) => request.get('/bill/expense/parent', { params: { ...params, userId: getUserId() } }),
  incomeByCategory: (parentId, params) => request.get(`/bill/income/category/${parentId}`, { params: { ...params, userId: getUserId() } }),
  expenseByCategory: (parentId, params) => request.get(`/bill/expense/category/${parentId}`, { params: { ...params, userId: getUserId() } })
}

export const categoryApi = {
  list: (module) => request.get(`/category/tree/${module}`, { params: { userId: getUserId() } }),
  parent: (module) => request.get(`/category/parent/${module}`, { params: { userId: getUserId() } }),
  child: (parentId) => request.get(`/category/child/${parentId}`, { params: { userId: getUserId() } }),
  add: (data) => request.post(`/category/add?userId=${getUserId()}`, data),
  update: (data) => request.put(`/category/update?userId=${getUserId()}`, data),
  delete: (id) => request.delete(`/category/${id}?userId=${getUserId()}`)
}

export const budgetApi = {
  add: (data) => request.post('/budget/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/budget/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/budget/${id}?userId=${getUserId()}`),
  list: () => request.get('/budget/list', { params: { userId: getUserId() } }),
  stats: () => request.get('/budget/stats', { params: { userId: getUserId() } })
}

export const expiringApi = {
  add: (data) => request.post('/expiring/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/expiring/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/expiring/${id}?userId=${getUserId()}`),
  deleteExpired: () => request.delete('/expiring/expired?userId=' + getUserId()),
  list: (params) => request.get('/expiring/list', { params: { ...params, userId: getUserId() } }),
  stats: () => request.get('/expiring/stats', { params: { userId: getUserId() } }),
  urgentCount: (days) => request.get('/expiring/urgent-count', { params: { days, userId: getUserId() } })
}

export const todoApi = {
  add: (data) => request.post('/todo/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/todo/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/todo/${id}?userId=${getUserId()}`),
  deleteFinished: () => request.delete('/todo/finished?userId=' + getUserId()),
  list: (params) => request.get('/todo/list', { params: { ...params, userId: getUserId() } }),
  today: () => request.get('/todo/today', { params: { userId: getUserId() } }),
  week: () => request.get('/todo/week', { params: { userId: getUserId() } }),
  quadrant: (quadrant) => request.get(`/todo/quadrant/${quadrant}`, { params: { userId: getUserId() } }),
  nullQuadrant: () => request.get('/todo/null-quadrant', { params: { userId: getUserId() } }),
  finish: (id, isFinish) => request.put(`/todo/finish/${id}`, null, { params: { isFinish, userId: getUserId() } }),
  stats: () => request.get('/todo/stats', { params: { userId: getUserId() } })
}

export const collectApi = {
  add: (data) => request.post('/collect/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/collect/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/collect/${id}?userId=${getUserId()}`),
  deleteBatch: (ids) => request.delete('/collect/batch', { data: ids, params: { userId: getUserId() } }),
  list: (params) => request.get('/collect/list', { params: { ...params, userId: getUserId() } }),
  all: () => request.get('/collect/all', { params: { userId: getUserId() } }),
  stats: () => request.get('/collect/stats', { params: { userId: getUserId() } }),
  top: (id) => request.put(`/collect/top/${id}?userId=${getUserId()}`)
}

export const userApi = {
  register: (data) => request.post('/user/register', data),
  login: (data) => request.post('/user/login', data),
  logout: () => request.post('/user/logout'),
  deleteAccount: (data) => request.post('/user/deleteAccount', data),
  info: (id) => request.get('/user/info', { params: { id } }),
  update: (data) => request.put('/user/update', data),
  changePassword: (data) => request.post('/user/changePassword', data),
  checkUsername: (username) => request.get('/user/checkUsername', { params: { username } }),
  checkEmail: (email) => request.get('/user/checkEmail', { params: { email } })
}

export const healthCheckinApi = {
  save: (date, records) => request.post('/health/checkin/save', { userId: getUserId(), checkinDate: date, records }),
  getByDate: (date) => request.get(`/health/checkin/date/${date}`, { params: { userId: getUserId() } }),
  getByMonth: (year, month) => request.get(`/health/checkin/month/${year}/${month}`, { params: { userId: getUserId() } }),
  getRecentDays: (days) => request.get(`/health/checkin/recent/${days}`, { params: { userId: getUserId() } }),
  getStats: () => request.get('/health/checkin/stats', { params: { userId: getUserId() } })
}

export const healthCheckinItemApi = {
  save: (data) => request.post('/health/checkin/item/save', { ...data, userId: getUserId() }),
  update: (data) => request.put('/health/checkin/item/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/health/checkin/item/${id}?userId=${getUserId()}`),
  getById: (id) => request.get(`/health/checkin/item/${id}`, { params: { userId: getUserId() } }),
  list: () => request.get('/health/checkin/item/list', { params: { userId: getUserId() } }),
  all: () => request.get('/health/checkin/item/all', { params: { userId: getUserId() } })
}

export const shoppingApi = {
  add: (data) => request.post('/shopping/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/shopping/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/shopping/${id}?userId=${getUserId()}`),
  list: () => request.get('/shopping/list', { params: { userId: getUserId() } }),
  listByCategory: (categoryId) => request.get(`/shopping/category/${categoryId}`, { params: { userId: getUserId() } }),
  listChecked: () => request.get('/shopping/checked', { params: { userId: getUserId() } }),
  check: (id, checked) => request.put(`/shopping/check/${id}`, null, { params: { checked, userId: getUserId() } }),
  clearChecked: () => request.put('/shopping/clear-checked', null, { params: { userId: getUserId() } })
}

export const recurringApi = {
  list: () => request.get('/recurring/list', { params: { userId: getUserId() } }),
  get: (id) => request.get(`/recurring/${id}`, { params: { userId: getUserId() } }),
  add: (data) => request.post('/recurring/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/recurring/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/recurring/${id}?userId=${getUserId()}`),
  execute: (id) => request.put(`/recurring/execute/${id}?userId=${getUserId()}`)
}

export const countdownApi = {
  list: () => request.get('/countdown/list', { params: { userId: getUserId() } }),
  listWithDays: () => request.get('/countdown/list-with-days', { params: { userId: getUserId() } }),
  get: (id) => request.get(`/countdown/${id}`, { params: { userId: getUserId() } }),
  add: (data) => request.post('/countdown/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/countdown/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/countdown/${id}?userId=${getUserId()}`)
}

export const medicalExamApi = {
  list: () => request.get('/medical-exam/list', { params: { userId: getUserId() } }),
  get: (id) => request.get(`/medical-exam/${id}`, { params: { userId: getUserId() } }),
  add: (data) => request.post('/medical-exam/add', { ...data, userId: getUserId() }),
  addWithFile: (formData) => {
    formData.append('userId', getUserId())
    return request.post('/medical-exam/add-with-file', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  update: (data) => request.put('/medical-exam/update', { ...data, userId: getUserId() }),
  updateWithFile: (formData) => {
    formData.append('userId', getUserId())
    return request.put('/medical-exam/update-with-file', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  delete: (id) => request.delete(`/medical-exam/${id}?userId=${getUserId()}`),
  upload: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('userId', getUserId())
    return request.post('/medical-exam/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export const medicalRecordApi = {
  list: () => request.get('/medical-record/list', { params: { userId: getUserId() } }),
  get: (id) => request.get(`/medical-record/${id}`, { params: { userId: getUserId() } }),
  add: (data) => request.post('/medical-record/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/medical-record/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/medical-record/${id}?userId=${getUserId()}`)
}

export const periodApi = {
  list: () => request.get('/period/list', { params: { userId: getUserId() } }),
  get: (id) => request.get(`/period/${id}`, { params: { userId: getUserId() } }),
  add: (data) => request.post('/period/add', { ...data, userId: getUserId() }),
  update: (data) => request.put('/period/update', { ...data, userId: getUserId() }),
  delete: (id) => request.delete(`/period/${id}?userId=${getUserId()}`)
}