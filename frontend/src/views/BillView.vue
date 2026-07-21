<template>
  <div class="bill-container">
    <div class="page-header">
      <h2 class="page-title">收支记账</h2>
      <el-button type="primary" @click="showAddDialog = true">
        <el-icon><Plus /></el-icon>
        记一笔
      </el-button>
    </div>

    <div class="stats-header">
      <el-radio-group v-model="statsPeriod" @change="fetchStats">
        <el-radio-button value="week">本周</el-radio-button>
        <el-radio-button value="month">本月</el-radio-button>
        <el-radio-button value="year">本年</el-radio-button>
      </el-radio-group>
    </div>
    <div class="stats-row">
      <div class="summary-card income-summary">
        <div class="summary-header">
          <el-icon><ArrowUp /></el-icon>
          <span>{{ periodLabel }}收入</span>
        </div>
        <p class="summary-value">¥{{ formatMoney(stats.income) }}</p>
      </div>
      <div class="summary-card expense-summary">
        <div class="summary-header">
          <el-icon><ArrowDown /></el-icon>
          <span>{{ periodLabel }}支出</span>
        </div>
        <p class="summary-value">¥{{ formatMoney(stats.expense) }}</p>
      </div>
      <div class="summary-card balance-summary">
        <div class="summary-header">
          <el-icon><CreditCard /></el-icon>
          <span>{{ periodLabel }}结余</span>
        </div>
        <p class="summary-value" :class="{ 'text-red': stats.balance < 0 }">¥{{ formatMoney(stats.balance) }}</p>
      </div>
    </div>

    <div class="budget-section">
      <div class="section-header">
        <div class="section-title">预算进度</div>
        <el-button type="text" @click="showBudgetDialog = true">设置预算</el-button>
      </div>
      <div class="budget-list" v-if="budgets.length > 0">
        <div class="budget-card" v-for="budget in budgets" :key="budget.id">
          <div class="budget-info">
            <span class="budget-period">{{ getPeriodLabel(budget.period) }}预算</span>
            <div class="budget-actions">
              <span class="budget-amount">¥{{ formatMoney(budget.amount) }}</span>
              <div class="action-buttons">
                <el-button type="text" size="small" @click="editBudget(budget)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="text" size="small" @click="deleteBudget(budget.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
          <div class="budget-bar">
            <div 
              class="budget-fill" 
              :class="{ 'budget-over': budget.usedAmount > budget.amount }"
              :style="{ width: getBudgetPercent(budget) + '%' }"
            ></div>
          </div>
          <div class="budget-footer">
            <span>已用 ¥{{ formatMoney(budget.usedAmount) }}</span>
            <span :class="{ 'text-red': budget.usedAmount > budget.amount }">
              {{ budget.usedAmount > budget.amount ? '超支' : '剩余' }} ¥{{ formatMoney(budget.amount - budget.usedAmount) }}
            </span>
          </div>
        </div>
      </div>
      <div class="budget-empty" v-else>
        <el-icon class="empty-icon"><Wallet /></el-icon>
        <p>暂无预算设置</p>
        <el-button type="primary" @click="showBudgetDialog = true">设置预算</el-button>
      </div>
    </div>

    <div class="shopping-section">
      <div class="section-header">
        <div class="section-title">购物清单</div>
        <div class="shopping-actions">
          <el-button type="text" @click="showShoppingDialog = true">
            <el-icon><Plus /></el-icon>
            添加物品
          </el-button>
          <el-button type="primary" @click="importToBill" :disabled="completedItems.length === 0">
            <el-icon><ArrowDown /></el-icon>
            一键导入记账
          </el-button>
        </div>
      </div>

      <div class="shopping-list">
        <div class="shopping-item" v-for="item in shoppingList" :key="item.id">
          <el-checkbox :checked="item.checked === 1" @change="handleShoppingCheck(item, $event)">
            <span :class="{ completed: item.checked === 1 }">{{ item.name }}</span>
          </el-checkbox>
          <span class="shopping-category">{{ getCategoryName(item.categoryId) }}</span>
          <span class="shopping-amount">x{{ item.amount }}</span>
          <span class="shopping-price">¥{{ item.price * item.amount }}</span>
          <div class="shopping-actions">
            <el-button type="text" size="small" @click="editShoppingItem(item)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button type="text" size="small" @click="deleteShoppingItem(item.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
        <div class="empty-state" v-if="shoppingList.length === 0">
          <el-icon class="empty-icon"><ShoppingCart /></el-icon>
          <p>暂无购物清单物品</p>
        </div>
      </div>
    </div>

    <div class="content-row">
      <div class="category-section">
        <div class="section-header">
          <div class="section-title">分类汇总</div>
          <div class="category-filter">
            <el-date-picker 
              v-model="categoryMonth" 
              type="month" 
              placeholder="选择月份"
              class="category-month-picker"
              value-format="YYYY-MM"
              @change="handleCategoryMonthChange"
            />
            <!-- 修复el-tabs缺少闭合标签报错 -->
            <el-tabs v-model="activeTab" class="type-tabs" @tab-change="updateChart">
              <el-tab-pane label="支出" name="expense"></el-tab-pane>
              <el-tab-pane label="收入" name="income"></el-tab-pane>
            </el-tabs>
          </div>
        </div>
        
        <div class="category-chart">
          <div ref="chartRef" class="chart-container"></div>
        </div>
        
        <div class="category-list">
          <div 
            class="category-item" 
            v-for="item in currentCategoryStats" 
            :key="item.id"
            @click="selectCategory(item)"
            :class="{ 'category-active': selectedParentId === item.id }"
          >
            <div class="category-header">
              <span class="category-name">{{ item.name }}</span>
              <span class="category-amount">¥{{ formatMoney(item.value) }}</span>
            </div>
            <div class="category-bar">
              <div 
                class="category-fill"
                :style="{ width: getCategoryPercent(item.value) + '%' }"
              ></div>
            </div>
            
            <div class="sub-categories" v-if="selectedParentId === item.id && subCategories.length > 0">
              <div class="sub-item" v-for="sub in subCategories" :key="sub.id">
                <span>{{ sub.name }}</span>
                <span>¥{{ formatMoney(sub.value) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="list-section">
        <div class="section-header">
          <div class="section-title">账单明细</div>
          <div class="batch-actions" v-if="selectedBills.length > 0">
            <span>已选择 {{ selectedBills.length }} 项</span>
            <el-button type="danger" size="small" @click="batchDeleteBills">批量删除</el-button>
          </div>
          <div class="filter-bar">
            <el-select v-model="filterType" placeholder="全部" class="filter-select">
              <el-option label="收入" value="收入"></el-option>
              <el-option label="支出" value="支出"></el-option>
            </el-select>
            <el-date-picker 
              v-model="filterDate" 
              type="month" 
              placeholder="选择月份"
              class="filter-date"
              value-format="YYYY-MM"
              @change="handleDateChange"
            />
            <div class="batch-actions" v-if="showBillBatchMode">
              <span class="selected-count">已选择 {{ selectedBills.length }} 项</span>
              <el-button type="danger" size="small" @click="confirmBatchDeleteBills">确认删除</el-button>
              <el-button size="small" @click="cancelBillBatchMode">取消</el-button>
            </div>
            <el-button v-if="!showBillBatchMode" type="text" class="batch-btn" @click="enterBillBatchMode">批量删除</el-button>
          </div>
        </div>
        
        <!-- 账单列表加载状态 -->
        <div class="bill-list" v-loading="billLoading">
          <div class="bill-item" v-for="bill in billList" :key="bill.id">
            <div class="bill-checkbox" v-if="showBillBatchMode">
              <el-checkbox v-model="bill.selected" @change="toggleSelect(bill)"></el-checkbox>
            </div>
            <div class="bill-info">
              <div class="bill-category">
                <span class="category-tag">{{ bill.parentCategoryName }}</span>
                <span class="sub-category">{{ bill.categoryName }}</span>
              </div>
              <p class="bill-remark">{{ bill.remark }}</p>
              <p class="bill-time">{{ formatTime(bill.createTime) }}</p>
            </div>
            <div class="bill-actions">
              <span :class="['bill-amount', bill.type === '收入' ? 'text-green' : 'text-red']">
                {{ bill.type === '收入' ? '+' : '-' }}¥{{ formatMoney(bill.money) }}
              </span>
              <div class="action-buttons">
                <el-button type="text" size="small" @click="editBill(bill)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="text" size="small" @click="deleteBill(bill.id)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
          <div class="empty-state" v-if="billList.length === 0">
            <el-icon class="empty-icon"><Document /></el-icon>
            <p>暂无账单记录</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑账单弹窗：绑定关闭事件重置表单 -->
    <el-dialog title="记账" v-model="showAddDialog" width="500px" @close="resetBillForm">
      <el-form :model="form" label-width="80px" ref="billFormRef">
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio value="收入">收入</el-radio>
            <el-radio value="支出">支出</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="金额">
          <el-input v-model.number="form.money" placeholder="请输入金额" prefix-icon="¥"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-cascader 
            v-model="form.categoryIds" 
            :options="filteredCategoryTree" 
            :props="{ value: 'id', label: 'name', children: 'children' }"
            placeholder="请选择分类" 
            style="width: 100%"
            @change="onCategoryChange"
          ></el-cascader>
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker 
            v-model="form.createTime" 
            type="datetime" 
            placeholder="选择时间"
            :default-value="new Date()"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveBill">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog :title="isEditingBudget ? '修改预算' : '设置预算'" v-model="showBudgetDialog" width="400px" @close="resetBudgetForm">
      <el-form :model="budgetForm" label-width="80px">
        <el-form-item label="预算金额">
          <el-input v-model.number="budgetForm.amount" placeholder="请输入预算金额" prefix-icon="¥"></el-input>
        </el-form-item>
        <el-form-item label="预算周期">
          <el-select v-model="budgetForm.period">
            <el-option label="周" value="week"></el-option>
            <el-option label="月" value="month"></el-option>
            <el-option label="年" value="year"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <div class="date-range-info">
            <span>{{ budgetDateRange }}</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBudgetDialog = false">取消</el-button>
        <el-button type="primary" @click="saveBudget">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog :title="shoppingForm.id ? '修改物品' : '添加物品'" v-model="showShoppingDialog" width="400px">
      <el-form :model="shoppingForm" label-width="80px">
        <el-form-item label="物品名称" required>
          <el-input v-model="shoppingForm.name" placeholder="请输入物品名称"></el-input>
        </el-form-item>
        <el-form-item label="分类" required>
          <el-cascader 
            v-model="shoppingForm.categoryIds" 
            :options="shoppingCategoryTree" 
            placeholder="请选择支出分类" 
            style="width: 100%"
            :props="{ checkStrictly: true, expandTrigger: 'click' }"
          ></el-cascader>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="shoppingForm.amount" :min="1" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="预估价格">
          <el-input v-model.number="shoppingForm.price" placeholder="请输入价格" prefix-icon="¥"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showShoppingDialog = false">取消</el-button>
        <el-button type="primary" @click="saveShoppingItem">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="确认导入账单" v-model="showImportDialog" width="500px">
      <el-form :model="importForm" label-width="80px">
        <el-form-item label="记账日期" required>
          <el-date-picker 
            v-model="importForm.date" 
            type="date" 
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          ></el-date-picker>
        </el-form-item>
      </el-form>
      <div class="import-summary">
        <div class="import-summary-title">按分类汇总：</div>
        <div class="import-category-item" v-for="(group, catId) in importGroups" :key="catId">
          <div class="import-category-header">
            <span class="import-category-name">{{ group.name }}</span>
            <span class="import-category-total">¥{{ formatMoney(group.totalPrice) }}</span>
          </div>
          <div class="import-items">
            <div class="import-item" v-for="item in group.items" :key="item.id">
              <span class="import-item-name">{{ item.name }} x{{ item.amount }}</span>
              <div class="import-item-price-edit">
                <span class="import-item-price-label">单价：</span>
                <el-input 
                  type="number" 
                  :model-value="item.price"
                  @update:model-value="(val) => updateItemPrice(item, val)"
                  :min="0" 
                  :step="0.01"
                  style="width: 100px"
                  placeholder="请输入单价"
                />
                <span class="import-item-subtotal">小计：¥{{ formatMoney(item.price * item.amount) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="import-total">
        <span>总金额：</span>
        <span class="import-total-amount">¥{{ formatMoney(totalImportPrice) }}</span>
      </div>
      <template #footer>
        <el-button @click="showImportDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmImport">确定导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { Plus, ArrowUp, ArrowDown, CreditCard, Edit, Delete, Document, ShoppingCart } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { billApi, categoryApi, budgetApi, shoppingApi } from '../api/api'
import * as echarts from 'echarts'

// 基础数据
const stats = ref({ income: 0, expense: 0, balance: 0 })
const budgets = ref([])
const billList = ref([])
const incomeCategories = ref([])
const expenseCategories = ref([])
const categories = ref([])
const parentCategories = ref([])
const chartRef = ref(null)
let chartInstance = null
const currentSubCategories = ref([])
const currentCategoryStats = ref([])
const subCategories = ref([])

// 篮选与控制变量
const statsPeriod = ref('month')
const activeTab = ref('expense')
const categoryMonth = ref('')
const filterType = ref('')
const filterDate = ref('')
const selectedParentId = ref(null)
const billLoading = ref(false) // 账单加载状态
const selectedBills = ref([]) // 批量选择
const showBillBatchMode = ref(false) // 批量删除模式

const periodLabel = computed(() => {
  const labels = { week: '本周', month: '本月', year: '本年' }
  return labels[statsPeriod.value] || '本月'
})

// 弹窗开关
const showAddDialog = ref(false)
const showBudgetDialog = ref(false)

// 账单表单
const form = ref({
  type: '支出',
  money: '',
  categoryId: '',
  parentCategoryId: '',
  categoryIds: [],
  remark: '',
  createTime: new Date()
})

const budgetForm = ref({
  id: null,
  amount: '',
  period: 'month'
})

const isEditingBudget = ref(false)

const budgetDateRange = computed(() => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  
  if (budgetForm.value.period === 'week') {
    const weekStart = new Date(now)
    weekStart.setDate(now.getDate() - now.getDay() + 1)
    const weekEnd = new Date(weekStart)
    weekEnd.setDate(weekStart.getDate() + 6)
    const ws = `${weekStart.getFullYear()}-${String(weekStart.getMonth() + 1).padStart(2, '0')}-${String(weekStart.getDate()).padStart(2, '0')}`
    const we = `${weekEnd.getFullYear()}-${String(weekEnd.getMonth() + 1).padStart(2, '0')}-${String(weekEnd.getDate()).padStart(2, '0')}`
    return `${ws} ~ ${we}（周一至周日）`
  } else if (budgetForm.value.period === 'year') {
    return `${year}-01-01 ~ ${year}-12-31（全年）`
  } else {
    const lastDay = new Date(year, now.getMonth() + 1, 0).getDate()
    return `${year}-${month}-01 ~ ${year}-${month}-${String(lastDay).padStart(2, '0')}（本月）`
  }
})

// ---------------------- 工具函数 ----------------------
/** 金额格式化，空值/非法数字兜底0 */
const formatMoney = (value) => {
  const num = Number(value) || 0
  return num.toFixed(2)
}

/** 时间格式化 */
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

/** 周期文字转换 */
const getPeriodLabel = (period) => {
  const labels = { week: '周', month: '月', year: '年' }
  return labels[period] || period
}

/** 预算进度百分比，最大100% */
const getBudgetPercent = (budget) => {
  if (Number(budget.amount) === 0) return 0
  return Math.min((budget.usedAmount / budget.amount) * 100, 100)
}

/** 分类占总收支百分比 */
const getCategoryPercent = (value) => {
  const total = activeTab.value === 'expense' ? stats.value.expense : stats.value.income
  if (!total) return 0
  return (value / total) * 100
}

// ---------------------- 表单重置方法 ----------------------
/** 重置账单表单 */
const resetBillForm = () => {
  form.value = { 
    type: '支出', money: '', categoryId: '', parentCategoryId: '', categoryIds: [], remark: '', createTime: new Date() 
  }
}

const resetBudgetForm = () => {
  budgetForm.value = { amount: '', period: 'month' }
}

// ---------------------- 联动事件 ----------------------
const onCategoryChange = (value) => {
  if (value && value.length > 0) {
    form.value.parentCategoryId = value[0]
    form.value.categoryId = value.length > 1 ? value[1] : value[0]
  } else {
    form.value.parentCategoryId = ''
    form.value.categoryId = ''
  }
}

/** 点击左侧一级分类，展开二级明细 */
const selectCategory = async (item) => {
  if (selectedParentId.value === item.id) {
    selectedParentId.value = null
    subCategories.value = []
    return
  }
  selectedParentId.value = item.id
  try {
    const params = {}
    if (categoryMonth.value) {
      const [year, month] = categoryMonth.value.split('-').map(Number)
      params.year = year
      params.month = month
    }
    const result = activeTab.value === 'expense' 
      ? await billApi.expenseByCategory(item.id, params)
      : await billApi.incomeByCategory(item.id, params)
    subCategories.value = result
  } catch (error) {
    console.error('获取子分类统计失败:', error)
    ElMessage.error('分类明细加载失败')
  }
}

// ---------------------- 数据请求函数 ----------------------
/** 获取收支统计、分类汇总 */
const fetchStats = async () => {
  try {
    const params = { period: statsPeriod.value }
    if (categoryMonth.value) {
      const [year, month] = categoryMonth.value.split('-').map(Number)
      params.year = year
      params.month = month
    }
    const result = await billApi.stats(params)
    stats.value = result
    currentCategoryStats.value = activeTab.value === 'expense' 
      ? result.expenseByParentCategory 
      : result.incomeByParentCategory
    await nextTick()
    initChart()
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('统计数据加载失败')
  }
}

const handleCategoryMonthChange = () => {
  selectedParentId.value = null
  subCategories.value = []
  fetchStats()
}

const initChart = () => {
  if (!chartRef.value) return
  if (chartInstance) {
    chartInstance.dispose()
  }
  chartInstance = echarts.init(chartRef.value)
  updateChart()
}

const updateChart = () => {
  if (!chartInstance) return
  const data = currentCategoryStats.value || []
  const pieData = data.map(item => ({
    name: item.name,
    value: item.value
  }))
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: ¥{c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: pieData
    }]
  }
  
  chartInstance.setOption(option, true)
}

/** 获取预算列表 */
const fetchBudgets = async () => {
  try {
    budgets.value = await budgetApi.list()
    
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    
    for (const budget of budgets.value) {
      if (budget.endDate) {
        const endDate = new Date(budget.endDate)
        endDate.setHours(0, 0, 0, 0)
        if (endDate < today) {
          try {
            await budgetApi.delete(budget.id)
          } catch (e) {
            console.error('删除过期预算失败:', e)
          }
        }
      }
    }
    
    budgets.value = await budgetApi.list()
  } catch (error) {
    console.error('获取预算数据失败:', error)
    ElMessage.error('预算加载失败')
  }
}

const handleDateChange = (val) => {
  console.log('日期选择器变化:', val, filterDate.value)
  fetchBills()
}

/** 获取账单列表（新增月份筛选参数） */
const fetchBills = async () => {
  billLoading.value = true
  try {
    const monthRegex = /^\d{4}-\d{2}$/
    const validMonth = monthRegex.test(filterDate.value) ? filterDate.value : undefined
    const params = {
      type: filterType.value || undefined,
      month: validMonth
    }
    const allBills = await billApi.list(params)
    
    let filteredBills = allBills
    
    if (filterType.value) {
      filteredBills = filteredBills.filter(b => b.type === filterType.value)
    }
    
    if (validMonth) {
      filteredBills = filteredBills.filter(b => {
        const billMonth = b.createTime.substring(0, 7)
        return billMonth === validMonth
      })
    }
    
    billList.value = filteredBills
  } catch (error) {
    console.error('获取账单列表失败:', error)
    ElMessage.error('账单列表加载失败')
  } finally {
    billLoading.value = false
  }
}

/** 获取所有分类 */
const fetchCategories = async () => {
  try {
    const flatten = (items) => {
      let result = []
      items.forEach(item => {
        result.push(item)
        if (item.children && item.children.length > 0) {
          result = result.concat(flatten(item.children))
        }
      })
      return result
    }
    
    const [incomeTree, expenseTree] = await Promise.all([
      categoryApi.list('bill_income'),
      categoryApi.list('bill_expense')
    ])
    
    incomeCategories.value = flatten(incomeTree)
    expenseCategories.value = flatten(expenseTree)
    categories.value = [...incomeCategories.value, ...expenseCategories.value]
    parentCategories.value = categories.value.filter(c => c.parentId === 0 || c.parentId === null)
  } catch (error) {
    console.error('获取分类失败:', error)
    ElMessage.error('分类加载失败')
  }
}

const filteredCategoryTree = computed(() => {
  const currentCategories = form.value.type === '收入' ? incomeCategories.value : expenseCategories.value
  const parentCats = currentCategories.filter(c => c.parentId === 0 || c.parentId === null)
  return parentCats.map(parent => ({
    ...parent,
    children: currentCategories.filter(c => c.parentId === parent.id)
  }))
})

// ---------------------- CRUD操作 ----------------------
const formatDate = (date) => {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

/** 保存账单 */
const saveBill = async () => {
  if (!form.value.money || !form.value.categoryId) {
    ElMessage.warning('请填写完整账单信息')
    return
  }
  try {
    await billApi.add(form.value)
    showAddDialog.value = false
    ElMessage.success('账单保存成功')
    await fetchStats()
    await fetchBills()
    await fetchBudgets()
  } catch (error) {
    console.error('保存账单失败:', error)
    ElMessage.error('账单保存失败')
  }
}

/** 编辑账单，回填数据 */
const editBill = (bill) => {
  form.value = { ...bill }
  // createTime 已是 YYYY-MM-DD HH:mm 字符串，与 date-picker 的 value-format 保持一致，无需转 Date
  form.value.createTime = bill.createTime
  // 回填级联分类选择（cascader 绑定的是 categoryIds 路径数组：[父分类id, 子分类id]）
  const path = []
  if (bill.parentCategoryId) path.push(Number(bill.parentCategoryId))
  if (bill.categoryId && bill.categoryId !== bill.parentCategoryId) path.push(Number(bill.categoryId))
  form.value.categoryIds = path
  showAddDialog.value = true
}

/** 删除账单 */
const deleteBill = async (id) => {
  if (!confirm('确定要删除这条账单吗？')) return
  try {
    await billApi.delete(id)
    ElMessage.success('删除成功')
    await fetchStats()
    await fetchBills()
    await fetchBudgets()
  } catch (error) {
    console.error('删除账单失败:', error)
    ElMessage.error('删除失败')
  }
}

/** 切换账单选中状态 */
const toggleSelect = (bill) => {
  if (bill.selected) {
    selectedBills.value.push(bill.id)
  } else {
    selectedBills.value = selectedBills.value.filter(id => id !== bill.id)
  }
}

/** 进入批量删除模式 */
const enterBillBatchMode = () => {
  showBillBatchMode.value = true
  billList.value.forEach(bill => bill.selected = false)
  selectedBills.value = []
}

/** 取消批量删除模式 */
const cancelBillBatchMode = () => {
  showBillBatchMode.value = false
  billList.value.forEach(bill => bill.selected = false)
  selectedBills.value = []
}

/** 确认批量删除账单 */
const confirmBatchDeleteBills = async () => {
  if (selectedBills.value.length === 0) {
    ElMessage.warning('请先选择要删除的账单')
    return
  }
  if (!confirm(`确定要删除选中的 ${selectedBills.value.length} 条账单吗？`)) return
  try {
    await billApi.deleteBatch(selectedBills.value)
    ElMessage.success('批量删除成功')
    cancelBillBatchMode()
    await fetchStats()
    await fetchBills()
    await fetchBudgets()
  } catch (error) {
    console.error('批量删除账单失败:', error)
    ElMessage.error('批量删除失败')
  }
}

/** 批量删除账单（旧方法，保留兼容） */
const batchDeleteBills = async () => {
  if (selectedBills.value.length === 0) return
  if (!confirm(`确定要删除选中的 ${selectedBills.value.length} 条账单吗？`)) return
  try {
    await billApi.deleteBatch(selectedBills.value)
    ElMessage.success('批量删除成功')
    selectedBills.value = []
    await fetchStats()
    await fetchBills()
    await fetchBudgets()
  } catch (error) {
    console.error('批量删除账单失败:', error)
    ElMessage.error('批量删除失败')
  }
}

const saveBudget = async () => {
  if (!budgetForm.value.amount) {
    ElMessage.warning('请填写预算金额')
    return
  }
  try {
    if (isEditingBudget.value) {
      await budgetApi.update(budgetForm.value)
      ElMessage.success('预算修改成功')
    } else {
      await budgetApi.add(budgetForm.value)
      ElMessage.success('预算设置成功')
    }
    showBudgetDialog.value = false
    await fetchBudgets()
  } catch (error) {
    console.error('保存预算失败:', error)
    ElMessage.error('预算保存失败')
  }
}

const editBudget = (budget) => {
  budgetForm.value = {
    id: budget.id,
    amount: budget.amount,
    period: budget.period
  }
  isEditingBudget.value = true
  showBudgetDialog.value = true
}

const deleteBudget = async (id) => {
  if (!confirm('确定要删除这个预算吗？')) return
  try {
    await budgetApi.delete(id)
    ElMessage.success('预算删除成功')
    await fetchBudgets()
  } catch (error) {
    console.error('删除预算失败:', error)
    ElMessage.error('预算删除失败')
  }
}

// ---------------------- 购物清单功能 ----------------------
const shoppingList = ref([])

const showShoppingDialog = ref(false)
const showImportDialog = ref(false)
const shoppingForm = ref({
  id: null,
  name: '',
  categoryId: '',
  categoryIds: [],
  amount: 1,
  price: 0
})
const importForm = ref({
  date: new Date().toLocaleDateString('sv-SE')
})

const expenseParentCategories = computed(() => {
  return expenseCategories.value.filter(c => c.parentId === 0 || c.parentId === null)
})

const shoppingCategoryTree = computed(() => {
  const parentCats = expenseCategories.value.filter(c => c.parentId === 0 || c.parentId === null)
  return parentCats.map(parent => ({
    value: parent.id,
    label: parent.name,
    children: expenseCategories.value
      .filter(c => c.parentId === parent.id)
      .map(child => ({
        value: child.id,
        label: child.name
      }))
  }))
})

const getCategoryName = (categoryId) => {
  const cat = categories.value.find(c => c.id === Number(categoryId))
  if (!cat) return ''
  if (cat.parentId === 0 || cat.parentId === null) {
    return cat.name
  }
  const parentCat = categories.value.find(c => c.id === cat.parentId)
  return parentCat ? `${parentCat.name} > ${cat.name}` : cat.name
}

const completedItems = computed(() => {
  return shoppingList.value.filter(item => item.checked === 1 || item.checked === '1')
})

const fetchShoppingList = async () => {
  try {
    const result = await shoppingApi.list()
    if (result) {
      shoppingList.value = result
    }
  } catch (error) {
    console.error('加载购物清单失败:', error)
  }
}

const saveShoppingItem = async () => {
  if (!shoppingForm.value.name) {
    ElMessage.warning('请输入物品名称')
    return
  }
  if (!shoppingForm.value.categoryIds || shoppingForm.value.categoryIds.length === 0) {
    ElMessage.warning('请选择分类')
    return
  }
  
  const selectedCategoryId = shoppingForm.value.categoryIds[shoppingForm.value.categoryIds.length - 1]
  
  try {
    if (shoppingForm.value.id) {
      await shoppingApi.update({
        ...shoppingForm.value,
        categoryId: selectedCategoryId,
        checked: shoppingForm.value.checked ? 1 : 0
      })
      ElMessage.success('修改成功')
    } else {
      await shoppingApi.add({
        ...shoppingForm.value,
        categoryId: selectedCategoryId,
        checked: 0
      })
      ElMessage.success('添加成功')
    }
    await fetchShoppingList()
    showShoppingDialog.value = false
  } catch (error) {
    console.error('保存购物清单失败:', error)
    ElMessage.error('保存失败')
  }
}

const getCategoryPath = (categoryId) => {
  const cat = categories.value.find(c => c.id === Number(categoryId))
  if (!cat) return []
  const path = [cat.id]
  if (cat.parentId && cat.parentId !== 0) {
    const parent = categories.value.find(c => c.id === cat.parentId)
    if (parent) {
      path.unshift(parent.id)
    }
  }
  return path
}

const editShoppingItem = (item) => {
  shoppingForm.value = { 
    ...item, 
    categoryIds: getCategoryPath(item.categoryId) 
  }
  showShoppingDialog.value = true
}

const deleteShoppingItem = async (id) => {
  if (!confirm('确定要删除这个物品吗？')) return
  try {
    await shoppingApi.delete(id)
    await fetchShoppingList()
    ElMessage.success('删除成功')
  } catch (error) {
    console.error('删除购物清单失败:', error)
    ElMessage.error('删除失败')
  }
}

const updateShoppingItem = async (item) => {
  try {
    await shoppingApi.check(item.id, item.checked ? 1 : 0)
    await fetchShoppingList()
  } catch (error) {
    console.error('更新购物清单失败:', error)
  }
}

const handleShoppingCheck = async (item, checked) => {
  try {
    await shoppingApi.check(item.id, checked ? 1 : 0)
    await fetchShoppingList()
  } catch (error) {
    console.error('更新购物清单失败:', error)
  }
}

const importGroups = computed(() => {
  const groups = {}
  completedItems.value.forEach(item => {
    const catId = item.categoryId
    if (!groups[catId]) {
      groups[catId] = {
        name: getCategoryName(catId),
        items: [],
        totalPrice: 0
      }
    }
    groups[catId].items.push(item)
    groups[catId].totalPrice += item.price * item.amount
  })
  return groups
})

const totalImportPrice = computed(() => {
  return completedItems.value.reduce((sum, item) => sum + item.price * item.amount, 0)
})

const updateItemPrice = (item, val) => {
  item.price = parseFloat(val) || 0
}

const importToBill = () => {
  if (completedItems.value.length === 0) {
    ElMessage.warning('请先勾选要导入的物品')
    return
  }
  showImportDialog.value = true
}

const confirmImport = async () => {
  if (!importForm.value.date) {
    ElMessage.warning('请选择记账日期')
    return
  }

  const importCount = completedItems.value.length

  const groupedItems = completedItems.value.reduce((acc, item) => {
    const catId = item.categoryId
    if (!acc[catId]) {
      acc[catId] = []
    }
    acc[catId].push(item)
    return acc
  }, {})

  let successCount = 0
  let failCount = 0

  for (const [categoryId, items] of Object.entries(groupedItems)) {
    const totalPrice = items.reduce((sum, item) => sum + item.price * item.amount, 0)
    const categoryName = getCategoryName(categoryId)
    const remark = `购物清单：${items.map(i => i.name).join('、')}`
    
    const cat = categories.value.find(c => c.id === Number(categoryId))
    const parentCategoryId = cat && cat.parentId ? cat.parentId : null
    const createTime = `${importForm.value.date} 00:00`
    
    try {
      await billApi.add({
        type: '支出',
        money: totalPrice,
        categoryId: Number(categoryId),
        parentCategoryId: parentCategoryId,
        categoryIds: [],
        remark: remark,
        createTime: createTime
      })
      successCount++
    } catch (error) {
      console.error('导入账单失败:', error)
      failCount++
      ElMessage.error(`导入${categoryName}分类失败`)
    }
  }

  try {
    await shoppingApi.clearChecked()
    await fetchShoppingList()
  } catch (error) {
    console.error('清除选中状态失败:', error)
  }
  
  showImportDialog.value = false
  
  await fetchStats()
  await fetchBills()
  await fetchBudgets()
  
  if (failCount === 0) {
    ElMessage.success(`成功导入 ${importCount} 个物品到记账`)
  } else {
    ElMessage.warning(`导入完成：成功 ${successCount} 个分类，失败 ${failCount} 个分类`)
  }
}

// ---------------------- 监听与生命周期 ----------------------
watch(activeTab, () => {
  fetchStats()
  selectedParentId.value = null
  subCategories.value = []
})

watch(() => form.value.type, () => {
  form.value.parentCategoryId = ''
  form.value.categoryId = ''
  form.value.categoryIds = []
})

// 筛选条件变化：刷新账单列表
watch([filterType, filterDate], () => {
  fetchBills()
}, { immediate: true })

// 页面挂载加载全部数据
onMounted(() => {
  fetchStats()
  fetchBudgets()
  fetchBills()
  fetchCategories()
  fetchShoppingList()
})
</script>

<style scoped>
.bill-container {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #333;
}

.stats-header {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.summary-card {
  background: #FFFBF5;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 2px 12px rgba(212, 181, 160, 0.1);
  border: 1px solid rgba(212, 181, 160, 0.15);
}

.summary-header {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #A89A8A;
  font-size: 14px;
  margin-bottom: 10px;
}

.summary-value {
  font-size: 32px;
  font-weight: 600;
  color: #5D4E37;
}

.income-summary .summary-value {
  color: #78C478;
}

.expense-summary .summary-value {
  color: #D47878;
}

.text-red {
  color: #D47878;
}

.text-green {
  color: #78C478;
}

.budget-section {
  background: #FFFBF5;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 2px 12px rgba(212, 181, 160, 0.1);
  border: 1px solid rgba(212, 181, 160, 0.15);
}

.budget-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  color: #A89A8A;
  gap: 15px;
}

.budget-empty .empty-icon {
  font-size: 48px;
  color: #D4B5A0;
}

.budget-empty p {
  font-size: 14px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #5D4E37;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.batch-actions span {
  color: #8B7A6B;
  font-size: 14px;
}

.selected-count {
  color: #6BC48A;
  font-weight: 500;
}

.batch-btn {
  margin-left: 12px;
  color: #E07070;
}

.type-tabs {
  border: none;
}

.budget-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.budget-card {
  padding: 20px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 16px;
}

.budget-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.budget-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.budget-period {
  font-size: 14px;
  font-weight: 500;
  color: #7A6B5A;
}

.budget-amount {
  font-size: 16px;
  font-weight: 600;
  color: #5D4E37;
}

.budget-bar {
  height: 8px;
  background: rgba(212, 181, 160, 0.2);
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.budget-fill {
  height: 100%;
  background: linear-gradient(90deg, #D4B5A0, #C49A7C);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.budget-over {
  background: linear-gradient(90deg, #D47878, #C46868);
}

.budget-footer {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #8B7A6B;
}

.content-row {
  display: grid;
  grid-template-columns: 1fr 1.5fr;
  gap: 25px;
}

.category-section {
  background: #FFFBF5;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 2px 12px rgba(212, 181, 160, 0.1);
  border: 1px solid rgba(212, 181, 160, 0.15);
}

.category-chart {
  height: 250px;
  margin-bottom: 20px;
}

.chart-container {
  width: 100%;
  height: 100%;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.category-item {
  padding: 15px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.category-item:hover {
  background: rgba(232, 213, 196, 0.3);
}

.category-active {
  background: rgba(232, 213, 196, 0.4);
  border-left: 4px solid #C49A7C;
}

.category-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.category-name {
  font-size: 14px;
  font-weight: 500;
  color: #5D4E37;
}

.category-amount {
  font-size: 14px;
  font-weight: 600;
  color: #5D4E37;
}

.category-bar {
  height: 6px;
  background: rgba(212, 181, 160, 0.2);
  border-radius: 3px;
  overflow: hidden;
}

.category-fill {
  height: 100%;
  background: linear-gradient(90deg, #D4B5A0, #C49A7C);
  border-radius: 3px;
}

.sub-categories {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed rgba(212, 181, 160, 0.3);
}

.sub-item {
  display: flex;
  justify-content: space-between;
  padding: 5px 0;
  font-size: 13px;
  color: #8B7A6B;
}

.list-section {
  background: #FFFBF5;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 2px 12px rgba(212, 181, 160, 0.1);
  border: 1px solid rgba(212, 181, 160, 0.15);
}

.filter-bar {
  display: flex;
  gap: 10px;
}

.filter-select {
  width: 100px;
}

.filter-date {
  width: 150px;
}

.bill-list {
  max-height: 500px;
  overflow-y: auto;
}

.bill-item {
  display: flex;
  align-items: flex-start;
  padding: 15px;
  border-bottom: 1px solid rgba(212, 181, 160, 0.15);
  transition: background 0.3s ease;
}

.bill-item:last-child {
  border-bottom: none;
}

.bill-item:hover {
  background: rgba(232, 213, 196, 0.2);
}

.bill-checkbox {
  margin-right: 12px;
  padding-top: 2px;
}

.bill-info {
  flex: 1;
}

.bill-category {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 5px;
}

.category-tag {
  padding: 2px 8px;
  background: rgba(212, 181, 160, 0.3);
  color: #8B7A6B;
  font-size: 12px;
  border-radius: 8px;
}

.sub-category {
  font-size: 14px;
  font-weight: 500;
  color: #5D4E37;
}

.bill-remark {
  font-size: 13px;
  color: #8B7A6B;
  margin-bottom: 3px;
}

.bill-time {
  font-size: 12px;
  color: #A89A8A;
}

.bill-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 5px;
}

.bill-amount {
  font-size: 16px;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.shopping-section {
  background: #FFFBF5;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 2px 12px rgba(212, 181, 160, 0.1);
  border: 1px solid rgba(212, 181, 160, 0.15);
  margin-bottom: 25px;
}

.shopping-list {
  margin-top: 15px;
}

.shopping-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 12px;
  margin-bottom: 10px;
  gap: 15px;
  transition: all 0.3s ease;
}

.shopping-item:hover {
  background: rgba(232, 213, 196, 0.3);
}

.shopping-item .completed {
  text-decoration: line-through;
  color: #A89A8A;
}

.shopping-category {
  padding: 4px 10px;
  background: rgba(212, 181, 160, 0.2);
  color: #8B7A6B;
  font-size: 12px;
  border-radius: 8px;
  min-width: 80px;
  text-align: center;
}

.shopping-amount {
  font-size: 13px;
  color: #8B7A6B;
  min-width: 40px;
}

.shopping-price {
  margin-left: auto;
  font-size: 15px;
  font-weight: 600;
  color: #5D4E37;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px;
  color: #A89A8A;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 10px;
  color: #D4B5A0;
}

.import-summary {
  margin-top: 20px;
  padding: 15px;
  background: rgba(212, 181, 160, 0.1);
  border-radius: 12px;
}

.import-summary-title {
  font-size: 14px;
  font-weight: 500;
  color: #5D4E37;
  margin-bottom: 10px;
}

.import-category-item {
  margin-bottom: 12px;
}

.import-category-item:last-child {
  margin-bottom: 0;
}

.import-category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  margin-bottom: 5px;
}

.import-category-name {
  font-size: 13px;
  font-weight: 500;
  color: #5D4E37;
}

.import-category-total {
  font-size: 14px;
  font-weight: 600;
  color: #C49A7C;
}

.import-items {
  padding-left: 12px;
}

.import-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  font-size: 13px;
  color: #8B7A6B;
}

.import-item-name {
  flex: 1;
}

.import-item-price {
  margin-left: 15px;
}

.import-item-price-edit {
  display: flex;
  align-items: center;
  gap: 8px;
}

.import-item-price-label {
  font-size: 12px;
  color: #8B7A6B;
}

.import-item-subtotal {
  font-size: 12px;
  color: #C49A7C;
  font-weight: 500;
}

.import-total {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid rgba(212, 181, 160, 0.2);
  font-size: 16px;
  font-weight: 500;
  color: #5D4E37;
}

.import-total-amount {
  margin-left: 10px;
  font-size: 20px;
  font-weight: 600;
  color: #C49A7C;
}

/* 响应式适配 */
@media (max-width: 1024px) {
  .content-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
  
  .filter-bar {
    flex-direction: column;
  }
  
  .filter-select, .filter-date {
    width: 100%;
  }
}
</style>