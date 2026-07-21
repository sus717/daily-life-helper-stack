<template>
  <div class="collect-container">
    <div class="page-header">
      <h2 class="page-title">生活收藏</h2>
      <div class="header-actions">
        <el-button class="add-btn" @click="showAddDialog = true">
          <el-icon><Plus /></el-icon>
          添加收藏
        </el-button>
        <div class="batch-actions" v-if="showBatchMode">
          <span>已选择 {{ selectedCollects.length }} 项</span>
          <el-button type="danger" size="small" @click="batchDeleteCollects">确认删除</el-button>
          <el-button size="small" @click="cancelBatchMode">取消</el-button>
        </div>
        <el-button v-if="!showBatchMode" class="batch-btn" @click="enterBatchMode">批量删除</el-button>
      </div>
    </div>

    <div class="search-bar">
      <el-input 
        v-model="keyword" 
        placeholder="搜索收藏标题或描述..." 
        clearable
        @input="handleSearch"
        @clear="handleSearch"
        class="search-input"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <div class="category-tabs">
      <div class="tab-list">
        <div 
          class="tab-item" 
          :class="{ active: activeCategory === 'all' }"
          @click="activeCategory = 'all'; handleCategoryChange()"
        >
          全部
        </div>
        <div 
          v-for="cat in categories" 
          :key="cat.id" 
          class="tab-item"
          :class="{ active: activeCategory === cat.id.toString() }"
          @click="activeCategory = cat.id.toString(); handleCategoryChange()"
        >
          {{ cat.name }}
        </div>
      </div>
    </div>

    <div class="collect-grid">
      <div
        class="collect-card"
        v-for="item in collectList"
        :key="item.id"
      >
        <div class="card-checkbox" v-if="showBatchMode">
          <el-checkbox v-model="item.selected" @change="toggleSelect(item)"></el-checkbox>
        </div>
        <div class="card-header">
          <span class="category-tag" :class="getCategoryClass(item.categoryId)">{{ getCategoryName(item.categoryId) }}</span>
          <span class="card-date">{{ formatTime(item.createTime) }}</span>
        </div>
        <div class="card-content">
          <div class="title-row">
            <h3>{{ item.title }}</h3>
            <a v-if="item.url" :href="item.url" target="_blank" class="link-icon" title="打开链接">
              <el-icon><Link /></el-icon>
            </a>
          </div>
          <p class="card-desc">{{ item.description }}</p>
          <div class="source-info" v-if="item.source">
            <el-icon><Share /></el-icon>
            <span>{{ item.source }}</span>
          </div>
        </div>
        <div class="card-footer">
          <div class="card-actions">
            <el-button class="action-btn" size="small" @click="toggleTop(item)" :class="{ 'is-top': item.isTop === 1 }">
              <el-icon><Top /></el-icon>
            </el-button>
            <el-button class="action-btn" size="small" @click="editCollect(item)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button class="action-btn" size="small" @click="deleteCollect(item.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
      <div class="empty-state" v-if="collectList.length === 0">
        <el-icon class="empty-icon"><CollectionTag /></el-icon>
        <p>暂无收藏内容</p>
        <el-button class="add-btn" @click="showAddDialog = true">去添加</el-button>
      </div>
    </div>

    <el-dialog :title="isEdit ? '编辑收藏' : '添加收藏'" v-model="showAddDialog" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="请输入标题"></el-input>
        </el-form-item>
        <el-form-item label="链接">
          <el-input v-model="form.url" placeholder="请输入链接地址"></el-input>
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option 
              v-for="cat in categories" 
              :key="cat.id" 
              :label="cat.name" 
              :value="cat.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.description" type="textarea" placeholder="请输入内容" :rows="4"></el-input>
        </el-form-item>
        <el-form-item label="来源">
          <el-select v-model="form.source" placeholder="请选择来源（选填）" style="width: 100%">
            <el-option label="小红书" value="小红书"></el-option>
            <el-option label="哔哩哔哩" value="哔哩哔哩"></el-option>
            <el-option label="抖音" value="抖音"></el-option>
            <el-option label="微博" value="微博"></el-option>
            <el-option label="知乎" value="知乎"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCollect">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { Plus, Edit, Delete, CollectionTag, Link, Share, Top, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { collectApi, categoryApi } from '../api/api'

const categories = ref([])
const collectList = ref([])
const activeCategory = ref(localStorage.getItem('collectActiveCategory') || 'all')
const keyword = ref('')
const selectedCollects = ref([])
const showBatchMode = ref(false)

const showAddDialog = ref(false)
const isEdit = ref(false)

const form = ref({
  id: null,
  title: '',
  url: '',
  description: '',
  categoryId: '',
  source: ''
})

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

const getCategoryName = (categoryId) => {
  const cat = categories.value.find(c => c.id === categoryId)
  return cat ? cat.name : '未分类'
}

const getCategoryClass = (categoryId) => {
  const cat = categories.value.find(c => c.id === categoryId)
  if (!cat) return 'tag-other'
  const nameMap = {
    '好物': 'tag-goods',
    '美食': 'tag-food',
    '学习': 'tag-study',
    '省钱小妙招': 'tag-save',
    '音乐': 'tag-music',
    '其他': 'tag-other'
  }
  return nameMap[cat.name] || 'tag-other'
}

const handleCategoryChange = () => {
  fetchCollects()
}

const fetchCategories = async () => {
  try {
    const data = await categoryApi.list('collect', 1)
    categories.value = data.map(cat => ({
      ...cat,
      children: Array.isArray(cat.children) ? cat.children : []
    }))
    await fetchCollects()
  } catch (error) {
    console.error('获取分类失败:', error)
    ElMessage.error('分类加载失败')
  }
}

const fetchCollects = async () => {
  try {
    const params = {}
    if (activeCategory.value !== 'all') {
      params.categoryId = Number(activeCategory.value)
    }
    if (keyword.value) {
      params.keyword = keyword.value
    }
    collectList.value = await collectApi.list(params)
  } catch (error) {
    console.error('获取收藏列表失败:', error)
    ElMessage.error('收藏列表加载失败')
  }
}

const handleSearch = () => {
  fetchCollects()
}

const resetForm = () => {
  form.value = {
    id: null,
    title: '',
    url: '',
    description: '',
    categoryId: '',
    source: ''
  }
  isEdit.value = false
}

const saveCollect = async () => {
  try {
    if (!form.value.title || !form.value.categoryId) {
      ElMessage.warning('请填写标题和分类')
      return
    }
    if (form.value.id) {
      await collectApi.update(form.value)
      ElMessage.success('修改成功')
    } else {
      await collectApi.add(form.value)
      ElMessage.success('添加成功')
    }
    showAddDialog.value = false
    resetForm()
    await fetchCollects()
  } catch (error) {
    console.error('保存收藏失败:', error)
    ElMessage.error('保存收藏失败')
  }
}

const editCollect = (item) => {
  form.value = { ...item }
  isEdit.value = true
  showAddDialog.value = true
}

const deleteCollect = async (id) => {
  try {
    await collectApi.delete(id)
    ElMessage.success('删除成功')
    await fetchCollects()
  } catch (error) {
    console.error('删除收藏失败:', error)
    ElMessage.error('删除收藏失败')
  }
}

const toggleTop = async (item) => {
  try {
    await collectApi.top(item.id)
    item.isTop = item.isTop === 1 ? 0 : 1
    ElMessage.success(item.isTop === 1 ? '置顶成功' : '取消置顶成功')
    await fetchCollects()
  } catch (error) {
    console.error('置顶失败:', error)
    ElMessage.error('操作失败')
  }
}

/** 切换收藏选中状态 */
const toggleSelect = (item) => {
  if (item.selected) {
    selectedCollects.value.push(item.id)
  } else {
    selectedCollects.value = selectedCollects.value.filter(id => id !== item.id)
  }
}

/** 进入批量删除模式 */
const enterBatchMode = () => {
  showBatchMode.value = true
}

/** 取消批量删除模式 */
const cancelBatchMode = () => {
  showBatchMode.value = false
  selectedCollects.value = []
  collectList.value.forEach(item => item.selected = false)
}

/** 批量删除收藏 */
const batchDeleteCollects = async () => {
  if (selectedCollects.value.length === 0) return
  if (!confirm(`确定要删除选中的 ${selectedCollects.value.length} 条收藏吗？`)) return
  try {
    await collectApi.deleteBatch(selectedCollects.value)
    ElMessage.success('批量删除成功')
    cancelBatchMode()
    await fetchCollects()
  } catch (error) {
    console.error('批量删除收藏失败:', error)
    ElMessage.error('批量删除失败')
  }
}

onMounted(() => {
  fetchCategories()
})

watch(activeCategory, (newCategory) => {
  localStorage.setItem('collectActiveCategory', newCategory)
})
</script>

<style scoped>
.collect-container {
  display: flex;
  flex-direction: column;
  gap: 30px;
  min-height: 100vh;
  background: linear-gradient(180deg, #FFFBF5 0%, #FFF8F0 50%, #FFFAF5 100%);
  padding: 30px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  margin: 20px 0;
}

.search-input {
  max-width: 400px;
}

.page-title {
  font-size: 26px;
  font-weight: 600;
  color: #5D4E37;
  letter-spacing: 1px;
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

.add-btn {
  background: linear-gradient(135deg, #D4B5A0 0%, #C49A7C 100%);
  border: none;
  border-radius: 25px;
  padding: 10px 25px;
  color: white;
  font-weight: 500;
  font-size: 14px;
  box-shadow: 0 4px 12px rgba(212, 181, 160, 0.3);
  transition: all 0.3s ease;
}

.add-btn:hover {
  background: linear-gradient(135deg, #C49A7C 0%, #B48A6C 100%);
  box-shadow: 0 6px 16px rgba(212, 181, 160, 0.4);
  transform: translateY(-1px);
}

.add-btn:active {
  transform: translateY(0);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.batch-btn {
  background: transparent;
  border: 1px solid #E07070;
  border-radius: 25px;
  padding: 10px 20px;
  color: #E07070;
  font-weight: 500;
  font-size: 14px;
  transition: all 0.3s ease;
}

.batch-btn:hover {
  background: rgba(224, 112, 112, 0.1);
  border-color: #D06060;
  color: #D06060;
}

.collect-grid {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 15px 20px;
  box-shadow: 0 2px 15px rgba(212, 181, 160, 0.1);
}

.tab-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.tab-item {
  padding: 10px 22px;
  border-radius: 25px;
  color: #8B7A6B;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fff;
  border: 1px solid #E8D5C4;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 70px;
}

.tab-item:hover {
  background: linear-gradient(135deg, #FFF3E6 0%, #FFEDE0 100%);
  border-color: #D4B5A0;
  color: #7A6B5A;
}

.tab-item.active {
  background: linear-gradient(135deg, #D4B5A0 0%, #C49A7C 100%);
  color: #fff;
  border-color: #C49A7C;
  box-shadow: 0 4px 12px rgba(212, 181, 160, 0.3);
}

.collect-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 28px;
}

.collect-card {
  background: #FFFBF5;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(212, 181, 160, 0.1);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  border: 1px solid rgba(212, 181, 160, 0.15);
  position: relative;
}

.collect-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 25px rgba(212, 181, 160, 0.18), 0 0 20px rgba(255, 230, 180, 0.2);
}

.card-checkbox {
  position: absolute;
  top: 12px;
  left: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  padding-left: 28px;
}

.category-tag {
  padding: 4px 12px;
  font-size: 12px;
  border-radius: 12px;
  font-weight: 500;
}

.tag-goods {
  background: rgba(255, 200, 150, 0.3);
  color: #C47D5C;
}

.tag-food {
  background: rgba(255, 180, 180, 0.3);
  color: #D47878;
}

.tag-study {
  background: rgba(180, 200, 255, 0.3);
  color: #6B8AC4;
}

.tag-save {
  background: rgba(200, 255, 180, 0.3);
  color: #78C478;
}

.tag-music {
  background: rgba(200, 180, 255, 0.3);
  color: #8B7AC4;
}

.tag-other {
  background: rgba(200, 200, 200, 0.3);
  color: #8B8B8B;
}

.card-date {
  font-size: 12px;
  color: #A89A8A;
}

.card-content {
  margin-bottom: 18px;
}

.title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.title-row h3 {
  font-size: 18px;
  font-weight: 600;
  color: #5D4E37;
  margin: 0;
  line-height: 1.4;
}

.link-icon {
  color: #C49A7C;
  font-size: 18px;
  transition: all 0.3s ease;
}

.link-icon:hover {
  color: #A47A5C;
  transform: scale(1.1);
}

.card-desc {
  font-size: 14px;
  color: #9A8A7A;
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 12px;
}

.source-info {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #B8A89A;
}

.card-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 15px;
  border-top: 1px solid rgba(212, 181, 160, 0.15);
}

.card-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  color: #B8A89A;
  font-size: 14px;
  padding: 4px 8px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.action-btn:hover {
  color: #C49A7C;
  background: rgba(212, 181, 160, 0.15);
}

.action-btn.is-top {
  color: #FFB74D;
}

.empty-state {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 40px;
  color: #B8A89A;
  gap: 15px;
}

.empty-icon {
  font-size: 56px;
  margin-bottom: 10px;
  color: #D4B5A0;
}

.empty-state p {
  font-size: 16px;
  color: #9A8A7A;
}

@media (max-width: 768px) {
  .collect-container {
    padding: 20px;
    gap: 20px;
  }

  .collect-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .collect-card {
    padding: 20px;
  }

  .page-title {
    font-size: 22px;
  }
}
</style>