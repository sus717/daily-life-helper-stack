// 浏览器本地"后端"：用 localStorage 模拟 MySQL，复刻原 Spring Boot 各接口逻辑。
// 仅在 VITE_USE_LOCAL === 'true' 的生产构建中启用（由 src/api/index.js 决定路由）。
// 设计目标：页面（views）与 API 层（api.js）完全不需要改动即可运行。
//
// 说明：这是为"免费静态部署、无需服务器"场景做的等价实现；
// 数据保存在当前浏览器的 localStorage 中（按登录用户隔离），清缓存会丢失。

/* ============================ 基础工具 ============================ */

const PREFIX = 'dlh:'

function lsGet(key, fallback) {
  try {
    const v = localStorage.getItem(PREFIX + key)
    return v == null ? fallback : JSON.parse(v)
  } catch (e) {
    return fallback
  }
}

function lsSet(key, val) {
  localStorage.setItem(PREFIX + key, JSON.stringify(val))
}

// 当前登录用户 id（从 localStorage 的 user 读取）
function currentUserId() {
  try {
    const s = localStorage.getItem('user')
    if (s) {
      const u = JSON.parse(s)
      if (u && u.id) return u.id
    }
  } catch (e) {}
  return 1
}

function getUserId(q, body) {
  const fromQ = Number(q && q.userId)
  if (fromQ) return fromQ
  if (body && body.userId) return Number(body.userId)
  return currentUserId()
}

// 日期工具：统一返回字符串，避免 Date 对象被序列化导致后端解析失败（原 bug13）
function parseDate(s) {
  if (!s) return null
  if (s instanceof Date) return s
  return new Date(String(s).replace(' ', 'T'))
}

function fmtDate(s) {
  const d = parseDate(s)
  if (!d || isNaN(d)) return ''
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`
}

function fmtDateTime(s) {
  const d = parseDate(s)
  if (!d || isNaN(d)) return ''
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

function todayStr() {
  return fmtDate(new Date())
}

function nowDateTime() {
  return fmtDateTime(new Date())
}

// 密码哈希（浏览器内置，安全上下文可用；localhost / https 均满足）
async function hashPassword(pw) {
  try {
    const buf = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(pw))
    return [...new Uint8Array(buf)].map((b) => b.toString(16).padStart(2, '0')).join('')
  } catch (e) {
    // 兜底（极端情况）：简单哈希，仅用于本地演示
    return 'x' + String(pw).length + ':' + pw
  }
}

// 文件转 data URL（用于体检报告本地预览）
function fileToDataUrl(file) {
  return new Promise((resolve) => {
    if (!file || typeof file === 'string') return resolve('')
    if (file.size > 3 * 1024 * 1024) return resolve('') // 超过 3MB 不内联，避免撑爆 localStorage
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = () => resolve('')
    reader.readAsDataURL(file)
  })
}

// 自增 id（按集合持久化，刷新后保持稳定）
let seqCache = null
function nextId(name) {
  if (!seqCache) seqCache = lsGet('seq', {})
  seqCache[name] = (seqCache[name] || 0) + 1
  lsSet('seq', seqCache)
  return seqCache[name]
}

// 按用户存取集合
function coll(name, userId) {
  return lsGet(`${name}:${userId}`, [])
}
function setColl(name, userId, arr) {
  lsSet(`${name}:${userId}`, arr)
}

function fail(msg) {
  throw new Error(msg)
}

/* ============================ 种子数据 ============================ */

// 系统默认分类（user_id 为 null），使用与前端一致的模块名：
// bill_income / bill_expense / expiring / collect
function seedCategories() {
  if (lsGet('seeded:categories', false)) return
  const cat = (id, name, moduleType, parentId, sortOrder) => ({
    id,
    userId: null,
    name,
    moduleType,
    parentId: parentId || 0,
    sortOrder: sortOrder || 0,
    isSystem: 1,
    createTime: nowDateTime()
  })
  const list = [
    // 收入一级
    cat(1, '生活费', 'bill_income', 0, 1),
    cat(2, '工资', 'bill_income', 0, 2),
    cat(3, '存款收益', 'bill_income', 0, 3),
    cat(4, '投资收益', 'bill_income', 0, 4),
    cat(5, '人情世故', 'bill_income', 0, 5),
    cat(6, '其他收入', 'bill_income', 0, 6),
    // 支出一级
    cat(7, '衣', 'bill_expense', 0, 1),
    cat(8, '食', 'bill_expense', 0, 2),
    cat(9, '住', 'bill_expense', 0, 3),
    cat(10, '行', 'bill_expense', 0, 4),
    cat(11, '投资理财', 'bill_expense', 0, 5),
    cat(12, '医疗保健', 'bill_expense', 0, 6),
    // 工资子分类
    cat(13, '主业', 'bill_income', 2, 1),
    cat(14, '兼职', 'bill_income', 2, 2),
    cat(15, '副业', 'bill_income', 2, 3),
    // 存款收益子分类
    cat(16, '银行', 'bill_income', 3, 1),
    cat(17, '余额宝', 'bill_income', 3, 2),
    cat(18, '零钱通', 'bill_income', 3, 3),
    // 投资收益子分类
    cat(19, '基金收益', 'bill_income', 4, 1),
    cat(20, '新债收益', 'bill_income', 4, 2),
    // 人情世故子分类
    cat(21, '礼金', 'bill_income', 5, 1),
    cat(22, '送礼', 'bill_income', 5, 2),
    cat(23, '聚餐', 'bill_income', 5, 3),
    cat(24, '娱乐', 'bill_income', 5, 4),
    // 其他收入子分类
    cat(25, '意外之喜', 'bill_income', 6, 1),
    // 衣子分类
    cat(26, '服装', 'bill_expense', 7, 1),
    cat(27, '鞋子', 'bill_expense', 7, 2),
    cat(28, '袜子', 'bill_expense', 7, 3),
    cat(29, '内衣裤', 'bill_expense', 7, 4),
    cat(30, '首饰', 'bill_expense', 7, 5),
    cat(31, '包', 'bill_expense', 7, 6),
    cat(32, '化妆品', 'bill_expense', 7, 7),
    cat(33, '护肤品', 'bill_expense', 7, 8),
    // 食子分类
    cat(34, '早餐', 'bill_expense', 8, 1),
    cat(35, '午餐', 'bill_expense', 8, 2),
    cat(36, '晚饭', 'bill_expense', 8, 3),
    cat(37, '夜宵', 'bill_expense', 8, 4),
    cat(38, '零食', 'bill_expense', 8, 5),
    cat(39, '奶茶', 'bill_expense', 8, 6),
    cat(40, '水果', 'bill_expense', 8, 7),
    // 住子分类
    cat(41, '电费', 'bill_expense', 9, 1),
    cat(42, '水费', 'bill_expense', 9, 2),
    cat(43, '房租', 'bill_expense', 9, 3),
    cat(44, '话费', 'bill_expense', 9, 4),
    cat(45, '日常用品', 'bill_expense', 9, 5),
    // 行子分类
    cat(46, '公交车', 'bill_expense', 10, 1),
    cat(47, '地铁', 'bill_expense', 10, 2),
    cat(48, '打车', 'bill_expense', 10, 3),
    cat(49, '共享单车', 'bill_expense', 10, 4),
    cat(50, '动车', 'bill_expense', 10, 5),
    cat(51, '飞机', 'bill_expense', 10, 6),
    cat(52, '轮船', 'bill_expense', 10, 7),
    cat(53, '客运大巴', 'bill_expense', 10, 8),
    // 投资理财子分类
    cat(54, '基金本金', 'bill_expense', 11, 1),
    cat(55, '基金亏损', 'bill_expense', 11, 2),
    // 医疗保健子分类
    cat(56, '就诊', 'bill_expense', 12, 1),
    cat(57, '药品', 'bill_expense', 12, 2),
    cat(58, '检查费', 'bill_expense', 12, 3),
    // 临期管理分类
    cat(59, '食品', 'expiring', 0, 1),
    cat(60, '药品', 'expiring', 0, 2),
    cat(61, '化妆品', 'expiring', 0, 3),
    cat(62, '优惠券', 'expiring', 0, 4),
    // 生活收藏分类
    cat(63, '好物', 'collect', 0, 1),
    cat(64, '美食', 'collect', 0, 2),
    cat(65, '学习', 'collect', 0, 3),
    cat(66, '省钱小妙招', 'collect', 0, 4),
    cat(67, '音乐', 'collect', 0, 5),
    cat(68, '其他', 'collect', 0, 6)
  ]
  lsSet('categories:system', list)
  lsSet('seeded:categories', true)
}

// 种子用户：admin / user，密码均为 123456
// SHA-256('123456') = 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
function seedUsers() {
  if (lsGet('seeded:users', false)) return
  const pw = '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'
  const users = [
    { id: 1, username: 'admin', password: pw, nickname: '管理员', status: 1, createTime: nowDateTime() },
    { id: 2, username: 'user', password: pw, nickname: '普通用户', status: 1, createTime: nowDateTime() }
  ]
  lsSet('users', users)
  lsSet('seeded:users', true)
  // 用户 id 自增起点
  seqCache = lsGet('seq', {})
  seqCache.users = Math.max(seqCache.users || 0, 2)
  lsSet('seq', seqCache)
}

// 默认健康打卡项（每个用户首次访问时复制一份）
const DEFAULT_CHECKIN_ITEMS = [
  { name: '喝水', icon: 'Coffee', color: '#409EFF', sortOrder: 1 },
  { name: '运动', icon: 'Basketball', color: '#67C23A', sortOrder: 2 },
  { name: '早睡', icon: 'Moon', color: '#909399', sortOrder: 3 },
  { name: '吃药', icon: 'FirstAidKit', color: '#E6A23C', sortOrder: 4 },
  { name: '测血压', icon: 'Odometer', color: '#F56C6C', sortOrder: 5 }
]

function ensureUserCheckinItems(userId) {
  const items = coll('checkinItem', userId)
  if (items.length === 0) {
    const seeded = DEFAULT_CHECKIN_ITEMS.map((it, i) => ({
      id: nextId('checkinItem'),
      userId,
      name: it.name,
      icon: it.icon,
      color: it.color,
      sortOrder: it.sortOrder,
      isActive: 1,
      createTime: nowDateTime()
    }))
    setColl('checkinItem', userId, seeded)
  }
}

let seedPromise = null
function ensureSeed() {
  if (!seedPromise) {
    seedPromise = Promise.resolve().then(() => {
      seedCategories()
      seedUsers()
    })
  }
  return seedPromise
}

/* ============================ 分类辅助 ============================ */

function allCategories(userId) {
  const system = lsGet('categories:system', [])
  const userCats = coll('categories', userId)
  return [...system, ...userCats]
}

function findCategory(id, userId) {
  if (!id) return null
  const all = allCategories(userId)
  return all.find((c) => c.id === Number(id)) || null
}

function categoryTree(moduleType, userId) {
  const all = allCategories(userId).filter((c) => c.moduleType === moduleType)
  const parentMap = {}
  const result = []
  all.forEach((c) => {
    if (!c.parentId || c.parentId === 0) {
      const node = { ...c, children: [] }
      parentMap[c.id] = node
      result.push(node)
    }
  })
  all.forEach((c) => {
    if (c.parentId && c.parentId !== 0 && parentMap[c.parentId]) {
      parentMap[c.parentId].children.push({ ...c })
    }
  })
  return result
}

/* ============================ 账单辅助 ============================ */

function billRange(period, year, month) {
  const now = new Date()
  const y = year || now.getFullYear()
  const m = month || now.getMonth() + 1
  let start, end
  if (period === 'week') {
    const ws = new Date(now)
    const day = (ws.getDay() + 6) % 7 // 周一为 0
    ws.setDate(ws.getDate() - day)
    ws.setHours(0, 0, 0, 0)
    start = ws
    end = new Date(ws)
    end.setDate(ws.getDate() + 6)
    end.setHours(23, 59, 59, 999)
  } else if (period === 'year') {
    start = new Date(y, 0, 1, 0, 0, 0, 0)
    end = new Date(y, 11, 31, 23, 59, 59, 999)
  } else {
    start = new Date(y, m - 1, 1, 0, 0, 0, 0)
    end = new Date(y, m, 0, 23, 59, 59, 999)
  }
  return [start, end]
}

function billToView(bill, userId) {
  const cat = findCategory(bill.categoryId, userId)
  let parentName = ''
  let catName = ''
  if (cat) {
    catName = cat.name
    if (cat.parentId && cat.parentId !== 0) {
      const parent = findCategory(cat.parentId, userId)
      parentName = parent ? parent.name : ''
    } else {
      parentName = cat.name
    }
  }
  return {
    id: bill.id,
    userId: bill.userId,
    money: Number(bill.money),
    type: bill.type,
    categoryId: bill.categoryId,
    remark: bill.remark || '',
    createTime: fmtDateTime(bill.createTime),
    parentCategoryName: parentName,
    categoryName: catName
  }
}

function recomputeBudgets(userId) {
  const budgets = coll('budget', userId)
  const bills = coll('bill', userId)
  budgets.forEach((b) => {
    const start = parseDate(b.startDate)
    const end = parseDate(b.endDate)
    let used = 0
    bills.forEach((bill) => {
      if (bill.type === '支出') {
        const t = parseDate(bill.createTime)
        if (t && start && end && t >= start && t <= end) used += Number(bill.money) || 0
      }
    })
    b.usedAmount = used
  })
  setColl('budget', userId, budgets)
}

/* ============================ 临期辅助 ============================ */

function expiringStatus(expireDate) {
  const t = parseDate(expireDate)
  if (!t) return { status: 'normal', statusText: '正常' }
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const diffDays = Math.floor((t - today) / (1000 * 60 * 60 * 24))
  if (diffDays < 0) return { status: 'expired', statusText: '已过期' }
  if (diffDays <= 3) return { status: 'expiring', statusText: '即将过期' }
  return { status: 'normal', statusText: '正常' }
}

function expiringToView(item, userId) {
  const cat = findCategory(item.categoryId, userId)
  const st = expiringStatus(item.expireDate)
  return {
    id: item.id,
    userId: item.userId,
    name: item.name,
    categoryId: item.categoryId,
    expireDate: fmtDate(item.expireDate),
    remark: item.remark || '',
    createTime: fmtDateTime(item.createTime),
    categoryName: cat ? cat.name : '',
    status: st.status,
    statusText: st.statusText
  }
}

/* ============================ 健康打卡辅助 ============================ */

// 根据某天的打卡记录计算统计
function checkinStatsFor(userId) {
  const records = coll('checkinRecord', userId)
  const items = coll('checkinItem', userId).filter((i) => i.isActive !== 0)
  const itemIds = items.map((i) => i.id)

  // 按日期分组
  const byDate = {}
  records.forEach((r) => {
    if (!byDate[r.checkinDate]) byDate[r.checkinDate] = {}
    byDate[r.checkinDate][r.itemId] = r.checked === 1
  })

  // 连续打卡天数（截至今天，当天还没打卡则算到昨天）
  let streakDays = 0
  const d = new Date()
  d.setHours(0, 0, 0, 0)
  // 从今天往前推
  for (let i = 0; i < 3650; i++) {
    const ds = fmtDate(d)
    const day = byDate[ds]
    const hasAny = day && itemIds.some((id) => day[id])
    if (hasAny) {
      streakDays++
      d.setDate(d.getDate() - 1)
    } else {
      // 今天还没打卡时不中断（允许今天尚未打卡）
      if (i === 0 && !day) {
        d.setDate(d.getDate() - 1)
        continue
      }
      break
    }
  }

  // 近 7 天平均每天打卡项数
  let sum = 0
  const base = new Date()
  base.setHours(0, 0, 0, 0)
  for (let i = 0; i < 7; i++) {
    const dd = new Date(base)
    dd.setDate(base.getDate() - i)
    const ds = fmtDate(dd)
    const day = byDate[ds]
    if (day) sum += itemIds.filter((id) => day[id]).length
  }
  const weeklyAverage = Math.round((sum / 7) * 10) / 10

  return { streakDays, weeklyAverage }
}

/* ============================ 路由分发 ============================ */

function route(method, segments, q, body) {
  const entity = segments[0]
  const userId = getUserId(q, body)
  const id = segments.length > 1 && /^\d+$/.test(segments[1]) ? Number(segments[1]) : null

  switch (entity) {
    case 'user':
      return userRoutes(method, segments, q, body, userId)
    case 'category':
      return categoryRoutes(method, segments, q, body, userId)
    case 'bill':
      return billRoutes(method, segments, q, body, userId, id)
    case 'budget':
      return budgetRoutes(method, segments, q, body, userId, id)
    case 'expiring':
      return expiringRoutes(method, segments, q, body, userId, id)
    case 'todo':
      return todoRoutes(method, segments, q, body, userId, id)
    case 'collect':
      return collectRoutes(method, segments, q, body, userId, id)
    case 'shopping':
      return shoppingRoutes(method, segments, q, body, userId, id)
    case 'recurring':
      return recurringRoutes(method, segments, q, body, userId, id)
    case 'countdown':
      return countdownRoutes(method, segments, q, body, userId, id)
    case 'medical-exam':
      return medicalExamRoutes(method, segments, q, body, userId, id)
    case 'medical-record':
      return medicalRecordRoutes(method, segments, q, body, userId, id)
    case 'period':
      return periodRoutes(method, segments, q, body, userId, id)
    case 'health':
      return healthRoutes(method, segments, q, body, userId)
    default:
      fail('接口不存在: ' + method.toUpperCase() + ' /' + segments.join('/'))
  }
}

/* ---------------------- 用户 ---------------------- */
async function userRoutes(method, segments, q, body, userId) {
  const users = lsGet('users', [])
  const action = segments[1]
  if (method === 'post' && action === 'register') {
    const username = (body.username || '').trim()
    const password = body.password || ''
    const nickname = (body.nickname || '').trim() || username
    if (!username) fail('用户名不能为空')
    if (username.length > 15) fail('用户名长度不能超过15位')
    if (!password) fail('密码不能为空')
    if (password.length < 6) fail('密码长度不能少于6位')
    if (users.find((u) => u.username === username)) fail('用户名已存在')
    const newId = nextId('users')
    const user = {
      id: newId,
      username,
      password: await hashPassword(password),
      nickname,
      status: 1,
      createTime: nowDateTime()
    }
    users.push(user)
    lsSet('users', users)
    const { password: _p, ...safe } = user
    return safe
  }
  if (method === 'post' && action === 'login') {
    const username = (body.username || '').trim()
    const password = body.password || ''
    if (!username) fail('用户名不能为空')
    if (!password) fail('密码不能为空')
    const user = users.find((u) => u.username === username)
    if (!user) fail('用户名或密码错误')
    const hashed = await hashPassword(password)
    if (hashed !== user.password) fail('用户名或密码错误')
    const { password: _p, ...safe } = user
    const token = 'local-' + safe.id + '-' + Date.now()
    return { user: safe, token }
  }
  if (method === 'post' && action === 'logout') {
    return null
  }
  if (method === 'post' && action === 'deleteAccount') {
    const id = Number(body.id)
    const password = body.password || ''
    const user = users.find((u) => u.id === id)
    if (!user) fail('用户不存在')
    if ((await hashPassword(password)) !== user.password) fail('密码不正确，无法注销账号')
    const filtered = users.filter((u) => u.id !== id)
    lsSet('users', filtered)
    // 删除该用户所有业务数据
    ;[
      'bill', 'budget', 'expiring', 'todo', 'collect', 'shopping',
      'recurring', 'countdown', 'medicalExam', 'medicalRecord', 'period',
      'checkinItem', 'checkinRecord', 'categories'
    ].forEach((name) => localStorage.removeItem(PREFIX + `${name}:${id}`))
    return null
  }
  if (method === 'get' && action === 'info') {
    const id = Number(q.id)
    const user = users.find((u) => u.id === id)
    if (!user) fail('用户不存在')
    const { password: _p, ...safe } = user
    return safe
  }
  if (method === 'put' && action === 'update') {
    const id = Number(body.id)
    const user = users.find((u) => u.id === id)
    if (!user) fail('用户不存在')
    if (body.nickname != null) user.nickname = body.nickname
    if (body.avatar != null) user.avatar = body.avatar
    lsSet('users', users)
    const { password: _p, ...safe } = user
    return safe
  }
  if (method === 'post' && action === 'changePassword') {
    const id = Number(body.id)
    const oldPassword = body.oldPassword || ''
    const newPassword = body.newPassword || ''
    const user = users.find((u) => u.id === id)
    if (!user) fail('用户不存在')
    if (oldPassword.length < 6 || newPassword.length < 6) fail('密码长度不能少于6位')
    if ((await hashPassword(oldPassword)) !== user.password) fail('旧密码不正确')
    user.password = await hashPassword(newPassword)
    lsSet('users', users)
    return null
  }
  if (method === 'get' && action === 'checkUsername') {
    const username = (q.username || '').trim()
    const exists = users.some((u) => u.username === username)
    return !exists // 返回"是否可用"
  }
  fail('用户接口不支持: ' + action)
}

/* ---------------------- 分类 ---------------------- */
function categoryRoutes(method, segments, q, body, userId) {
  const action = segments[1]
  if (method === 'get' && (action === 'tree' || action === 'parent' || action === 'child')) {
    const moduleType = segments[2]
    if (action === 'tree') return categoryTree(moduleType, userId)
    if (action === 'parent') {
      return categoryTree(moduleType, userId)
        .filter((c) => !c.parentId || c.parentId === 0)
    }
    if (action === 'child') {
      const parentId = Number(segments[2])
      return allCategories(userId)
        .filter((c) => c.moduleType === moduleType && Number(c.parentId) === parentId)
    }
  }
  if (method === 'post' && action === 'add') {
    if (!body.name) fail('分类名称不能为空')
    if (!body.moduleType) fail('模块类型不能为空')
    const item = {
      id: nextId('category'),
      userId,
      name: body.name,
      moduleType: body.moduleType,
      parentId: body.parentId ? Number(body.parentId) : 0,
      sortOrder: 0,
      isSystem: 0,
      createTime: nowDateTime()
    }
    const userCats = coll('categories', userId)
    userCats.push(item)
    setColl('categories', userId, userCats)
    return item
  }
  if (method === 'put' && action === 'update') {
    if (!body.id) fail('ID不能为空')
    const userCats = coll('categories', userId)
    const idx = userCats.findIndex((c) => c.id === Number(body.id))
    if (idx < 0) fail('分类不存在')
    if (body.name != null) userCats[idx].name = body.name
    if (body.sortOrder != null) userCats[idx].sortOrder = body.sortOrder
    setColl('categories', userId, userCats)
    return userCats[idx]
  }
  if (method === 'delete' && !isNaN(Number(action))) {
    const delId = Number(action)
    const userCats = coll('categories', userId)
    setColl('categories', userId, userCats.filter((c) => c.id !== delId))
    return null
  }
  fail('分类接口不支持: ' + method + ' ' + action)
}

/* ---------------------- 账单 ---------------------- */
function billRoutes(method, segments, q, body, userId, id) {
  const action = segments[1]
  if (method === 'post' && action === 'add') {
    if (body.money == null || body.money === '') fail('金额不能为空')
    if (!body.type) fail('类型不能为空')
    if (!body.categoryId) fail('分类不能为空')
    const bill = {
      id: nextId('bill'),
      userId,
      money: Number(body.money),
      type: body.type,
      categoryId: Number(body.categoryId),
      remark: body.remark || '',
      createTime: fmtDateTime(body.createTime) || nowDateTime()
    }
    const bills = coll('bill', userId)
    bills.push(bill)
    setColl('bill', userId, bills)
    recomputeBudgets(userId)
    return billToView(bill, userId)
  }
  if (method === 'put' && action === 'update') {
    if (!id) fail('ID不能为空')
    const bills = coll('bill', userId)
    const idx = bills.findIndex((b) => b.id === id)
    if (idx < 0) fail('账单不存在')
    if (body.money != null) bills[idx].money = Number(body.money)
    if (body.type != null) bills[idx].type = body.type
    if (body.categoryId != null) bills[idx].categoryId = Number(body.categoryId)
    if (body.remark != null) bills[idx].remark = body.remark
    if (body.createTime != null) bills[idx].createTime = fmtDateTime(body.createTime)
    setColl('bill', userId, bills)
    recomputeBudgets(userId)
    return billToView(bills[idx], userId)
  }
  if (method === 'delete' && id) {
    setColl('bill', userId, coll('bill', userId).filter((b) => b.id !== id))
    recomputeBudgets(userId)
    return null
  }
  if (method === 'delete' && action === 'batch') {
    const ids = (Array.isArray(body) ? body : []).map(Number)
    setColl('bill', userId, coll('bill', userId).filter((b) => !ids.includes(b.id)))
    recomputeBudgets(userId)
    return null
  }
  if (method === 'delete' && action === 'clear') {
    const [start, end] = billRange('month', Number(q.year), Number(q.month))
    setColl('bill', userId, coll('bill', userId).filter((b) => {
      const t = parseDate(b.createTime)
      return !(t >= start && t <= end)
    }))
    recomputeBudgets(userId)
    return null
  }
  if (method === 'get' && action === 'list') {
    let bills = coll('bill', userId)
    if (q.type) bills = bills.filter((b) => b.type === q.type)
    if (q.categoryId) bills = bills.filter((b) => Number(b.categoryId) === Number(q.categoryId))
    if (q.parentCategoryId) {
      bills = bills.filter((b) => {
        const cat = findCategory(b.categoryId, userId)
        return cat && Number(cat.parentId) === Number(q.parentCategoryId)
      })
    }
    if (q.month) {
      bills = bills.filter((b) => fmtDate(b.createTime).substring(0, 7) === q.month)
    }
    bills.sort((a, b) => parseDate(b.createTime) - parseDate(a.createTime))
    return bills.map((b) => billToView(b, userId))
  }
  if (method === 'get' && action === 'stats') {
    const [start, end] = billRange(q.period || 'month', Number(q.year), Number(q.month))
    const bills = coll('bill', userId)
    let income = 0
    let expense = 0
    const incByParent = {}
    const expByParent = {}
    bills.forEach((b) => {
      const t = parseDate(b.createTime)
      if (t < start || t > end) return
      const amt = Number(b.money) || 0
      if (b.type === '收入') {
        income += amt
        const cat = findCategory(b.categoryId, userId)
        const pName = cat ? (cat.parentId ? (findCategory(cat.parentId, userId) || {}).name : cat.name) : '未分类'
        const pId = cat && cat.parentId ? cat.parentId : (cat ? cat.id : 0)
        incByParent[pId] = incByParent[pId] || { name: pName, value: 0, id: pId }
        incByParent[pId].value += amt
      } else if (b.type === '支出') {
        expense += amt
        const cat = findCategory(b.categoryId, userId)
        const pName = cat ? (cat.parentId ? (findCategory(cat.parentId, userId) || {}).name : cat.name) : '未分类'
        const pId = cat && cat.parentId ? cat.parentId : (cat ? cat.id : 0)
        expByParent[pId] = expByParent[pId] || { name: pName, value: 0, id: pId }
        expByParent[pId].value += amt
      }
    })
    return {
      income: Math.round(income * 100) / 100,
      expense: Math.round(expense * 100) / 100,
      balance: Math.round((income - expense) * 100) / 100,
      incomeByParentCategory: Object.values(incByParent).sort((a, b) => b.value - a.value),
      expenseByParentCategory: Object.values(expByParent).sort((a, b) => b.value - a.value)
    }
  }
  if (method === 'get' && (action === 'income' || action === 'expense') && segments[2]) {
    // /bill/income/parent 或 /bill/income/category/{parentId}
    const [start, end] = billRange('month', Number(q.year), Number(q.month))
    const type = action === 'income' ? '收入' : '支出'
    const bills = coll('bill', userId).filter((b) => {
      const t = parseDate(b.createTime)
      return b.type === type && t >= start && t <= end
    })
    if (segments[2] === 'parent') {
      const map = {}
      bills.forEach((b) => {
        const cat = findCategory(b.categoryId, userId)
        const pName = cat ? (cat.parentId ? (findCategory(cat.parentId, userId) || {}).name : cat.name) : '未分类'
        const pId = cat && cat.parentId ? cat.parentId : (cat ? cat.id : 0)
        map[pId] = map[pId] || { name: pName, value: 0, id: pId }
        map[pId].value += Number(b.money) || 0
      })
      return Object.values(map).sort((a, b) => b.value - a.value)
    }
    if (segments[2] === 'category') {
      const parentId = Number(segments[3])
      const map = {}
      bills.forEach((b) => {
        const cat = findCategory(b.categoryId, userId)
        if (cat && Number(cat.parentId) === parentId) {
          map[cat.id] = map[cat.id] || { name: cat.name, value: 0, id: cat.id }
          map[cat.id].value += Number(b.money) || 0
        }
      })
      return Object.values(map).sort((a, b) => b.value - a.value)
    }
  }
  fail('账单接口不支持: ' + method + ' ' + action)
}

/* ---------------------- 预算 ---------------------- */
function budgetRoutes(method, segments, q, body, userId, id) {
  if (method === 'post' && segments[1] === 'add') {
    const b = {
      id: nextId('budget'),
      userId,
      amount: Number(body.amount),
      period: body.period,
      categoryId: body.categoryId ? Number(body.categoryId) : null,
      startDate: fmtDate(body.startDate) || todayStr(),
      endDate: fmtDate(body.endDate) || todayStr(),
      usedAmount: 0,
      createTime: nowDateTime()
    }
    const list = coll('budget', userId)
    list.push(b)
    setColl('budget', userId, list)
    recomputeBudgets(userId)
    return list.find((x) => x.id === b.id)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('budget', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('预算不存在')
    if (body.amount != null) list[idx].amount = Number(body.amount)
    if (body.period != null) list[idx].period = body.period
    if (body.categoryId != null) list[idx].categoryId = Number(body.categoryId)
    if (body.startDate != null) list[idx].startDate = fmtDate(body.startDate)
    if (body.endDate != null) list[idx].endDate = fmtDate(body.endDate)
    setColl('budget', userId, list)
    recomputeBudgets(userId)
    return list[idx]
  }
  if (method === 'delete' && id) {
    setColl('budget', userId, coll('budget', userId).filter((x) => x.id !== id))
    return null
  }
  if (method === 'get' && segments[1] === 'list') {
    return coll('budget', userId).sort((a, b) => parseDate(b.startDate) - parseDate(a.startDate))
  }
  if (method === 'get' && segments[1] === 'stats') {
    const now = new Date()
    return coll('budget', userId).filter(
      (b) => b.period === 'month' && fmtDate(b.startDate).substring(0, 7) === fmtDate(now).substring(0, 7)
    )
  }
  fail('预算接口不支持')
}

/* ---------------------- 临期 ---------------------- */
function expiringRoutes(method, segments, q, body, userId, id) {
  if (method === 'post' && segments[1] === 'add') {
    if (!body.name) fail('物品名称不能为空')
    if (!body.categoryId) fail('分类不能为空')
    if (!body.expireDate) fail('过期日期不能为空')
    const item = {
      id: nextId('expiring'),
      userId,
      name: body.name,
      categoryId: Number(body.categoryId),
      expireDate: fmtDate(body.expireDate),
      remark: body.remark || '',
      createTime: nowDateTime()
    }
    const list = coll('expiring', userId)
    list.push(item)
    setColl('expiring', userId, list)
    return expiringToView(item, userId)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('expiring', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('物品不存在')
    if (body.name != null) list[idx].name = body.name
    if (body.categoryId != null) list[idx].categoryId = Number(body.categoryId)
    if (body.expireDate != null) list[idx].expireDate = fmtDate(body.expireDate)
    if (body.remark != null) list[idx].remark = body.remark
    setColl('expiring', userId, list)
    return expiringToView(list[idx], userId)
  }
  if (method === 'delete' && id) {
    setColl('expiring', userId, coll('expiring', userId).filter((x) => x.id !== id))
    return null
  }
  if (method === 'delete' && segments[1] === 'expired') {
    const today = todayStr()
    setColl('expiring', userId, coll('expiring', userId).filter((x) => fmtDate(x.expireDate) >= today))
    return null
  }
  if (method === 'get' && segments[1] === 'list') {
    let list = coll('expiring', userId)
    if (q.categoryId) list = list.filter((x) => Number(x.categoryId) === Number(q.categoryId))
    list.sort((a, b) => parseDate(a.expireDate) - parseDate(b.expireDate))
    return list.map((x) => expiringToView(x, userId))
  }
  if (method === 'get' && segments[1] === 'stats') {
    const list = coll('expiring', userId)
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    let warningCount = 0
    let expiredCount = 0
    list.forEach((x) => {
      const t = parseDate(x.expireDate)
      if (!t) return
      const diff = Math.floor((t - today) / (1000 * 60 * 60 * 24))
      if (diff < 0) expiredCount++
      else if (diff <= 3) warningCount++
    })
    return { total: list.length, warningCount, expiredCount }
  }
  if (method === 'get' && segments[1] === 'urgent-count') {
    const days = Number(q.days) || 3
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    return coll('expiring', userId).filter((x) => {
      const t = parseDate(x.expireDate)
      if (!t) return false
      const diff = Math.floor((t - today) / (1000 * 60 * 60 * 24))
      return diff >= 0 && diff <= days
    }).length
  }
  fail('临期接口不支持')
}

/* ---------------------- 待办 ---------------------- */
function todoRoutes(method, segments, q, body, userId, id) {
  const toView = (t) => ({
    id: t.id,
    userId: t.userId,
    content: t.content,
    deadline: fmtDateTime(t.deadline),
    quadrant: t.quadrant == null ? null : Number(t.quadrant),
    isFinish: t.isFinish === 1 ? 1 : 0,
    createTime: fmtDateTime(t.createTime)
  })
  if (method === 'post' && segments[1] === 'add') {
    if (!body.content) fail('待办内容不能为空')
    const t = {
      id: nextId('todo'),
      userId,
      content: body.content,
      deadline: fmtDateTime(body.deadline),
      quadrant: body.quadrant == null ? null : Number(body.quadrant),
      isFinish: body.isFinish === 1 ? 1 : 0,
      createTime: nowDateTime()
    }
    const list = coll('todo', userId)
    list.push(t)
    setColl('todo', userId, list)
    return toView(t)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('todo', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('待办不存在')
    if (body.content != null) list[idx].content = body.content
    if (body.deadline != null) list[idx].deadline = fmtDateTime(body.deadline)
    if (body.quadrant != null) list[idx].quadrant = Number(body.quadrant)
    if (body.isFinish != null) list[idx].isFinish = body.isFinish ? 1 : 0
    setColl('todo', userId, list)
    return toView(list[idx])
  }
  if (method === 'delete' && id) {
    setColl('todo', userId, coll('todo', userId).filter((x) => x.id !== id))
    return null
  }
  if (method === 'delete' && segments[1] === 'finished') {
    setColl('todo', userId, coll('todo', userId).filter((x) => x.isFinish !== 1))
    return null
  }
  if (method === 'put' && segments[1] === 'finish' && segments[2]) {
    const finishId = Number(segments[2])
    const isFinish = Number(q.isFinish) === 1 ? 1 : 0
    const list = coll('todo', userId)
    const idx = list.findIndex((x) => x.id === finishId)
    if (idx < 0) fail('待办不存在')
    list[idx].isFinish = isFinish
    setColl('todo', userId, list)
    return null
  }
  if (method === 'get' && segments[1] === 'list') {
    let list = coll('todo', userId)
    if (q.isFinish != null) list = list.filter((x) => (x.isFinish ? 1 : 0) === Number(q.isFinish))
    if (q.quadrant != null && q.quadrant !== '') list = list.filter((x) => Number(x.quadrant) === Number(q.quadrant))
    list.sort((a, b) => (a.isFinish ? 1 : 0) - (b.isFinish ? 1 : 0) || parseDate(a.createTime) - parseDate(b.createTime))
    return list.map(toView)
  }
  if (method === 'get' && segments[1] === 'today') {
    const today = todayStr()
    return coll('todo', userId)
      .filter((x) => fmtDate(x.deadline) === today)
      .map(toView)
      .sort((a, b) => (a.isFinish ? 1 : 0) - (b.isFinish ? 1 : 0))
  }
  if (method === 'get' && segments[1] === 'week') {
    const now = new Date()
    const day = (now.getDay() + 6) % 7
    const ws = new Date(now)
    ws.setDate(now.getDate() - day)
    ws.setHours(0, 0, 0, 0)
    const we = new Date(ws)
    we.setDate(ws.getDate() + 6)
    we.setHours(23, 59, 59, 999)
    return coll('todo', userId)
      .filter((x) => {
        const t = parseDate(x.deadline)
        return t >= ws && t <= we
      })
      .map(toView)
      .sort((a, b) => (a.isFinish ? 1 : 0) - (b.isFinish ? 1 : 0))
  }
  if (method === 'get' && segments[1] === 'quadrant' && segments[2]) {
    const quadrantId = Number(segments[2])
    return coll('todo', userId)
      .filter((x) => Number(x.quadrant) === quadrantId)
      .map(toView)
      .sort((a, b) => (a.isFinish ? 1 : 0) - (b.isFinish ? 1 : 0))
  }
  if (method === 'get' && segments[1] === 'null-quadrant') {
    return coll('todo', userId)
      .filter((x) => x.quadrant == null)
      .map(toView)
      .sort((a, b) => (a.isFinish ? 1 : 0) - (b.isFinish ? 1 : 0))
  }
  if (method === 'get' && segments[1] === 'stats') {
    const list = coll('todo', userId).filter((x) => x.quadrant != null)
    const total = list.length
    const finished = list.filter((x) => x.isFinish === 1).length
    const rate = total > 0 ? Math.round((finished * 100 * 100) / total) / 100 : 0
    return {
      total,
      finished,
      unfinished: total - finished,
      completionRate: rate,
      quadrant1: list.filter((x) => Number(x.quadrant) === 1).length,
      quadrant2: list.filter((x) => Number(x.quadrant) === 2).length,
      quadrant3: list.filter((x) => Number(x.quadrant) === 3).length,
      quadrant4: list.filter((x) => Number(x.quadrant) === 4).length
    }
  }
  fail('待办接口不支持')
}

/* ---------------------- 收藏 ---------------------- */
function collectRoutes(method, segments, q, body, userId, id) {
  const toView = (c) => {
    const cat = findCategory(c.categoryId, userId)
    return {
      id: c.id,
      userId: c.userId,
      title: c.title,
      url: c.url || '',
      description: c.description || '',
      categoryId: c.categoryId,
      categoryName: cat ? cat.name : '',
      source: c.source || '',
      isTop: c.isTop === 1 ? 1 : 0,
      createTime: fmtDateTime(c.createTime)
    }
  }
  if (method === 'post' && segments[1] === 'add') {
    if (!body.title) fail('标题不能为空')
    const c = {
      id: nextId('collect'),
      userId,
      title: body.title,
      url: body.url || '',
      description: body.description || '',
      categoryId: body.categoryId ? Number(body.categoryId) : null,
      source: body.source || '',
      isTop: 0,
      createTime: nowDateTime()
    }
    const list = coll('collect', userId)
    list.push(c)
    setColl('collect', userId, list)
    return toView(c)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('collect', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('收藏不存在')
    if (body.title != null) list[idx].title = body.title
    if (body.url != null) list[idx].url = body.url
    if (body.description != null) list[idx].description = body.description
    if (body.categoryId != null) list[idx].categoryId = Number(body.categoryId)
    if (body.source != null) list[idx].source = body.source
    if (body.isTop != null) list[idx].isTop = body.isTop ? 1 : 0
    setColl('collect', userId, list)
    return toView(list[idx])
  }
  if (method === 'delete' && id) {
    setColl('collect', userId, coll('collect', userId).filter((x) => x.id !== id))
    return null
  }
  if (method === 'delete' && segments[1] === 'batch') {
    const ids = (Array.isArray(body) ? body : []).map(Number)
    setColl('collect', userId, coll('collect', userId).filter((x) => !ids.includes(x.id)))
    return null
  }
  if (method === 'get' && segments[1] === 'list') {
    let list = coll('collect', userId)
    if (q.categoryId) list = list.filter((x) => Number(x.categoryId) === Number(q.categoryId))
    if (q.keyword) {
      const kw = String(q.keyword).toLowerCase()
      list = list.filter(
        (x) => (x.title || '').toLowerCase().includes(kw) || (x.description || '').toLowerCase().includes(kw)
      )
    }
    list.sort((a, b) => (b.isTop ? 1 : 0) - (a.isTop ? 1 : 0) || parseDate(b.createTime) - parseDate(a.createTime))
    return list.map(toView)
  }
  if (method === 'get' && segments[1] === 'all') {
    let list = coll('collect', userId)
    list.sort((a, b) => (b.isTop ? 1 : 0) - (a.isTop ? 1 : 0) || parseDate(b.createTime) - parseDate(a.createTime))
    return list.map(toView)
  }
  if (method === 'get' && segments[1] === 'stats') {
    return { total: coll('collect', userId).length }
  }
  if (method === 'put' && segments[1] === 'top' && segments[2]) {
    const topId = Number(segments[2])
    const list = coll('collect', userId)
    const idx = list.findIndex((x) => x.id === topId)
    if (idx < 0) fail('收藏不存在')
    list[idx].isTop = 1
    setColl('collect', userId, list)
    return null
  }
  fail('收藏接口不支持')
}

/* ---------------------- 购物清单 ---------------------- */
function shoppingRoutes(method, segments, q, body, userId, id) {
  const toView = (s) => ({
    id: s.id,
    userId: s.userId,
    name: s.name,
    categoryId: s.categoryId ? Number(s.categoryId) : null,
    amount: s.amount || 1,
    price: s.price || 0,
    checked: s.checked === 1 ? 1 : 0,
    createTime: fmtDateTime(s.createTime)
  })
  if (method === 'post' && segments[1] === 'add') {
    if (!body.name) fail('物品名称不能为空')
    const s = {
      id: nextId('shopping'),
      userId,
      name: body.name,
      categoryId: body.categoryId ? Number(body.categoryId) : null,
      amount: body.amount || 1,
      price: Number(body.price) || 0,
      checked: 0,
      createTime: nowDateTime()
    }
    const list = coll('shopping', userId)
    list.push(s)
    setColl('shopping', userId, list)
    return toView(s)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('shopping', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('物品不存在')
    if (body.name != null) list[idx].name = body.name
    if (body.categoryId != null) list[idx].categoryId = Number(body.categoryId)
    if (body.amount != null) list[idx].amount = body.amount
    if (body.price != null) list[idx].price = Number(body.price)
    if (body.checked != null) list[idx].checked = body.checked ? 1 : 0
    setColl('shopping', userId, list)
    return toView(list[idx])
  }
  if (method === 'delete' && id) {
    setColl('shopping', userId, coll('shopping', userId).filter((x) => x.id !== id))
    return null
  }
  if (method === 'get' && segments[1] === 'list') {
    return coll('shopping', userId)
      .sort((a, b) => parseDate(b.createTime) - parseDate(a.createTime))
      .map(toView)
  }
  if (method === 'get' && segments[1] === 'category' && segments[2]) {
    const categoryId = Number(segments[2])
    return coll('shopping', userId)
      .filter((x) => Number(x.categoryId) === categoryId)
      .map(toView)
  }
  if (method === 'get' && segments[1] === 'checked') {
    return coll('shopping', userId)
      .filter((x) => x.checked === 1)
      .map(toView)
  }
  if (method === 'put' && segments[1] === 'check' && segments[2]) {
    const checkId = Number(segments[2])
    const list = coll('shopping', userId)
    const idx = list.findIndex((x) => x.id === checkId)
    if (idx < 0) fail('物品不存在')
    list[idx].checked = Number(q.checked) === 1 ? 1 : 0
    setColl('shopping', userId, list)
    return toView(list[idx])
  }
  if (method === 'put' && segments[1] === 'clear-checked') {
    setColl('shopping', userId, coll('shopping', userId).filter((x) => x.checked !== 1))
    return null
  }
  fail('购物接口不支持')
}

/* ---------------------- 周期任务 ---------------------- */
function recurringRoutes(method, segments, q, body, userId, id) {
  const toView = (r) => ({
    id: r.id,
    userId: r.userId,
    name: r.name,
    period: r.period,
    nextDate: fmtDate(r.nextDate),
    lastExecuted: r.lastExecuted ? fmtDate(r.lastExecuted) : null,
    isActive: r.isActive === 0 ? 0 : 1,
    createTime: fmtDateTime(r.createTime),
    updateTime: fmtDateTime(r.updateTime)
  })
  if (method === 'get' && segments[1] === 'list') {
    return coll('recurring', userId).map(toView)
  }
  if (method === 'get' && segments[1] === 'stats') {
    return { total: coll('recurring', userId).length }
  }
  if (method === 'get' && id) {
    const item = coll('recurring', userId).find((x) => x.id === id)
    if (!item) fail('任务不存在')
    return toView(item)
  }
  if (method === 'post' && segments[1] === 'add') {
    if (!body.name) fail('任务名称不能为空')
    if (!body.period) fail('周期不能为空')
    if (!body.nextDate) fail('下次执行日期不能为空')
    const r = {
      id: nextId('recurring'),
      userId,
      name: body.name,
      period: body.period,
      nextDate: fmtDate(body.nextDate),
      lastExecuted: null,
      isActive: body.isActive === 0 ? 0 : 1,
      createTime: nowDateTime(),
      updateTime: nowDateTime()
    }
    const list = coll('recurring', userId)
    list.push(r)
    setColl('recurring', userId, list)
    return toView(r)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('recurring', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('任务不存在')
    if (body.name != null) list[idx].name = body.name
    if (body.period != null) list[idx].period = body.period
    if (body.nextDate != null) list[idx].nextDate = fmtDate(body.nextDate)
    if (body.isActive != null) list[idx].isActive = body.isActive ? 1 : 0
    list[idx].updateTime = nowDateTime()
    setColl('recurring', userId, list)
    return toView(list[idx])
  }
  if (method === 'delete' && id) {
    setColl('recurring', userId, coll('recurring', userId).filter((x) => x.id !== id))
    return null
  }
  if (method === 'put' && segments[1] === 'execute' && segments[2]) {
    const executeId = Number(segments[2])
    const list = coll('recurring', userId)
    const idx = list.findIndex((x) => x.id === executeId)
    if (idx < 0) fail('任务不存在')
    list[idx].lastExecuted = todayStr()
    const nd = parseDate(list[idx].nextDate) || new Date()
    if (list[idx].period === 'daily') nd.setDate(nd.getDate() + 1)
    else if (list[idx].period === 'weekly') nd.setDate(nd.getDate() + 7)
    else if (list[idx].period === 'monthly') nd.setMonth(nd.getMonth() + 1)
    else if (list[idx].period === 'yearly') nd.setFullYear(nd.getFullYear() + 1)
    list[idx].nextDate = fmtDate(nd)
    list[idx].updateTime = nowDateTime()
    setColl('recurring', userId, list)
    return null
  }
  fail('周期任务接口不支持')
}

/* ---------------------- 倒计时 ---------------------- */
function countdownRoutes(method, segments, q, body, userId, id) {
  const toView = (c) => ({
    id: c.id,
    userId: c.userId,
    name: c.name,
    targetDate: fmtDate(c.targetDate),
    type: c.type || 'custom',
    remark: c.remark || '',
    createTime: fmtDateTime(c.createTime),
    updateTime: fmtDateTime(c.updateTime)
  })
  if (method === 'get' && segments[1] === 'list') {
    return coll('countdown', userId)
      .sort((a, b) => parseDate(a.targetDate) - parseDate(b.targetDate))
      .map(toView)
  }
  if (method === 'get' && segments[1] === 'list-with-days') {
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    return coll('countdown', userId)
      .sort((a, b) => parseDate(a.targetDate) - parseDate(b.targetDate))
      .map((c) => {
        const t = parseDate(c.targetDate)
        const daysLeft = t ? Math.floor((t - today) / (1000 * 60 * 60 * 24)) : 0
        return { ...toView(c), daysLeft }
      })
  }
  if (method === 'get' && id) {
    const item = coll('countdown', userId).find((x) => x.id === id)
    if (!item) fail('倒计时不存在')
    return toView(item)
  }
  if (method === 'post' && segments[1] === 'add') {
    if (!body.name) fail('事件名称不能为空')
    if (!body.targetDate) fail('目标日期不能为空')
    const c = {
      id: nextId('countdown'),
      userId,
      name: body.name,
      targetDate: fmtDate(body.targetDate),
      type: body.type || 'custom',
      remark: body.remark || '',
      createTime: nowDateTime(),
      updateTime: nowDateTime()
    }
    const list = coll('countdown', userId)
    list.push(c)
    setColl('countdown', userId, list)
    return toView(c)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('countdown', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('倒计时不存在')
    if (body.name != null) list[idx].name = body.name
    if (body.targetDate != null) list[idx].targetDate = fmtDate(body.targetDate)
    if (body.type != null) list[idx].type = body.type
    if (body.remark != null) list[idx].remark = body.remark
    list[idx].updateTime = nowDateTime()
    setColl('countdown', userId, list)
    return toView(list[idx])
  }
  if (method === 'delete' && id) {
    setColl('countdown', userId, coll('countdown', userId).filter((x) => x.id !== id))
    return null
  }
  fail('倒计时接口不支持')
}

/* ---------------------- 体检报告 ---------------------- */
function medicalExamRoutes(method, segments, q, body, userId, id) {
  const toView = (m) => ({
    id: m.id,
    userId: m.userId,
    title: m.title,
    examDate: fmtDate(m.examDate),
    hospital: m.hospital || '',
    summary: m.summary || '',
    followUpDate: m.followUpDate ? fmtDate(m.followUpDate) : null,
    filePath: m.filePath || '',
    fileName: m.fileName || '',
    fileType: m.fileType || '',
    createTime: fmtDateTime(m.createTime),
    updateTime: fmtDateTime(m.updateTime)
  })
  if (method === 'get' && segments[1] === 'list') {
    return coll('medicalExam', userId)
      .sort((a, b) => parseDate(b.examDate) - parseDate(a.examDate))
      .map(toView)
  }
  if (method === 'get' && id) {
    const item = coll('medicalExam', userId).find((x) => x.id === id)
    if (!item) fail('报告不存在')
    return toView(item)
  }
  if ((method === 'post' && segments[1] === 'add') || (method === 'post' && segments[1] === 'add-with-file')) {
    if (!body.title) fail('报告标题不能为空')
    const m = {
      id: nextId('medicalExam'),
      userId,
      title: body.title,
      examDate: fmtDate(body.examDate) || todayStr(),
      hospital: body.hospital || '',
      summary: body.summary || '',
      followUpDate: body.followUpDate ? fmtDate(body.followUpDate) : null,
      filePath: body.file || '',
      fileName: body.file_name || '',
      fileType: body.file_type || '',
      createTime: nowDateTime(),
      updateTime: nowDateTime()
    }
    const list = coll('medicalExam', userId)
    list.push(m)
    setColl('medicalExam', userId, list)
    return toView(m)
  }
  if ((method === 'put' && segments[1] === 'update') || (method === 'put' && segments[1] === 'update-with-file')) {
    const list = coll('medicalExam', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('报告不存在')
    if (body.title != null) list[idx].title = body.title
    if (body.examDate != null) list[idx].examDate = fmtDate(body.examDate)
    if (body.hospital != null) list[idx].hospital = body.hospital
    if (body.summary != null) list[idx].summary = body.summary
    if (body.followUpDate != null) list[idx].followUpDate = fmtDate(body.followUpDate)
    if (body.file) {
      list[idx].filePath = body.file
      list[idx].fileName = body.file_name || ''
      list[idx].fileType = body.file_type || ''
    }
    list[idx].updateTime = nowDateTime()
    setColl('medicalExam', userId, list)
    return toView(list[idx])
  }
  if (method === 'post' && segments[1] === 'upload') {
    return { fileName: body.file_name || '', filePath: body.file || '' }
  }
  if (method === 'delete' && id) {
    setColl('medicalExam', userId, coll('medicalExam', userId).filter((x) => x.id !== id))
    return null
  }
  fail('体检报告接口不支持')
}

/* ---------------------- 就医记录 ---------------------- */
function medicalRecordRoutes(method, segments, q, body, userId, id) {
  const toView = (m) => ({
    id: m.id,
    userId: m.userId,
    diagnosis: m.diagnosis,
    visitDate: fmtDate(m.visitDate),
    hospital: m.hospital || '',
    doctor: m.doctor || '',
    treatment: m.treatment || '',
    followUpDate: m.followUpDate ? fmtDate(m.followUpDate) : null,
    createTime: fmtDateTime(m.createTime),
    updateTime: fmtDateTime(m.updateTime)
  })
  if (method === 'get' && segments[1] === 'list') {
    return coll('medicalRecord', userId)
      .sort((a, b) => parseDate(b.visitDate) - parseDate(a.visitDate))
      .map(toView)
  }
  if (method === 'get' && id) {
    const item = coll('medicalRecord', userId).find((x) => x.id === id)
    if (!item) fail('记录不存在')
    return toView(item)
  }
  if (method === 'post' && segments[1] === 'add') {
    if (!body.diagnosis) fail('诊断结果不能为空')
    if (!body.visitDate) fail('就诊日期不能为空')
    const m = {
      id: nextId('medicalRecord'),
      userId,
      diagnosis: body.diagnosis,
      visitDate: fmtDate(body.visitDate),
      hospital: body.hospital || '',
      doctor: body.doctor || '',
      treatment: body.treatment || '',
      followUpDate: body.followUpDate ? fmtDate(body.followUpDate) : null,
      createTime: nowDateTime(),
      updateTime: nowDateTime()
    }
    const list = coll('medicalRecord', userId)
    list.push(m)
    setColl('medicalRecord', userId, list)
    return toView(m)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('medicalRecord', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('记录不存在')
    if (body.diagnosis != null) list[idx].diagnosis = body.diagnosis
    if (body.visitDate != null) list[idx].visitDate = fmtDate(body.visitDate)
    if (body.hospital != null) list[idx].hospital = body.hospital
    if (body.doctor != null) list[idx].doctor = body.doctor
    if (body.treatment != null) list[idx].treatment = body.treatment
    if (body.followUpDate != null) list[idx].followUpDate = fmtDate(body.followUpDate)
    list[idx].updateTime = nowDateTime()
    setColl('medicalRecord', userId, list)
    return toView(list[idx])
  }
  if (method === 'delete' && id) {
    setColl('medicalRecord', userId, coll('medicalRecord', userId).filter((x) => x.id !== id))
    return null
  }
  fail('就医记录接口不支持')
}

/* ---------------------- 生理期记录 ---------------------- */
function periodRoutes(method, segments, q, body, userId, id) {
  const toView = (p) => ({
    id: p.id,
    userId: p.userId,
    startDate: fmtDate(p.startDate),
    endDate: fmtDate(p.endDate),
    painLevel: p.painLevel || 'none',
    remark: p.remark || '',
    createTime: fmtDateTime(p.createTime),
    updateTime: fmtDateTime(p.updateTime)
  })
  if (method === 'get' && segments[1] === 'list') {
    return coll('period', userId)
      .sort((a, b) => parseDate(b.startDate) - parseDate(a.startDate))
      .map(toView)
  }
  if (method === 'get' && id) {
    const item = coll('period', userId).find((x) => x.id === id)
    if (!item) fail('记录不存在')
    return toView(item)
  }
  if (method === 'post' && segments[1] === 'add') {
    if (!body.startDate) fail('开始日期不能为空')
    if (!body.endDate) fail('结束日期不能为空')
    const p = {
      id: nextId('period'),
      userId,
      startDate: fmtDate(body.startDate),
      endDate: fmtDate(body.endDate),
      painLevel: body.painLevel || 'none',
      remark: body.remark || '',
      createTime: nowDateTime(),
      updateTime: nowDateTime()
    }
    const list = coll('period', userId)
    list.push(p)
    setColl('period', userId, list)
    return toView(p)
  }
  if (method === 'put' && segments[1] === 'update') {
    const list = coll('period', userId)
    const idx = list.findIndex((x) => x.id === Number(body.id))
    if (idx < 0) fail('记录不存在')
    if (body.startDate != null) list[idx].startDate = fmtDate(body.startDate)
    if (body.endDate != null) list[idx].endDate = fmtDate(body.endDate)
    if (body.painLevel != null) list[idx].painLevel = body.painLevel
    if (body.remark != null) list[idx].remark = body.remark
    list[idx].updateTime = nowDateTime()
    setColl('period', userId, list)
    return toView(list[idx])
  }
  if (method === 'delete' && id) {
    setColl('period', userId, coll('period', userId).filter((x) => x.id !== id))
    return null
  }
  fail('生理期接口不支持')
}

/* ---------------------- 健康打卡 ---------------------- */
function healthRoutes(method, segments, q, body, userId) {
  if (segments[1] === 'checkin' && segments[2] === 'item') {
    const sub = segments[3]
    if (method === 'post' && sub === 'save') {
      if (!body.name) fail('打卡项目名称不能为空')
      const item = {
        id: nextId('checkinItem'),
        userId,
        name: body.name,
        icon: body.icon || 'CircleCheck',
        color: body.color || '#6B5A7C',
        sortOrder: body.sortOrder || 0,
        isActive: body.isActive === 0 ? 0 : 1,
        createTime: nowDateTime()
      }
      const list = coll('checkinItem', userId)
      list.push(item)
      setColl('checkinItem', userId, list)
      return item
    }
    if (method === 'put' && sub === 'update') {
      const list = coll('checkinItem', userId)
      const idx = list.findIndex((x) => x.id === Number(body.id))
      if (idx < 0) fail('打卡项目不存在')
      if (body.name != null) list[idx].name = body.name
      if (body.icon != null) list[idx].icon = body.icon
      if (body.color != null) list[idx].color = body.color
      if (body.sortOrder != null) list[idx].sortOrder = body.sortOrder
      if (body.isActive != null) list[idx].isActive = body.isActive ? 1 : 0
      setColl('checkinItem', userId, list)
      return list[idx]
    }
    if (method === 'delete' && sub) {
      const delId = Number(sub)
      setColl('checkinItem', userId, coll('checkinItem', userId).filter((x) => x.id !== delId))
      setColl('checkinRecord', userId, coll('checkinRecord', userId).filter((r) => r.itemId !== delId))
      return null
    }
    if (method === 'get' && sub === 'list') {
      ensureUserCheckinItems(userId)
      return coll('checkinItem', userId).filter((x) => x.isActive !== 0)
    }
    if (method === 'get' && sub === 'all') {
      ensureUserCheckinItems(userId)
      return coll('checkinItem', userId)
    }
    if (method === 'get' && sub) {
      const item = coll('checkinItem', userId).find((x) => x.id === Number(sub))
      if (!item) fail('打卡项目不存在')
      return item
    }
    fail('健康打卡项接口不支持')
  }

  const sub = segments[2]
  ensureUserCheckinItems(userId)
  const records = coll('checkinRecord', userId)
  const items = coll('checkinItem', userId)

  if (method === 'post' && sub === 'save') {
    const date = fmtDate(body.checkinDate) || todayStr()
    const recs = Array.isArray(body.records) ? body.records : []
    const remaining = records.filter((r) => r.checkinDate !== date)
    recs.forEach((rec) => {
      const item = items.find((i) => i.id === Number(rec.itemId))
      remaining.push({
        id: nextId('checkinRecord'),
        userId,
        checkinDate: date,
        itemId: Number(rec.itemId),
        itemName: item ? item.name : '',
        checked: rec.checked ? 1 : 0
      })
    })
    setColl('checkinRecord', userId, remaining)
    return null
  }
  if (method === 'get' && sub === 'date' && segments[3]) {
    const date = segments[3]
    const dayRecs = records.filter((r) => r.checkinDate === date)
    return {
      checkinDate: date,
      records: dayRecs.map((r) => ({ itemId: r.itemId, checked: r.checked }))
    }
  }
  if (method === 'get' && sub === 'month' && segments[3] && segments[4]) {
    const y = Number(segments[3])
    const m = Number(segments[4])
    const inMonth = records.filter((r) => {
      const d = parseDate(r.checkinDate)
      return d && d.getFullYear() === y && d.getMonth() + 1 === m
    })
    const byDate = {}
    inMonth.forEach((r) => {
      byDate[r.checkinDate] = byDate[r.checkinDate] || []
      byDate[r.checkinDate].push({ itemId: r.itemId, checked: r.checked })
    })
    return Object.keys(byDate).map((k) => ({ checkinDate: k, records: byDate[k] }))
  }
  if (method === 'get' && sub === 'recent' && segments[3]) {
    const days = Number(segments[3]) || 30
    const cutoff = new Date()
    cutoff.setHours(0, 0, 0, 0)
    cutoff.setDate(cutoff.getDate() - days)
    const recent = records.filter((r) => parseDate(r.checkinDate) >= cutoff)
    const byDate = {}
    recent.forEach((r) => {
      byDate[r.checkinDate] = byDate[r.checkinDate] || []
      byDate[r.checkinDate].push({ itemId: r.itemId, checked: r.checked })
    })
    return Object.keys(byDate).map((k) => ({ checkinDate: k, records: byDate[k] }))
  }
  if (method === 'get' && sub === 'stats') {
    return checkinStatsFor(userId)
  }
  fail('健康打卡接口不支持')
}

/* ============================ 对外请求入口 ============================ */

export async function localRequest(method, url, options = {}) {
  await ensureSeed()
  try {
    const [pathPart, queryPart] = String(url).split('?')
    const segments = pathPart.split('/').filter(Boolean)
    const q = { ...(options.params || {}) }
    if (queryPart) {
      for (const [k, v] of new URLSearchParams(queryPart).entries()) q[k] = v
    }
    let body = options.data
    if (typeof FormData !== 'undefined' && body instanceof FormData) {
      body = Object.fromEntries(body.entries())
      for (const [k, v] of options.data.entries()) {
        if (v && typeof v === 'object' && typeof File !== 'undefined' && v instanceof File) {
          const dataUrl = await fileToDataUrl(v)
          body[k] = dataUrl
          body[k + '_name'] = v.name
          body[k + '_type'] = v.type
        }
      }
    }
    const m = String(method || 'get').toLowerCase()
    return await route(m, segments, q, body)
  } catch (e) {
    const msg = e && e.message ? e.message : '请求失败'
    throw new Error(msg)
  }
}