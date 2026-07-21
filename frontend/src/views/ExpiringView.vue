<template>
  <div class="expiring-container">
    <div class="page-header">
      <h2 class="page-title">临期物品管理</h2>
      <div class="header-actions">
        <el-button type="danger" @click="clearExpired">
          <el-icon><Delete /></el-icon>
          一键清除已过期
        </el-button>
        <el-button type="primary" @click="showAddDialog = true">
          <el-icon><Plus /></el-icon>
          添加物品
        </el-button>
      </div>
    </div>

    <div class="category-filter">
      <div class="filter-section">
        <span class="filter-label">分类筛选</span>
        <el-select v-model="selectedCategory" placeholder="全部分类" class="filter-select">
          <el-option label="全部" :value="0"></el-option>
          <el-option 
            v-for="cat in categories" 
            :key="cat.id" 
            :label="cat.name" 
            :value="cat.id"
          ></el-option>
        </el-select>
      </div>
      <div class="stats-summary">
        <span class="stat-item">
          <span class="stat-value">{{ expiringList.length }}</span>
          <span class="stat-label">件物品</span>
        </span>
        <span class="stat-item">
          <span class="stat-value text-warning">{{ expiringCount }}</span>
          <span class="stat-label">临期</span>
        </span>
        <span class="stat-item">
          <span class="stat-value text-red">{{ expiredCount }}</span>
          <span class="stat-label">已过期</span>
        </span>
      </div>
    </div>

    <div class="expiring-list">
      <div 
        class="expiring-card" 
        v-for="item in expiringList" 
        :key="item.id"
        :class="{ 
          'card-expiring': item.status === 'expiring',
          'card-expired': item.status === 'expired'
        }"
      >
        <div class="card-status-bar" :class="item.status"></div>
        <div class="card-content">
          <div class="card-header">
            <div class="item-info">
              <h3 class="item-name">{{ item.name }}</h3>
              <span class="category-tag">{{ getCategoryName(item.categoryId) }}</span>
            </div>
            <div class="item-status" :class="item.status">
              <el-icon><Clock /></el-icon>
              <span>{{ item.statusText }}</span>
            </div>
          </div>
          
          <div class="expiration-info">
            <div class="info-item">
              <span class="info-label">过期时间</span>
              <span class="info-value">{{ formatDate(item.expireDate) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">剩余天数</span>
              <span class="info-value" :class="getDaysClass(item.remainingDays)">
                {{ item.remainingDays >= 0 ? item.remainingDays + ' 天' : '已过期' }}
              </span>
            </div>
            <div class="info-item" v-if="item.remark">
              <span class="info-label">备注</span>
              <span class="info-value">{{ item.remark }}</span>
            </div>
          </div>

          <div class="card-footer">
            <span class="create-time">{{ formatDate(item.createTime) }}</span>
            <div class="card-actions">
              <el-button type="text" size="small" @click="editExpiring(item)">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button type="text" size="small" @click="deleteExpiring(item.id)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>
      <div class="empty-state" v-if="expiringList.length === 0">
        <el-icon class="empty-icon"><Box /></el-icon>
        <p>暂无临期物品记录</p>
      </div>
    </div>

    <el-dialog :title="isEdit ? '编辑临期物品' : '添加临期物品'" v-model="showAddDialog" width="450px" @close="resetForm">
      <el-form :model="form" label-width="80px">
        <el-form-item label="物品名称">
          <el-input v-model="form.name" placeholder="请输入物品名称"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option 
              v-for="cat in categories" 
              :key="cat.id" 
              :label="cat.name" 
              :value="cat.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="过期时间">
          <el-date-picker v-model="form.expireDate" type="date" placeholder="选择过期时间" value-format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveExpiring">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { Plus, Clock, Edit, Delete, Box } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { expiringApi, categoryApi } from '../api/api'

const categories = ref([])
const expiringList = ref([])
const selectedCategory = ref(0)

const showAddDialog = ref(false)
const isEdit = ref(false)

const form = ref({
  id: null,
  name: '',
  categoryId: '',
  expireDate: '',
  remark: ''
})

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

const getCategoryName = (categoryId) => {
  const cat = categories.value.find(c => c.id === categoryId)
  return cat ? cat.name : '未分类'
}

const getDaysClass = (days) => {
  if (days < 0) return 'text-red'
  if (days <= 7) return 'text-warning'
  return 'text-green'
}

const expiringCount = computed(() => {
  return expiringList.value.filter(item => item.status === 'expiring').length
})

const expiredCount = computed(() => {
  return expiringList.value.filter(item => item.status === 'expired').length
})

const fetchCategories = async () => {
  try {
    categories.value = await categoryApi.list('expiring', 1)
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchExpiring = async () => {
  try {
    const params = selectedCategory.value > 0 
      ? { categoryId: selectedCategory.value }
      : {}
    expiringList.value = await expiringApi.list(params)
  } catch (error) {
    console.error('获取临期物品列表失败:', error)
  }
}

const resetForm = () => {
  form.value = { id: null, name: '', categoryId: '', expireDate: '', remark: '' }
  isEdit.value = false
}

const saveExpiring = async () => {
  try {
    if (!form.value.name || !form.value.categoryId || !form.value.expireDate) {
      alert('请填写完整信息')
      return
    }
    const submitData = { ...form.value }
    if (submitData.expireDate instanceof Date) {
      const year = submitData.expireDate.getFullYear()
      const month = String(submitData.expireDate.getMonth() + 1).padStart(2, '0')
      const day = String(submitData.expireDate.getDate()).padStart(2, '0')
      submitData.expireDate = `${year}-${month}-${day}`
    }
    if (isEdit.value) {
      await expiringApi.update(submitData)
    } else {
      await expiringApi.add(submitData)
    }
    showAddDialog.value = false
    resetForm()
    await fetchExpiring()
  } catch (error) {
    console.error('保存临期物品失败:', error)
  }
}

const editExpiring = (item) => {
  form.value = { ...item, expireDate: item.expireDate ? new Date(item.expireDate) : '' }
  isEdit.value = true
  showAddDialog.value = true
}

const deleteExpiring = async (id) => {
  if (!confirm('确定要删除这条记录吗？')) return
  try {
    await expiringApi.delete(id)
    await fetchExpiring()
  } catch (error) {
    console.error('删除临期物品失败:', error)
  }
}

const clearExpired = async () => {
  if (expiredCount.value === 0) {
    ElMessage.info('当前没有已过期的物品')
    return
  }
  if (!confirm('确定要清除所有已过期的物品吗？此操作不可恢复。')) return
  try {
    await expiringApi.deleteExpired()
    ElMessage.success('已过期物品清除成功')
    await fetchExpiring()
  } catch (error) {
    console.error('清除已过期物品失败:', error)
    ElMessage.error('清除失败')
  }
}

watch(selectedCategory, () => {
  fetchExpiring()
})

onMounted(() => {
  fetchCategories()
  fetchExpiring()
})
</script>

<style scoped>
.expiring-container {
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

.header-actions {
  display: flex;
  gap: 10px;
}

.category-filter {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.filter-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.filter-label {
  font-size: 14px;
  color: #666;
}

.filter-select {
  width: 180px;
}

.stats-summary {
  display: flex;
  gap: 30px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #333;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

.text-red {
  color: #e74c3c;
}

.text-warning {
  color: #f39c12;
}

.text-green {
  color: #27ae60;
}

.expiring-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.expiring-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  display: flex;
  transition: all 0.3s ease;
}

.expiring-card:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.card-expiring {
  border-left: 4px solid #f39c12;
  background-color: rgba(243, 156, 18, 0.12);
  box-shadow: 0 4px 20px rgba(243, 156, 18, 0.2);
  border-radius: 12px;
}

.card-expired {
  border-left: 4px solid #e74c3c;
  background-color: rgba(231, 76, 60, 0.08);
  box-shadow: 0 4px 20px rgba(231, 76, 60, 0.2);
}



.card-status-bar {
  width: 6px;
  flex-shrink: 0;
}

.card-status-bar.expiring {
  background: linear-gradient(180deg, #f39c12, #e67e22);
}

.card-status-bar.expired {
  background: linear-gradient(180deg, #e74c3c, #c0392b);
}



.card-status-bar.normal {
  background: linear-gradient(180deg, #27ae60, #2ecc71);
}



.card-content {
  flex: 1;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.item-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.item-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.category-tag {
  padding: 3px 10px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  font-size: 12px;
  border-radius: 4px;
}

.item-status {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 13px;
}

.item-status.normal {
  background: #d5f5e3;
  color: #27ae60;
}

.item-status.expiring {
  background: #fff3cd;
  color: #f39c12;
}

.item-status.expired {
  background: #f8d7da;
  color: #e74c3c;
}

.expiration-info {
  display: flex;
  flex-wrap: wrap;
  gap: 25px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.info-label {
  font-size: 12px;
  color: #999;
}

.info-value {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.create-time {
  font-size: 12px;
  color: #999;
}

.card-actions {
  display: flex;
  gap: 10px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px;
  color: #999;
  background: white;
  border-radius: 12px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.empty-state p {
  font-size: 16px;
}

@media (max-width: 768px) {
  .category-filter {
    flex-direction: column;
    gap: 15px;
  }
  
  .stats-summary {
    gap: 20px;
  }
  
  .expiration-info {
    gap: 15px;
  }
}
</style>
