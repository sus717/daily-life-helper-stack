<template>
  <div class="todo-container">
    <div class="page-header">
      <h2 class="page-title">待办日程</h2>
      <div class="header-actions">
        <el-button type="danger" @click="clearFinished" v-if="activeTab === 'normal'">
          <el-icon><Delete /></el-icon>
          一键清除已完成
        </el-button>
        <el-button type="primary" @click="handleAddClick">
          <el-icon><Plus /></el-icon>
          {{ addButtonText }}
        </el-button>
      </div>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="todo-tabs">
      <el-tab-pane label="日程待办" name="normal">
        <div class="stats-bar">
          <div class="stat-item">
            <span class="stat-label">总计</span>
            <span class="stat-value">{{ stats.total }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">已完成</span>
            <span class="stat-value text-green">{{ stats.finished }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">未完成</span>
            <span class="stat-value text-red">{{ stats.unfinished }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">完成率</span>
            <span class="stat-value">{{ stats.completionRate }}%</span>
          </div>
        </div>

        <div class="quadrant-grid">
          <div class="quadrant-card quadrant-1">
            <div class="quadrant-header">
              <div class="quadrant-icon important-urgent">
                <el-icon><Lightning /></el-icon>
              </div>
              <div class="quadrant-title">重要紧急</div>
              <span class="quadrant-count">{{ stats.quadrant1 }}</span>
            </div>
            <div class="todo-list">
              <div 
                class="todo-item" 
                v-for="todo in quadrant1List" 
                :key="todo.id"
                :class="{ 'todo-finished': todo.isFinish === 1 }"
              >
                <div class="todo-checkbox" @click="toggleFinish(todo)">
                  <el-icon v-if="todo.isFinish === 1"><Check /></el-icon>
                </div>
                <div class="todo-content">
                  <p>{{ todo.content }}</p>
                  <div class="todo-meta">
                    <el-icon class="meta-icon"><Clock /></el-icon>
                    <span>{{ formatTime(todo.deadline) }}</span>
                    <span :class="['countdown', getCountdownClass(todo.deadline)]" v-if="todo.deadline">
                      {{ getCountdown(todo.deadline) }}
                    </span>
                  </div>
                </div>
                <div class="todo-actions">
                  <el-button type="text" size="small" @click="editTodo(todo)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="text" size="small" @click="deleteTodo(todo.id)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="empty-quadrant" v-if="quadrant1List.length === 0">
                <el-icon><CircleCheck /></el-icon>
                <p>暂无待办</p>
              </div>
            </div>
          </div>

          <div class="quadrant-card quadrant-2">
            <div class="quadrant-header">
              <div class="quadrant-icon important">
                <el-icon><Star /></el-icon>
              </div>
              <div class="quadrant-title">重要不紧急</div>
              <span class="quadrant-count">{{ stats.quadrant2 }}</span>
            </div>
            <div class="todo-list">
              <div 
                class="todo-item" 
                v-for="todo in quadrant2List" 
                :key="todo.id"
                :class="{ 'todo-finished': todo.isFinish === 1 }"
              >
                <div class="todo-checkbox" @click="toggleFinish(todo)">
                  <el-icon v-if="todo.isFinish === 1"><Check /></el-icon>
                </div>
                <div class="todo-content">
                  <p>{{ todo.content }}</p>
                  <div class="todo-meta">
                    <el-icon class="meta-icon"><Clock /></el-icon>
                    <span>{{ formatTime(todo.deadline) }}</span>
                    <span :class="['countdown', getCountdownClass(todo.deadline)]" v-if="todo.deadline">
                      {{ getCountdown(todo.deadline) }}
                    </span>
                  </div>
                </div>
                <div class="todo-actions">
                  <el-button type="text" size="small" @click="editTodo(todo)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="text" size="small" @click="deleteTodo(todo.id)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="empty-quadrant" v-if="quadrant2List.length === 0">
                <el-icon><CircleCheck /></el-icon>
                <p>暂无待办</p>
              </div>
            </div>
          </div>

          <div class="quadrant-card quadrant-3">
            <div class="quadrant-header">
              <div class="quadrant-icon urgent">
                <el-icon><Timer /></el-icon>
              </div>
              <div class="quadrant-title">紧急不重要</div>
              <span class="quadrant-count">{{ stats.quadrant3 }}</span>
            </div>
            <div class="todo-list">
              <div 
                class="todo-item" 
                v-for="todo in quadrant3List" 
                :key="todo.id"
                :class="{ 'todo-finished': todo.isFinish === 1 }"
              >
                <div class="todo-checkbox" @click="toggleFinish(todo)">
                  <el-icon v-if="todo.isFinish === 1"><Check /></el-icon>
                </div>
                <div class="todo-content">
                  <p>{{ todo.content }}</p>
                  <div class="todo-meta">
                    <el-icon class="meta-icon"><Clock /></el-icon>
                    <span>{{ formatTime(todo.deadline) }}</span>
                    <span :class="['countdown', getCountdownClass(todo.deadline)]" v-if="todo.deadline">
                      {{ getCountdown(todo.deadline) }}
                    </span>
                  </div>
                </div>
                <div class="todo-actions">
                  <el-button type="text" size="small" @click="editTodo(todo)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="text" size="small" @click="deleteTodo(todo.id)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="empty-quadrant" v-if="quadrant3List.length === 0">
                <el-icon><CircleCheck /></el-icon>
                <p>暂无待办</p>
              </div>
            </div>
          </div>

          <div class="quadrant-card quadrant-4">
            <div class="quadrant-header">
              <div class="quadrant-icon normal">
                <el-icon><Coffee /></el-icon>
              </div>
              <div class="quadrant-title">不重要不紧急</div>
              <span class="quadrant-count">{{ stats.quadrant4 }}</span>
            </div>
            <div class="todo-list">
              <div 
                class="todo-item" 
                v-for="todo in quadrant4List" 
                :key="todo.id"
                :class="{ 'todo-finished': todo.isFinish === 1 }"
              >
                <div class="todo-checkbox" @click="toggleFinish(todo)">
                  <el-icon v-if="todo.isFinish === 1"><Check /></el-icon>
                </div>
                <div class="todo-content">
                  <p>{{ todo.content }}</p>
                  <div class="todo-meta">
                    <el-icon class="meta-icon"><Clock /></el-icon>
                    <span>{{ formatTime(todo.deadline) }}</span>
                    <span :class="['countdown', getCountdownClass(todo.deadline)]" v-if="todo.deadline">
                      {{ getCountdown(todo.deadline) }}
                    </span>
                  </div>
                </div>
                <div class="todo-actions">
                  <el-button type="text" size="small" @click="editTodo(todo)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="text" size="small" @click="deleteTodo(todo.id)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="empty-quadrant" v-if="quadrant4List.length === 0">
                <el-icon><CircleCheck /></el-icon>
                <p>暂无待办</p>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="周期待办" name="recurring">
        <div class="recurring-content">
          <div class="content-header">
            <span class="content-title">重复周期任务</span>
            <el-button type="primary" @click="showRecurringDialog = true">
              <el-icon><Plus /></el-icon>
              添加周期任务
            </el-button>
          </div>

          <div class="period-filter">
            <el-button 
              v-for="period in periodOptions" 
              :key="period.value"
              :class="{ active: activePeriod === period.value }"
              @click="activePeriod = period.value"
            >
              {{ period.label }}
            </el-button>
          </div>

          <div class="recurring-list" v-if="filteredRecurringList.length > 0">
            <div class="recurring-card" v-for="item in filteredRecurringList" :key="item.id">
              <div class="recurring-icon">
                <el-icon><Refresh /></el-icon>
              </div>
              <div class="recurring-info">
                <h3 class="recurring-name">{{ item.name }}</h3>
                <p class="recurring-period">{{ getPeriodText(item.period) }}</p>
                <p class="recurring-next">下次执行：{{ item.nextDate }}</p>
              </div>
              <div class="recurring-actions">
                <el-button type="primary" size="small" @click="executeRecurring(item.id)">
                  <el-icon><Check /></el-icon>
                  完成
                </el-button>
                <el-button type="text" @click="editRecurring(item)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="text" @click="deleteRecurring(item.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
          <div class="empty-state" v-else>
            <el-icon class="empty-icon"><Refresh /></el-icon>
            <p>暂无周期任务</p>
            <el-button type="primary" @click="showRecurringDialog = true">添加周期任务</el-button>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="倒计时提醒" name="countdown">
        <div class="countdown-content">
          <div class="content-header">
            <span class="content-title">重要日子倒计时</span>
            <el-button type="primary" @click="showCountdownDialog = true">
              <el-icon><Plus /></el-icon>
              添加倒计时
            </el-button>
          </div>

          <div class="countdown-list" v-if="countdownList.length > 0">
            <div class="countdown-card" v-for="item in countdownList" :key="item.id">
              <div class="countdown-icon" :class="item.type">
                <el-icon :component="getCountdownIcon(item.type)" />
              </div>
              <div class="countdown-info">
                <h3 class="countdown-name">{{ item.name }}</h3>
                <p class="countdown-date">目标日期：{{ formatDate(item.targetDate) }}</p>
              </div>
              <div class="countdown-value">
                <span class="countdown-number">{{ item.daysLeft }}</span>
                <span class="countdown-unit">天</span>
              </div>
              <div class="countdown-actions">
                <el-button type="text" @click="editCountdown(item)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="text" @click="deleteCountdown(item.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
          <div class="empty-state" v-else>
            <el-icon class="empty-icon"><Clock /></el-icon>
            <p>暂无倒计时</p>
            <el-button type="primary" @click="showCountdownDialog = true">添加倒计时</el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="添加待办" v-model="showAddDialog" width="450px" @close="resetForm">
      <el-form :model="form" label-width="80px">
        <el-form-item label="待办内容">
          <el-input v-model="form.content" type="textarea" placeholder="请输入待办内容"></el-input>
        </el-form-item>
        <el-form-item label="截止时间">
          <el-date-picker v-model="form.deadline" type="datetime" placeholder="选择截止时间" format="YYYY-MM-DD HH:mm" value-format="YYYY-MM-DD HH:mm"></el-date-picker>
        </el-form-item>
        <el-form-item label="四象限" required>
          <el-select v-model="form.quadrant" placeholder="请选择" style="width: 100%">
            <el-option label="重要紧急" :value="1"></el-option>
            <el-option label="重要不紧急" :value="2"></el-option>
            <el-option label="紧急不重要" :value="3"></el-option>
            <el-option label="不重要不紧急" :value="4"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTodo">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog :title="recurringForm.id ? '修改周期任务' : '添加周期任务'" v-model="showRecurringDialog" width="450px">
      <el-form :model="recurringForm" label-width="80px">
        <el-form-item label="任务名称" required>
          <el-input v-model="recurringForm.name" placeholder="请输入任务名称"></el-input>
        </el-form-item>
        <el-form-item label="重复周期" required>
          <el-select v-model="recurringForm.period" placeholder="请选择" style="width: 100%">
            <el-option label="每日" value="daily"></el-option>
            <el-option label="每周" value="weekly"></el-option>
            <el-option label="每月" value="monthly"></el-option>
            <el-option label="每年" value="yearly"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="下次执行日期" required>
          <el-date-picker v-model="recurringForm.nextDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRecurringDialog = false">取消</el-button>
        <el-button type="primary" @click="saveRecurring">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog :title="countdownForm.id ? '修改倒计时' : '添加倒计时'" v-model="showCountdownDialog" width="450px">
      <el-form :model="countdownForm" label-width="80px">
        <el-form-item label="事件名称" required>
          <el-input v-model="countdownForm.name" placeholder="请输入事件名称"></el-input>
        </el-form-item>
        <el-form-item label="目标日期" required>
          <el-date-picker v-model="countdownForm.targetDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="countdownForm.type" placeholder="请选择" style="width: 100%">
            <el-option label="考试" value="exam"></el-option>
            <el-option label="活动" value="activity"></el-option>
            <el-option label="纪念日" value="anniversary"></el-option>
            <el-option label="合同到期" value="contract"></el-option>
            <el-option label="其他" value="custom"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCountdownDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCountdown">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { Plus, Lightning, Star, Timer, Coffee, Check, Edit, Delete, CircleCheck, Clock, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { todoApi, recurringApi, countdownApi } from '../api/api'
import { useRoute } from 'vue-router'

const route = useRoute()

const activeTab = ref(localStorage.getItem('todoActiveTab') || route.query.tab || 'normal')

const addButtonText = computed(() => {
  const texts = {
    normal: '添加待办',
    recurring: '添加周期任务',
    countdown: '添加倒计时'
  }
  return texts[activeTab.value] || '添加'
})

const handleAddClick = () => {
  if (activeTab.value === 'normal') {
    showAddDialog.value = true
  } else if (activeTab.value === 'recurring') {
    showRecurringDialog.value = true
  } else if (activeTab.value === 'countdown') {
    showCountdownDialog.value = true
  }
}

const stats = ref({ 
  total: 0, 
  finished: 0, 
  unfinished: 0, 
  completionRate: 0,
  quadrant1: 0,
  quadrant2: 0,
  quadrant3: 0,
  quadrant4: 0
})

const quadrant1List = ref([])
const quadrant2List = ref([])
const quadrant3List = ref([])
const quadrant4List = ref([])

const showAddDialog = ref(false)
const form = ref({
  content: '',
  deadline: '',
  quadrant: null,
  isFinish: 0
})

const resetForm = () => {
  form.value = { content: '', deadline: '', quadrant: null, isFinish: 0 }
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

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const getCountdown = (deadline) => {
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

const getCountdownClass = (deadline) => {
  if (!deadline) return ''
  const now = new Date()
  const target = new Date(deadline)
  const diffHours = (target - now) / (1000 * 60 * 60)
  
  if (diffHours <= 0) return 'countdown-expired'
  if (diffHours <= 12) return 'countdown-urgent'
  if (diffHours <= 24) return 'countdown-warning'
  return ''
}

const toggleFinish = async (todo) => {
  try {
    await todoApi.finish(todo.id, todo.isFinish === 1 ? 0 : 1)
    await fetchTodos()
    await fetchStats()
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('更新状态失败:', error)
    ElMessage.error('更新状态失败')
  }
}

const fetchStats = async () => {
  try {
    stats.value = await todoApi.stats()
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('统计数据加载失败')
  }
}

const fetchTodos = async () => {
  try {
    const [list1, list2, list3, list4] = await Promise.all([
      todoApi.quadrant(1),
      todoApi.quadrant(2),
      todoApi.quadrant(3),
      todoApi.quadrant(4)
    ])
    const sortByDeadline = (list) => {
      return list.sort((a, b) => {
        const deadlineA = a.deadline ? new Date(a.deadline).getTime() : Infinity
        const deadlineB = b.deadline ? new Date(b.deadline).getTime() : Infinity
        return deadlineA - deadlineB
      })
    }
    quadrant1List.value = sortByDeadline(list1)
    quadrant2List.value = sortByDeadline(list2)
    quadrant3List.value = sortByDeadline(list3)
    quadrant4List.value = sortByDeadline(list4)
  } catch (error) {
    console.error('获取待办列表失败:', error)
    ElMessage.error('待办列表加载失败')
  }
}

const saveTodo = async () => {
  try {
    if (!form.value.content) {
      ElMessage.warning('请输入待办内容')
      return
    }
    if (!form.value.quadrant) {
      ElMessage.warning('请选择四象限')
      return
    }
    if (!form.value.deadline) {
      ElMessage.warning('请设置时间')
      return
    }
    
    if (form.value.id) {
      await todoApi.update(form.value)
      ElMessage.success('待办修改成功')
    } else {
      await todoApi.add(form.value)
      ElMessage.success('待办添加成功')
    }
    showAddDialog.value = false
    await fetchTodos()
    await fetchStats()
  } catch (error) {
    console.error('保存待办失败:', error)
    ElMessage.error('保存待办失败')
  }
}

const editTodo = (todo) => {
  form.value = { ...todo }
  showAddDialog.value = true
}

const deleteTodo = async (id) => {
  if (!confirm('确定要删除这条待办吗？')) return
  try {
    await todoApi.delete(id)
    ElMessage.success('删除成功')
    await fetchTodos()
    await fetchStats()
  } catch (error) {
    console.error('删除待办失败:', error)
    ElMessage.error('删除失败')
  }
}

const clearFinished = async () => {
  if (stats.value.finished === 0) {
    ElMessage.info('当前没有已完成的待办')
    return
  }
  if (!confirm('确定要清除所有已完成的待办吗？此操作不可恢复。')) return
  try {
    await todoApi.deleteFinished()
    ElMessage.success('已完成待办清除成功')
    await fetchTodos()
    await fetchStats()
  } catch (error) {
    console.error('清除已完成待办失败:', error)
    ElMessage.error('清除失败')
  }
}

const periodOptions = [
  { label: '全部', value: 'all' },
  { label: '每日', value: 'daily' },
  { label: '每周', value: 'weekly' },
  { label: '每月', value: 'monthly' },
  { label: '每年', value: 'yearly' }
]

const activePeriod = ref('all')

const recurringList = ref([])

const filteredRecurringList = computed(() => {
  if (activePeriod.value === 'all') {
    return recurringList.value
  }
  return recurringList.value.filter(item => item.period === activePeriod.value)
})

const showRecurringDialog = ref(false)
const recurringForm = ref({
  id: null,
  name: '',
  period: 'weekly',
  nextDate: ''
})

const getPeriodText = (period) => {
  const texts = { daily: '每日', weekly: '每周', monthly: '每月', yearly: '每年' }
  return texts[period] || period
}

const fetchRecurringList = async () => {
  try {
    recurringList.value = await recurringApi.list()
  } catch (error) {
    console.error('获取周期任务失败:', error)
    ElMessage.error('周期任务加载失败')
  }
}

const saveRecurring = async () => {
  if (!recurringForm.value.name) {
    ElMessage.warning('请输入任务名称')
    return
  }
  if (!recurringForm.value.nextDate) {
    ElMessage.warning('请选择下次执行日期')
    return
  }
  try {
    const submitData = {
      name: recurringForm.value.name,
      period: recurringForm.value.period,
      nextDate: recurringForm.value.nextDate
    }
    if (recurringForm.value.id) {
      submitData.id = recurringForm.value.id
      await recurringApi.update(submitData)
      ElMessage.success('修改成功')
    } else {
      await recurringApi.add(submitData)
      ElMessage.success('添加成功')
    }
    showRecurringDialog.value = false
    await fetchRecurringList()
  } catch (error) {
    console.error('保存周期任务失败:', error)
    ElMessage.error('保存失败')
  }
}

const editRecurring = (item) => {
  recurringForm.value = { ...item }
  showRecurringDialog.value = true
}

const deleteRecurring = async (id) => {
  if (!confirm('确定要删除这个周期任务吗？')) return
  try {
    await recurringApi.delete(id)
    ElMessage.success('删除成功')
    await fetchRecurringList()
  } catch (error) {
    console.error('删除周期任务失败:', error)
    ElMessage.error('删除失败')
  }
}

const executeRecurring = async (id) => {
  const task = recurringList.value.find(item => item.id === id)
  if (task && task.nextDate) {
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    const nextDate = new Date(task.nextDate)
    nextDate.setHours(0, 0, 0, 0)
    if (nextDate > today) {
      const confirmResult = await ElMessageBox.confirm(
        '还未到执行时间，您确定要提前完成吗？',
        '确认完成',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
      if (confirmResult !== 'confirm') {
        return
      }
    }
  }
  try {
    await recurringApi.execute(id)
    ElMessage.success('已完成，下次时间已更新')
    await fetchRecurringList()
  } catch (error) {
    console.error('执行周期任务失败:', error)
    ElMessage.error('操作失败')
  }
}

const countdownList = ref([])

const showCountdownDialog = ref(false)
const countdownForm = ref({
  id: null,
  name: '',
  targetDate: '',
  type: 'custom'
})

const getCountdownIcon = (type) => {
  const icons = {
    exam: Timer,
    activity: Star,
    anniversary: Clock,
    contract: Clock,
    custom: Clock
  }
  return icons[type] || Clock
}

const fetchCountdownList = async () => {
  try {
    const result = await countdownApi.listWithDays()
    countdownList.value = result.map(item => ({
      ...item,
      daysLeft: item.daysLeft || 0
    }))
  } catch (error) {
    console.error('获取倒计时失败:', error)
    ElMessage.error('倒计时加载失败')
  }
}

const saveCountdown = async () => {
  if (!countdownForm.value.name) {
    ElMessage.warning('请输入事件名称')
    return
  }
  if (!countdownForm.value.targetDate) {
    ElMessage.warning('请选择目标日期')
    return
  }
  try {
    const data = { 
      ...countdownForm.value
    }
    if (countdownForm.value.id) {
      await countdownApi.update(data)
      ElMessage.success('修改成功')
    } else {
      await countdownApi.add(data)
      ElMessage.success('添加成功')
    }
    showCountdownDialog.value = false
    await fetchCountdownList()
  } catch (error) {
    console.error('保存倒计时失败:', error)
    ElMessage.error('保存失败')
  }
}

const editCountdown = (item) => {
  countdownForm.value = { 
    id: item.id,
    name: item.name,
    targetDate: item.targetDate,
    type: item.type
  }
  showCountdownDialog.value = true
}

const deleteCountdown = async (id) => {
  if (!confirm('确定要删除这个倒计时吗？')) return
  try {
    await countdownApi.delete(id)
    ElMessage.success('删除成功')
    await fetchCountdownList()
  } catch (error) {
    console.error('删除倒计时失败:', error)
    ElMessage.error('删除失败')
  }
}



onMounted(() => {
  fetchStats()
  fetchTodos()
  fetchRecurringList()
  fetchCountdownList()
})

watch(activeTab, (newTab) => {
  localStorage.setItem('todoActiveTab', newTab)
})
</script>

<style scoped>
.todo-container {
  display: flex;
  flex-direction: column;
  gap: 28px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 26px;
  font-weight: 600;
  color: #4A4039;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.todo-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.todo-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.todo-tabs :deep(.el-tabs__item) {
  padding: 12px 20px;
  font-size: 14px;
  font-weight: 500;
  color: #6D635A;
  background: #fff;
  border-radius: 8px 8px 0 0;
  margin-right: 6px;
}

.todo-tabs :deep(.el-tabs__item.is-active) {
  color: #6B5A7C;
  background: rgba(184, 160, 196, 0.1);
}

.todo-tabs :deep(.el-tabs__content) {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.stats-bar {
  display: flex;
  gap: 35px;
  background: #FFFFFF;
  padding: 24px 30px;
  border-radius: 20px;
  box-shadow: 0 4px 12px rgba(212, 181, 160, 0.06);
  border: 1px solid rgba(212, 181, 160, 0.08);
  margin-bottom: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-label {
  font-size: 13px;
  color: #A09890;
  margin-bottom: 6px;
}

.stat-value {
  font-size: 26px;
  font-weight: 600;
  color: #4A4039;
}

.text-green {
  color: #6BC46B;
}

.text-red {
  color: #E07070;
}

.quadrant-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 22px;
}

.quadrant-card {
  background: #FFFFFF;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(212, 181, 160, 0.06);
  border: 1px solid rgba(212, 181, 160, 0.08);
  display: flex;
  flex-direction: column;
}

.quadrant-1 {
  border-top: 4px solid #E07070;
}

.quadrant-2 {
  border-top: 4px solid #F5A623;
}

.quadrant-3 {
  border-top: 4px solid #6B8AC4;
}

.quadrant-4 {
  border-top: 4px solid #A09890;
}

.quadrant-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.quadrant-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.important-urgent {
  background: rgba(240, 155, 155, 0.3);
  color: #E07070;
}

.important {
  background: rgba(245, 166, 35, 0.2);
  color: #C49A4C;
}

.urgent {
  background: rgba(107, 138, 196, 0.2);
  color: #6B8AC4;
}

.normal {
  background: rgba(212, 181, 160, 0.25);
  color: #C49A7C;
}

.quadrant-title {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
}

.quadrant-count {
  margin-left: auto;
  padding: 3px 12px;
  background: rgba(212, 181, 160, 0.15);
  border-radius: 20px;
  font-size: 13px;
  color: #7A6B5A;
}

.todo-list {
  flex: 1;
  max-height: 400px;
  overflow-y: auto;
}

.todo-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  background: rgba(243, 232, 242, 0.3);
  border-radius: 14px;
  margin-bottom: 12px;
  transition: all 0.25s ease;
}

.todo-item:hover {
  background: rgba(232, 213, 196, 0.3);
}

.todo-finished {
  opacity: 0.5;
}

.todo-finished .todo-content p {
  text-decoration: line-through;
  color: #A09890;
}

.todo-checkbox {
  width: 22px;
  height: 22px;
  border: 2px solid #D4B5A0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  transition: all 0.25s ease;
}

.todo-finished .todo-checkbox {
  background: #6BC46B;
  border-color: #6BC46B;
}

.todo-content {
  flex: 1;
}

.todo-content p {
  font-size: 14px;
  color: #4A4039;
  margin-bottom: 8px;
}

.todo-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #999;
  flex-wrap: wrap;
}

.meta-icon {
  font-size: 12px;
}

.countdown {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 500;
  background: rgba(212, 181, 160, 0.15);
  color: #8B7A6B;
}

.countdown-warning {
  background: rgba(255, 200, 100, 0.2);
  color: #C49A4C;
}

.countdown-urgent {
  background: rgba(240, 155, 155, 0.3);
  color: #E05050;
  animation: pulse 1.5s ease-in-out infinite;
}

.countdown-expired {
  background: rgba(200, 100, 100, 0.2);
  color: #C44848;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.7;
    transform: scale(1.05);
  }
}

.todo-actions {
  display: flex;
  gap: 5px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.todo-item:hover .todo-actions {
  opacity: 1;
}

.empty-quadrant {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px;
  color: #999;
}

.empty-quadrant :deep(.el-icon) {
  font-size: 32px;
  margin-bottom: 10px;
}

.empty-quadrant p {
  font-size: 14px;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.content-title {
  font-size: 18px;
  font-weight: 600;
  color: #4A4039;
}

.period-filter {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.period-filter .el-button {
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 13px;
  border: 1px solid #eee;
}

.period-filter .el-button.active {
  background: #B8A0C4;
  color: #fff;
  border-color: #B8A0C4;
}

.recurring-list, .countdown-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.recurring-card, .countdown-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #fafafa;
  border-radius: 14px;
}

.recurring-icon, .countdown-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.recurring-icon {
  background: rgba(107, 196, 138, 0.15);
  color: #6BC48A;
}

.countdown-icon {
  background: rgba(245, 166, 35, 0.15);
  color: #C49A4C;
}

.countdown-icon.exam {
  background: rgba(107, 196, 138, 0.15);
  color: #6BC48A;
}

.countdown-icon.anniversary {
  background: rgba(240, 155, 155, 0.15);
  color: #E07070;
}

.recurring-info, .countdown-info {
  flex: 1;
}

.recurring-name, .countdown-name {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
  margin-bottom: 4px;
}

.recurring-period, .countdown-date {
  font-size: 13px;
  color: #998F83;
}

.recurring-next {
  font-size: 14px;
  color: #6D635A;
  margin-top: 4px;
}

.countdown-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.countdown-number {
  font-size: 32px;
  font-weight: 600;
  color: #6B5A7C;
}

.countdown-unit {
  font-size: 14px;
  color: #998F83;
}

.recurring-actions, .countdown-actions {
  display: flex;
  gap: 8px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 20px;
  color: #998F83;
  gap: 16px;
}

.empty-icon {
  font-size: 48px;
  opacity: 0.5;
}

.empty-state p {
  font-size: 15px;
}

@media (max-width: 768px) {
  .quadrant-grid {
    grid-template-columns: 1fr;
  }
  
  .stats-bar {
    flex-wrap: wrap;
    gap: 15px;
  }
  
  .period-filter {
    flex-wrap: wrap;
  }
}
</style>
