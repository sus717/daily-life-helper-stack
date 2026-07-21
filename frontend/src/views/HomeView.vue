<template>
  <div class="home-container">
    <div class="welcome-section">
      <div class="welcome-card">
        <div class="welcome-main">
          <h2 class="welcome-title">
            <el-icon class="welcome-icon"><Sunny /></el-icon>
            欢迎回来！
          </h2>
          <p class="welcome-date">{{ currentDate }}</p>
          <p class="welcome-desc">管理您的日常收支、待办事项、临期物品和生活收藏</p>
        </div>
        <div class="weather-section" v-if="weatherData">
          <div class="weather-icon">
            <span v-if="weatherData.icon === 'rainy'" class="weather-emoji">🌧️</span>
            <span v-else-if="weatherData.icon === 'cloudy'" class="weather-emoji">☁️</span>
            <span v-else-if="weatherData.icon === 'sunny'" class="weather-emoji">☀️</span>
            <span v-else class="weather-emoji">☀️</span>
          </div>
          <div class="weather-info">
            <p class="weather-location">{{ weatherData.location }}</p>
            <p class="weather-temp">{{ weatherData.temp }}°C</p>
            <p class="weather-desc">{{ weatherData.desc }}</p>
          </div>
          <div v-if="weatherData.rainAlert" class="rain-alert">
            <el-icon><Bell /></el-icon>
            <span>今天会下雨，记得带伞哦！</span>
          </div>
          <div v-if="weatherData.temp >= 32" class="heat-alert">
            <el-icon><Sunny /></el-icon>
            <span>高温预警，做好防晒！</span>
          </div>
          <div v-if="weatherData.temp <= 15" class="cold-alert">
            <el-icon><Bell /></el-icon>
            <span>天气较冷，注意保暖！</span>
          </div>
        </div>
      </div>
      <div class="daily-quote" v-if="dailyQuote">
        <el-icon class="quote-icon"><ChatLineRound /></el-icon>
        <p class="quote-text">{{ dailyQuote }}</p>
      </div>
      
      <div class="expiring-warning" v-if="expiringStats.warningCount > 0 || expiringStats.expiredCount > 0">
        <div class="warning-card" :class="{ 'urgent-warning': urgentExpiringCount > 0 }">
          <el-icon class="warning-icon"><Bell /></el-icon>
          <div class="warning-content">
            <p class="warning-title">临期提醒</p>
            <p class="warning-desc">
              <span v-if="urgentExpiringCount > 0" class="urgent-text">⚠ 有 {{ urgentExpiringCount }} 件物品3天内即将过期！</span>
              <span v-if="expiringStats.expiredCount > 0" class="expired-text"> {{ expiringStats.expiredCount }} 件物品已过期</span>
              <span v-if="expiringStats.warningCount > 0 && urgentExpiringCount === 0 && expiringStats.expiredCount === 0">您有 {{ expiringStats.warningCount }} 件物品即将过期</span>
            </p>
          </div>
          <el-button type="primary" @click="$router.push('/expiring')">查看详情</el-button>
        </div>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-card income-card">
        <div class="stat-icon">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-label">本月收入</p>
          <p class="stat-value">¥{{ formatMoney(stats.income) }}</p>
        </div>
      </div>

      <div class="stat-card expense-card">
        <div class="stat-icon">
          <el-icon><Wallet /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-label">本月支出</p>
          <p class="stat-value">¥{{ formatMoney(stats.expense) }}</p>
        </div>
      </div>

      <div class="stat-card balance-card">
        <div class="stat-icon">
          <el-icon><CreditCard /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-label">本月结余</p>
          <p class="stat-value" :class="{ 'text-red': stats.balance < 0 }">¥{{ formatMoney(stats.balance) }}</p>
        </div>
      </div>

      <div class="stat-card todo-card">
        <div class="stat-icon">
          <el-icon><List /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-label">待办进度</p>
          <p class="stat-value">{{ todoStats.completionRate }}%</p>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: todoStats.completionRate + '%' }"></div>
          </div>
        </div>
      </div>
    </div>

    <div class="quick-actions">
      <div class="section-header">
        <div class="section-title">快速入口</div>
      </div>
      <div class="action-grid">
        <div class="action-card" @click="$router.push('/health')">
          <div class="action-icon-wrap health-icon">
            <el-icon class="action-icon"><FirstAidKit /></el-icon>
          </div>
          <span>健康管理</span>
        </div>
        <div class="action-card" @click="$router.push('/bill')">
          <div class="action-icon-wrap bill-icon">
            <el-icon class="action-icon"><Wallet /></el-icon>
          </div>
          <span>收支记账</span>
        </div>
        <div class="action-card" @click="$router.push('/todo')">
          <div class="action-icon-wrap todo-icon">
            <el-icon class="action-icon"><List /></el-icon>
          </div>
          <span>待办日程</span>
        </div>
        <div class="action-card" @click="$router.push('/expiring')">
          <div class="action-icon-wrap expiring-icon">
            <el-icon class="action-icon"><Clock /></el-icon>
          </div>
          <span>临期管理</span>
        </div>
        <div class="action-card" @click="$router.push('/collect')">
          <div class="action-icon-wrap collect-icon">
            <el-icon class="action-icon"><Star /></el-icon>
          </div>
          <span>生活收藏</span>
        </div>
      </div>
    </div>

    <div class="recent-section">
      <div class="section-header">
        <div class="section-title">最近动态</div>
      </div>

      <div class="dynamic-modules">
        <div class="module-card" v-if="recentBills.length > 0">
          <div class="module-header">
            <el-icon class="module-icon"><Wallet /></el-icon>
            <span class="module-title">最近收支</span>
            <el-button type="text" size="small" @click="$router.push('/bill')">查看全部</el-button>
          </div>
          <div class="module-list">
            <div class="module-item" v-for="item in recentBills" :key="item.id">
              <el-icon :class="['item-icon', item.type === '收入' ? 'text-green' : 'text-red']">
                <ArrowUp v-if="item.type === '收入'" />
                <ArrowDown v-else />
              </el-icon>
              <div class="item-info">
                <span class="item-category">{{ item.parentCategoryName }} {{ item.categoryName }}</span>
                <span class="item-remark">{{ item.remark || '记账' }}</span>
              </div>
              <span :class="['item-amount', item.type === '收入' ? 'text-green' : 'text-red']">
                {{ item.type === '收入' ? '+' : '-' }}¥{{ formatMoney(item.money) }}
              </span>
            </div>
          </div>
        </div>

        <div class="module-card" v-if="urgentTodos.length > 0">
          <div class="module-header">
            <el-icon class="module-icon"><List /></el-icon>
            <span class="module-title">待办提醒</span>
            <el-button type="text" size="small" @click="$router.push('/todo')">查看全部</el-button>
          </div>
          <div class="module-list">
            <div class="module-item" v-for="item in urgentTodos" :key="item.id">
              <el-icon class="item-icon text-gray"><List /></el-icon>
              <div class="item-info">
                <span class="item-category">{{ item.content }}</span>
                <span class="item-remark">{{ formatTime(item.deadline) }}</span>
              </div>
              <span :class="['countdown', getTodoCountdownClass(item.deadline)]">
                {{ getTodoCountdown(item.deadline) }}
              </span>
            </div>
          </div>
        </div>

        <div class="module-card" v-if="expiredItems.length > 0">
          <div class="module-header">
            <el-icon class="module-icon"><Clock /></el-icon>
            <span class="module-title">临期物品</span>
            <el-button type="text" size="small" @click="$router.push('/expiring')">查看全部</el-button>
          </div>
          <div class="module-list">
            <div class="module-item" v-for="item in expiredItems" :key="item.id">
              <el-icon class="item-icon text-red"><Clock /></el-icon>
              <div class="item-info">
                <span class="item-category">{{ item.name }}</span>
                <span class="item-remark expired-text">已过期，请舍弃</span>
              </div>
            </div>
          </div>
        </div>

        <div class="module-card" v-if="recentCollects.length > 0">
          <div class="module-header">
            <el-icon class="module-icon"><Star /></el-icon>
            <span class="module-title">生活收藏</span>
            <el-button type="text" size="small" @click="$router.push('/collect')">查看全部</el-button>
          </div>
          <div class="module-list">
            <div class="module-item" v-for="item in recentCollects" :key="item.id">
              <el-icon class="item-icon text-gray"><Star /></el-icon>
              <div class="item-info">
                <span class="item-category">{{ item.title }}</span>
                <span class="item-remark">{{ formatActivityTime(item.createTime) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="empty-state" v-if="recentBills.length === 0 && urgentTodos.length === 0 && expiredItems.length === 0 && recentCollects.length === 0">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>近日暂无动态</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { Sunny, TrendCharts, Wallet, CreditCard, List, Clock, Star, ArrowUp, ArrowDown, Bell, Document, FirstAidKit } from '@element-plus/icons-vue'
import { billApi, todoApi, expiringApi, collectApi } from '../api/api'

const stats = ref({ income: 0, expense: 0, balance: 0 })
const todoStats = ref({ completionRate: 0 })
const expiringStats = ref({ warningCount: 0, expiredCount: 0 })
const urgentExpiringCount = ref(0)

const recentBills = ref([])
const urgentTodos = ref([])
const expiredItems = ref([])
const recentCollects = ref([])

const weatherData = ref(null)
const dailyQuote = ref('')

const currentDate = computed(() => {
  const now = new Date()
  const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
  return now.toLocaleDateString('zh-CN', options)
})

const formatMoney = (value) => {
  return Number(value).toFixed(2)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const fetchStats = async () => {
  try {
    const [billResult, todoResult, expiringResult, urgentResult] = await Promise.all([
      billApi.stats(),
      todoApi.stats(),
      expiringApi.stats(),
      expiringApi.urgentCount(3)
    ])
    stats.value = billResult
    todoStats.value = todoResult
    expiringStats.value = expiringResult
    urgentExpiringCount.value = urgentResult
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const fetchRecentBills = async () => {
  try {
    const allBills = await billApi.list({})
    const threeDaysAgo = new Date()
    threeDaysAgo.setDate(threeDaysAgo.getDate() - 3)
    
    recentBills.value = allBills
      .filter(bill => {
        const billTime = new Date(bill.createTime)
        return billTime >= threeDaysAgo
      })
      .sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      .slice(0, 5)
  } catch (error) {
    console.error('获取最近账单失败:', error)
  }
}

const fetchUrgentTodos = async () => {
  try {
    const allTodos = await todoApi.list({})
    urgentTodos.value = allTodos
      .filter(todo => todo.isFinish !== 1 && todo.quadrant !== null && todo.quadrant !== undefined)
      .sort((a, b) => {
        const deadlineA = a.deadline ? new Date(a.deadline).getTime() : Infinity
        const deadlineB = b.deadline ? new Date(b.deadline).getTime() : Infinity
        return deadlineA - deadlineB
      })
      .slice(0, 3)
  } catch (error) {
    console.error('获取待办失败:', error)
  }
}

const fetchExpiredItems = async () => {
  try {
    const allExpirings = await expiringApi.list({})
    expiredItems.value = allExpirings
      .filter(exp => exp.status === 'expired')
      .slice(0, 3)
  } catch (error) {
    console.error('获取临期物品失败:', error)
  }
}

const fetchRecentCollects = async () => {
  try {
    const allCollects = await collectApi.list({})
    const threeDaysAgo = new Date()
    threeDaysAgo.setDate(threeDaysAgo.getDate() - 3)
    
    recentCollects.value = allCollects
      .filter(collect => {
        const collectTime = new Date(collect.createTime)
        return collectTime >= threeDaysAgo
      })
      .sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      .slice(0, 3)
  } catch (error) {
    console.error('获取收藏失败:', error)
  }
}

const formatActivityTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(hours / 24)
  
  if (days > 0) {
    return `${days}天前`
  } else if (hours > 0) {
    return `${hours}小时前`
  } else {
    const minutes = Math.floor(diff / (1000 * 60))
    return minutes > 0 ? `${minutes}分钟前` : '刚刚'
  }
}

const getTodoCountdown = (deadline) => {
  if (!deadline) return ''
  const now = new Date()
  const target = new Date(deadline)
  const diff = target - now
  
  if (diff <= 0) return '已过期'
  
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60))
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
  
  if (days > 0) {
    return `${days}天${hours}小时`
  } else if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  } else {
    return `${minutes}分钟`
  }
}

const getTodoCountdownClass = (deadline) => {
  if (!deadline) return ''
  const now = new Date()
  const target = new Date(deadline)
  const diffHours = (target - now) / (1000 * 60 * 60)
  
  if (diffHours <= 0) return 'countdown-expired'
  if (diffHours <= 12) return 'countdown-urgent'
  if (diffHours <= 24) return 'countdown-warning'
  return ''
}

const quotes = [
  '今天也要元气满满哦！',
  '每一个小进步都值得庆祝！',
  '生活明朗，万物可爱。',
  '做自己喜欢的事，每天都是好日子。',
  '微笑是最好的化妆品。',
  '今日份的努力，是为了明日的光芒。',
  '相信自己，你比想象中更强大。',
  '每一天都是新的开始，加油！',
  '生活不会亏待努力的人。',
  '保持热爱，奔赴山海。',
  '把日子过成自己喜欢的样子。',
  '心怀阳光，一路芬芳。'
]

const fetchWeather = () => {
  const today = new Date().getDate()
  const weatherOptions = [
    { temp: 32, desc: '多云', icon: 'cloudy', rainAlert: false },
    { temp: 30, desc: '晴朗', icon: 'sunny', rainAlert: false },
    { temp: 31, desc: '小雨', icon: 'rainy', rainAlert: true },
    { temp: 29, desc: '阴', icon: 'cloudy', rainAlert: false },
    { temp: 33, desc: '晴朗', icon: 'sunny', rainAlert: false },
    { temp: 30, desc: '多云', icon: 'cloudy', rainAlert: false },
    { temp: 28, desc: '阵雨', icon: 'rainy', rainAlert: true },
    { temp: 26, desc: '阴天', icon: 'cloudy', rainAlert: false },
    { temp: 24, desc: '晴转多云', icon: 'sunny', rainAlert: false },
    { temp: 22, desc: '小雨转晴', icon: 'rainy', rainAlert: true },
    { temp: 20, desc: '阴', icon: 'cloudy', rainAlert: false },
    { temp: 18, desc: '晴朗', icon: 'sunny', rainAlert: false }
  ]
  const baseWeather = weatherOptions[today % weatherOptions.length]
  
  weatherData.value = {
    location: '定位中...',
    temp: baseWeather.temp,
    desc: baseWeather.desc,
    icon: baseWeather.icon,
    rainAlert: baseWeather.rainAlert
  }
  
  fetchLocationWeather()
}

const fetchWithTimeout = async (url, options = {}, timeout = 2000) => {
  const controller = new AbortController()
  const timeoutId = setTimeout(() => controller.abort(), timeout)
  
  try {
    const response = await fetch(url, { ...options, signal: controller.signal })
    return response
  } finally {
    clearTimeout(timeoutId)
  }
}

const fetchLocationWeather = async () => {
  // 反向地理编码：经纬度 -> 中文城市名（BigDataCloud 免费、无需 key、支持 CORS）
  const reverseGeocode = async (lat, lon) => {
    try {
      const r = await fetchWithTimeout(
        `https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=${lat}&longitude=${lon}&localityLanguage=zh`,
        {}, 2500
      )
      if (!r.ok) throw new Error('HTTP ' + r.status)
      const d = await r.json()
      const name = d.city || d.locality || d.principalSubdivision || ''
      return name.replace(/市$/, '') || ''
    } catch (e) {
      console.warn('反向地理编码失败:', e.message)
      return ''
    }
  }

  let lat = null, lon = null, city = ''

  // 1) 优先浏览器 GPS 定位（最准确：在海口就拿海口经纬度，不依赖任何外部服务）
  if ('geolocation' in navigator) {
    try {
      const position = await new Promise((resolve, reject) => {
        navigator.geolocation.getCurrentPosition(resolve, reject, {
          timeout: 8000,
          maximumAge: 60000,
          enableHighAccuracy: true
        })
      })
      lat = position.coords.latitude
      lon = position.coords.longitude
    } catch (e) {
      console.warn('GPS 定位失败或被拒绝:', e.message)
    }
  }

  // 2) 降级：IP 定位（ipapi.co 免费、真正支持 HTTPS 与 CORS）
  if (lat == null || lon == null) {
    try {
      const r = await fetchWithTimeout('https://ipapi.co/json/', {}, 3000)
      if (!r.ok) throw new Error('HTTP ' + r.status)
      const d = await r.json()
      if (d && d.latitude != null && d.longitude != null) {
        lat = d.latitude
        lon = d.longitude
      }
    } catch (e) {
      console.warn('IP 定位失败:', e.message)
    }
  }

  // 3) 用经纬度反查中文城市名（GPS / IP 两条路径都走这里，保证城市名一致）
  if ((lat != null && lon != null) && !city) {
    city = await reverseGeocode(lat, lon)
  }

  // 4) 兜底：实在定位不到才用福州
  if (lat == null || lon == null) {
    lat = 26.08
    lon = 119.3
    city = '福州'
  }

  updateWeatherLocation(city || '当前位置')
  await fetchRealWeather(lat, lon)
  console.log('定位完成:', city, lat, lon)
}

const fetchRealWeather = async (lat, lon) => {
  try {
    const url = `https://api.open-meteo.com/v1/forecast?latitude=${lat}&longitude=${lon}&current_weather=true`
    const response = await fetchWithTimeout(url, {}, 3000)
    if (!response.ok) throw new Error(`HTTP ${response.status}`)
    const data = await response.json()
    const cw = data.current_weather
    if (!cw) return
    const parsed = parseWeatherCode(cw.weathercode)
    weatherData.value = {
      location: weatherData.value?.location || '',
      temp: Math.round(cw.temperature),
      desc: parsed.desc,
      icon: parsed.icon,
      rainAlert: parsed.icon === 'rainy'
    }
  } catch (error) {
    console.warn('获取真实天气失败:', error.message)
  }
}

const parseWeatherCode = (code) => {
  if (code === 0) return { icon: 'sunny', desc: '晴朗' }
  if ([1, 2].includes(code)) return { icon: 'cloudy', desc: '多云' }
  if (code === 3) return { icon: 'cloudy', desc: '阴天' }
  if ([45, 48].includes(code)) return { icon: 'cloudy', desc: '雾' }
  if ([51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99].includes(code)) {
    return { icon: 'rainy', desc: '雨' }
  }
  if ([71, 73, 75, 77, 85, 86].includes(code)) return { icon: 'cloudy', desc: '雪' }
  return { icon: 'sunny', desc: '晴' }
}

const updateWeatherLocation = (location) => {
  if (weatherData.value) {
    weatherData.value.location = location
  }
}

const fetchDailyQuote = () => {
  const today = new Date().getDate()
  dailyQuote.value = quotes[today % quotes.length]
}

onMounted(() => {
  fetchStats()
  fetchRecentBills()
  fetchUrgentTodos()
  fetchExpiredItems()
  fetchRecentCollects()
  fetchWeather()
  fetchDailyQuote()
})
</script>

<style scoped>
.home-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px;
  background: linear-gradient(180deg, #FFF9F0 0%, #FFFBF5 100%);
  min-height: calc(100vh - 80px);
}

.welcome-section {
  margin-bottom: 4px;
}

.welcome-card {
  background: #FFFFFF;
  border-radius: 18px;
  padding: 32px 36px;
  box-shadow: 0 4px 20px rgba(212, 181, 160, 0.08);
  border: 1px solid rgba(212, 181, 160, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.welcome-main {
  flex: 1;
}

.welcome-title {
  font-size: 30px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 12px;
  color: #4A4039;
}

.welcome-icon {
  font-size: 36px;
  color: #F5A623;
  filter: drop-shadow(0 2px 4px rgba(245, 166, 35, 0.2));
}

.welcome-date {
  font-size: 16px;
  color: #6D635A;
  margin-bottom: 8px;
  font-weight: 500;
}

.welcome-desc {
  font-size: 14px;
  color: #998F83;
}

.weather-section {
  text-align: center;
  padding-left: 32px;
  border-left: 1px solid rgba(212, 181, 160, 0.15);
}

.weather-icon {
  font-size: 40px;
  color: #F5A623;
  margin-bottom: 10px;
  filter: drop-shadow(0 2px 6px rgba(245, 166, 35, 0.15));
}

.weather-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.weather-location {
  font-size: 13px;
  color: #998F83;
}

.weather-temp {
  font-size: 28px;
  font-weight: 600;
  color: #4A4039;
}

.weather-desc {
  font-size: 12px;
  color: #998F83;
}

.rain-alert {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-top: 12px;
  padding: 8px 14px;
  background: rgba(100, 149, 237, 0.12);
  border-radius: 20px;
  font-size: 12px;
  color: #4A90D9;
}

.daily-quote {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
  padding: 16px 24px;
  background: linear-gradient(135deg, rgba(243, 232, 242, 0.6) 0%, rgba(232, 213, 196, 0.2) 100%);
  border-radius: 16px;
  border: 1px solid rgba(243, 232, 242, 0.3);
}

.quote-icon {
  font-size: 20px;
  color: #B8A0C4;
}

.quote-text {
  font-size: 15px;
  color: #6B5B6E;
  font-style: italic;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  background: #FFFFFF;
  border-radius: 18px;
  padding: 28px 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 4px 16px rgba(212, 181, 160, 0.06);
  border: 1px solid rgba(212, 181, 160, 0.08);
  transition: all 0.25s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(212, 181, 160, 0.12);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.income-card .stat-icon {
  background: linear-gradient(135deg, rgba(155, 215, 155, 0.3) 0%, rgba(107, 196, 107, 0.15) 100%);
  color: #6BC46B;
}

.expense-card .stat-icon {
  background: linear-gradient(135deg, rgba(240, 155, 155, 0.3) 0%, rgba(224, 112, 112, 0.15) 100%);
  color: #E07070;
}

.balance-card .stat-icon {
  background: linear-gradient(135deg, rgba(155, 180, 220, 0.3) 0%, rgba(107, 138, 196, 0.15) 100%);
  color: #6B8AC4;
}

.todo-card .stat-icon {
  background: linear-gradient(135deg, rgba(232, 213, 196, 0.4) 0%, rgba(196, 154, 124, 0.2) 100%);
  color: #C49A7C;
}

.stat-content {
  flex: 1;
}

.stat-label {
  font-size: 13px;
  color: #998F83;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #4A4039;
}

.text-red {
  color: #E07070;
}

.text-green {
  color: #6BC46B;
}

.text-gray {
  color: #998F83;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: rgba(232, 213, 196, 0.3);
  border-radius: 4px;
  margin-top: 10px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #B8A0C4 0%, #D4B5A0 100%);
  border-radius: 4px;
  transition: width 0.5s ease;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #4A4039;
  margin-bottom: 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.quick-actions {
  background: linear-gradient(135deg, #FFFFFF 0%, #FFF9F5 100%);
  border-radius: 20px;
  padding: 28px 32px;
  box-shadow: 0 6px 24px rgba(212, 181, 160, 0.1);
  border: 2px solid rgba(212, 181, 160, 0.15);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 18px;
}

.action-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 28px 16px;
  background: #FFFFFF;
  border-radius: 16px;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(212, 181, 160, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 2px solid transparent;
}

.action-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(212, 181, 160, 0.18);
  border-color: rgba(212, 181, 160, 0.25);
}

.action-icon-wrap {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.health-icon {
  background: linear-gradient(135deg, rgba(220, 53, 69, 0.15) 0%, rgba(220, 53, 69, 0.05) 100%);
}

.health-icon .action-icon {
  color: #DC3545;
  font-size: 32px;
}

.bill-icon {
  background: linear-gradient(135deg, rgba(107, 196, 107, 0.15) 0%, rgba(107, 196, 107, 0.05) 100%);
}

.bill-icon .action-icon {
  color: #6BC46B;
  font-size: 32px;
}

.todo-icon {
  background: linear-gradient(135deg, rgba(155, 180, 220, 0.15) 0%, rgba(107, 138, 196, 0.05) 100%);
}

.todo-icon .action-icon {
  color: #6B8AC4;
  font-size: 32px;
}

.expiring-icon {
  background: linear-gradient(135deg, rgba(245, 166, 35, 0.15) 0%, rgba(245, 166, 35, 0.05) 100%);
}

.expiring-icon .action-icon {
  color: #F5A623;
  font-size: 32px;
}

.collect-icon {
  background: linear-gradient(135deg, rgba(184, 160, 196, 0.15) 0%, rgba(184, 160, 196, 0.05) 100%);
}

.collect-icon .action-icon {
  color: #B8A0C4;
  font-size: 32px;
}

.action-card:hover .action-icon-wrap {
  transform: scale(1.08);
}

.action-card span {
  font-size: 14px;
  color: #4A4039;
  font-weight: 600;
}

.recent-section {
  background: #FFFFFF;
  border-radius: 18px;
  padding: 30px;
  box-shadow: 0 4px 16px rgba(212, 181, 160, 0.06);
  border: 1px solid rgba(212, 181, 160, 0.08);
}

.dynamic-modules {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.module-card {
  background: linear-gradient(135deg, rgba(243, 232, 242, 0.4) 0%, rgba(232, 213, 196, 0.15) 100%);
  border-radius: 16px;
  padding: 22px;
  border: 1px solid rgba(243, 232, 242, 0.3);
}

.module-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.module-icon {
  font-size: 18px;
  color: #B8A0C4;
}

.module-title {
  font-size: 15px;
  font-weight: 600;
  color: #4A4039;
}

.module-list {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.module-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 16px 14px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 12px;
  transition: all 0.25s ease;
  border-bottom: 1px solid rgba(212, 181, 160, 0.1);
}

.module-item:last-child {
  border-bottom: none;
}

.module-item:hover {
  background: rgba(232, 213, 196, 0.25);
  transform: translateX(4px);
}

.item-icon {
  font-size: 20px;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.item-category {
  font-size: 14px;
  font-weight: 500;
  color: #4A4039;
}

.item-remark {
  font-size: 12px;
  color: #998F83;
}

.item-amount {
  font-size: 17px;
  font-weight: 600;
}

.item-amount.income {
  color: #6BC46B;
}

.item-amount.expense {
  color: #E07070;
}

.item-time {
  font-size: 11px;
  color: #998F83;
}

.expand-hint {
  text-align: center;
  padding: 14px 0;
  margin-top: 10px;
}

.expand-btn {
  color: #B8A0C4;
  font-size: 13px;
  cursor: pointer;
  transition: color 0.2s ease;
}

.expand-btn:hover {
  color: #9B7FA5;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 45px 20px;
  color: #998F83;
  gap: 12px;
}

.empty-icon {
  font-size: 52px;
  color: #D4B5A0;
  opacity: 0.6;
}

.empty-text {
  font-size: 14px;
  color: #998F83;
}

.countdown {
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 500;
  background: rgba(212, 181, 160, 0.2);
  color: #8B7A6B;
}

.countdown-warning {
  background: rgba(255, 200, 100, 0.25);
  color: #C49A4C;
}

.countdown-urgent {
  background: rgba(240, 155, 155, 0.35);
  color: #E05050;
  animation: pulse 1.5s ease-in-out infinite;
}

.countdown-expired {
  background: rgba(200, 100, 100, 0.25);
  color: #C44848;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.65;
    transform: scale(1.05);
  }
}

.expiring-warning {
  margin-top: 6px;
}

.warning-card {
  background: linear-gradient(135deg, #FFF3E6 0%, #FFE0C8 100%);
  border-radius: 16px;
  padding: 22px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid rgba(212, 181, 160, 0.2);
}

.warning-icon {
  font-size: 30px;
  color: #C47D5C;
}

.warning-content {
  flex: 1;
}

.warning-title {
  font-size: 16px;
  font-weight: 600;
  color: #C47D5C;
  margin-bottom: 5px;
}

.warning-desc {
  font-size: 14px;
  color: #A46D4C;
}

.urgent-text {
  color: #D47878;
  font-weight: 600;
}

.expired-text {
  color: #C46868;
}

.urgent-warning {
  background: linear-gradient(135deg, #FFE8EA 0%, #FFD0D4 100%);
}

@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .action-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .welcome-card {
    flex-direction: column;
    gap: 24px;
  }
  
  .weather-section {
    padding-left: 0;
    border-left: none;
    border-top: 1px solid rgba(212, 181, 160, 0.15);
    padding-top: 20px;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .action-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .home-container {
    padding: 16px;
  }
  
  .welcome-title {
    font-size: 24px;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .quick-actions {
    padding: 20px;
  }
  
  .action-card {
    padding: 20px 12px;
  }
  
  .action-icon-wrap {
    width: 52px;
    height: 52px;
  }
  
  .action-icon {
    font-size: 26px;
  }
}

@media (max-width: 480px) {
  .action-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-card {
    flex-direction: column;
    text-align: center;
  }
}
</style>
