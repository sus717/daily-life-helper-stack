export const getCurrentUserId = () => {
  try {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      const user = JSON.parse(userStr)
      return user.id || 1
    }
  } catch (e) {
    console.error('获取用户ID失败:', e)
  }
  return 1
}

export const getCurrentUser = () => {
  try {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      return JSON.parse(userStr)
    }
  } catch (e) {
    console.error('获取用户信息失败:', e)
  }
  return null
}