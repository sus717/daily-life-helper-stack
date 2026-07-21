<template>
  <div class="category-container">
    <div class="page-header">
      <h2 class="page-title">分类管理</h2>
      <div class="header-actions">
        <el-button type="primary" size="small" @click="openAddParent">
          {{ showSubCategory ? '添加一级分类' : '添加分类' }}
        </el-button>
        <el-select v-model="currentModule" class="module-select" @change="fetchCategories">
          <el-option label="账单收入" value="bill_income"></el-option>
          <el-option label="账单支出" value="bill_expense"></el-option>
          <el-option label="临期管理分类" value="expiring"></el-option>
          <el-option label="生活收藏分类" value="collect"></el-option>
        </el-select>
      </div>
    </div>

    <div class="category-tree">
      <div v-for="parent in parentCategories" :key="parent.id" class="parent-item">
        <div class="parent-header">
          <span class="parent-name">{{ parent.name }}</span>
          <div class="parent-actions">
            <el-button type="text" size="small" @click="openEdit(parent)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button type="text" size="small" @click="handleDelete(parent)">
              <el-icon><Delete /></el-icon>
            </el-button>
            <el-button v-if="showSubCategory" type="primary" size="small" @click="openAddChild(parent)">
              添加子分类
            </el-button>
          </div>
        </div>
        
        <div v-if="showSubCategory" class="child-list">
          <div 
            v-for="child in getChildren(parent.id)" 
            :key="child.id" 
            class="child-item"
          >
            <span class="child-name">{{ child.name }}</span>
            <div class="child-actions">
              <el-button type="text" size="small" @click="openEdit(child)">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button type="text" size="small" @click="handleDelete(child)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
          <div v-if="getChildren(parent.id).length === 0" class="empty-child">
            暂无子分类
          </div>
        </div>
      </div>
      <div v-if="parentCategories.length === 0" class="empty-state">
        <el-icon><Plus /></el-icon>
        <p>暂无分类，点击上方按钮添加</p>
      </div>
    </div>

    <el-dialog :title="dialogTitle" v-model="showDialog" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称" required>
          <el-input v-model="form.name" placeholder="请输入分类名称"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCategory">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { Edit, Delete, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { categoryApi } from '../api/api'

// 兼容旧版遗留的 'bill' 模块名，统一映射到 'bill_income'
const storedModule = localStorage.getItem('categoryCurrentModule')
const currentModule = ref(storedModule === 'bill' ? 'bill_income' : (storedModule || 'bill_income'))
const categories = ref([])
const showDialog = ref(false)
const form = ref({
  id: null,
  name: '',
  parentId: null,
  moduleType: 'bill_income'
})

// 账单收入/支出是两级树形结构（父分类下挂子分类），其余模块为扁平列表
const showSubCategory = computed(() => {
  return currentModule.value === 'bill_income' || currentModule.value === 'bill_expense'
})

const dialogTitle = computed(() => {
  if (form.value.id) return '编辑分类'
  if (showSubCategory.value && form.value.parentId) return '添加子分类'
  return '添加分类'
})

const fetchCategories = async () => {
  try {
    const treeData = await categoryApi.list(currentModule.value)
    const flatData = []
    const flatten = (items) => {
      items.forEach(item => {
        flatData.push({ ...item, children: [] })
        if (item.children && Array.isArray(item.children)) {
          flatten(item.children)
        }
      })
    }
    flatten(treeData)
    categories.value = flatData
  } catch (error) {
    console.error('获取分类失败:', error)
    ElMessage.error('分类加载失败')
  }
}

const parentCategories = computed(() => {
  return categories.value.filter(c => !c.parentId || c.parentId === 0 || c.parentId === null)
})

const getChildren = (parentId) => {
  return categories.value.filter(c => Number(c.parentId) === Number(parentId))
}

const openAddParent = () => {
  form.value = {
    id: null,
    name: '',
    parentId: null,
    moduleType: currentModule.value
  }
  showDialog.value = true
}

const openAddChild = (parent) => {
  form.value = {
    id: null,
    name: '',
    parentId: parent.id,
    moduleType: currentModule.value
  }
  showDialog.value = true
}

const openEdit = (category) => {
  form.value = {
    id: category.id,
    name: category.name,
    parentId: category.parentId,
    moduleType: currentModule.value
  }
  showDialog.value = true
}

const handleDelete = (category) => {
  if (!confirm('确定要删除这个分类吗？')) return
  try {
    categoryApi.delete(category.id)
    ElMessage.success('删除成功')
    fetchCategories()
  } catch (error) {
    console.error('删除分类失败:', error)
    ElMessage.error(error.message || '删除失败')
  }
}

const saveCategory = async () => {
  if (!form.value.name.trim()) {
    ElMessage.warning('请输入分类名称')
    return
  }
  
  try {
    if (form.value.id) {
      await categoryApi.update(form.value)
      ElMessage.success('修改成功')
    } else {
      await categoryApi.add(form.value)
      ElMessage.success('添加成功')
    }
    showDialog.value = false
    fetchCategories()
  } catch (error) {
    console.error('保存分类失败:', error)
    ElMessage.error(error.message || '保存失败')
  }
}

onMounted(() => {
  fetchCategories()
})

watch(currentModule, (newModule) => {
  localStorage.setItem('categoryCurrentModule', newModule)
})
</script>

<style scoped>
.category-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #4A4039;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.module-select {
  width: 160px;
}

.category-tree {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.parent-item {
  margin-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 16px;
}

.parent-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.parent-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.parent-name {
  font-size: 16px;
  font-weight: 600;
  color: #4A4039;
}

.child-list {
  padding-left: 24px;
}

.child-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 8px;
  margin-bottom: 8px;
  background: #fafafa;
}

.child-item:hover {
  background: #f5f5f5;
}

.child-name {
  font-size: 14px;
  color: #6D635A;
}

.empty-child {
  padding: 12px;
  text-align: center;
  color: #999;
  font-size: 14px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #999;
}

.empty-state el-icon {
  font-size: 32px;
  margin-bottom: 12px;
}
</style>
