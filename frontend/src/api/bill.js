import request from './index'

// 收支记账API
export const billApi = {
  // 获取账单列表
  list: (params) => request.get('/bill/list', { params }),
  
  // 新增账单
  add: (data) => request.post('/bill/add', data),
  
  // 修改账单
  update: (data) => request.put('/bill/update', data),
  
  // 删除账单
  delete: (id) => request.delete(`/bill/${id}`),
  
  // 月度统计
  stats: (params) => request.get('/bill/stats', { params }),
  
  // 清空当月
  clear: (params) => request.delete('/bill/clear', { params })
}
