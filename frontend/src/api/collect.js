import request from './index'

// 生活收藏API
export const collectApi = {
  // 获取收藏列表
  list: (params) => request.get('/collect/list', { params }),
  
  // 搜索收藏
  search: (keyword) => request.get('/collect/search', { params: { keyword } }),
  
  // 新增收藏
  add: (data) => request.post('/collect/add', data),
  
  // 修改收藏
  update: (data) => request.put('/collect/update', data),
  
  // 删除收藏
  delete: (id) => request.delete(`/collect/${id}`)
}
