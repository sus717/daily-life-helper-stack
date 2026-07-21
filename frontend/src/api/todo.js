import request from './index'

// 待办日程API
export const todoApi = {
  // 获取待办列表
  list: (params) => request.get('/todo/list', { params }),
  
  // 获取今日待办
  today: () => request.get('/todo/today'),
  
  // 获取本周待办
  week: () => request.get('/todo/week'),
  
  // 新增待办
  add: (data) => request.post('/todo/add', data),
  
  // 修改待办
  update: (data) => request.put('/todo/update', data),
  
  // 删除待办
  delete: (id) => request.delete(`/todo/${id}`),
  
  // 标记完成/未完成
  toggleFinish: (id, isFinish) => request.put(`/todo/${id}/finish`, null, { params: { isFinish } }),
  
  // 统计完成率
  stats: () => request.get('/todo/stats')
}
