<template>
  <div class="category-manage">
    <div class="page-header">
      <h2 class="page-title">分类管理</h2>
    </div>
    
    <el-card>
      <div class="filter-bar">
        <div class="filter-left">
          <el-input v-model="searchForm.keyword" placeholder="搜索分类名称" clearable @keyup.enter="loadCategories" style="width: 250px;">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" icon="Search" @click="loadCategories">搜索</el-button>
          <el-button icon="Refresh" @click="resetSearch">重置</el-button>
        </div>
        <div class="filter-right">
          <el-button type="primary" @click="handleAddRoot">
            <el-icon><Plus /></el-icon>
            新增顶级分类
          </el-button>
        </div>
      </div>

      <el-table 
        :data="categories" 
        v-loading="loading" 
        row-key="id"
        :default-expand-all="true"
        border
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column label="图标" width="100">
          <template #default="{ row }">
            <el-icon v-if="row.icon" :size="24"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="分类图片" width="100">
          <template #default="{ row }">
            <el-image v-if="row.image" :src="row.image" :preview-src-list="[row.image]" fit="cover" class="category-image" />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="100" sortable>
          <template #default="{ row }">
            <el-input-number v-model="row.sort" :min="0" size="small" @change="handleSortChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch 
              v-model="row.status" 
              :active-value="1" 
              :inactive-value="0"
              @change="handleStatusChange(row)"
              active-text="启用"
              inactive-text="禁用"
            />
          </template>
        </el-table-column>
        <el-table-column label="商品数量" width="100">
          <template #default="{ row }">
            <el-tag type="primary" size="small">{{ row.productCount || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="handleAddChild(row)">
              <el-icon><Plus /></el-icon>
              添加子分类
            </el-button>
            <el-button type="success" text @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" text @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="父级分类">
          <el-cascader
            v-model="form.parentId"
            :options="categoryOptions"
            :props="{ checkStrictly: true, value: 'id', label: 'name', children: 'children' }"
            placeholder="选择父级分类（不选为顶级分类）"
            clearable
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类图标" prop="icon">
          <el-select v-model="form.icon" placeholder="请选择图标" clearable style="width: 100%;">
            <el-option v-for="icon in iconList" :key="icon" :label="icon" :value="icon">
              <el-icon><component :is="icon" /></el-icon>
              <span style="margin-left: 8px;">{{ icon }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分类图片" prop="image">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
          >
            <el-image v-if="form.image" :src="form.image" fit="cover" class="upload-image" />
            <el-icon v-else :size="40" class="upload-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入分类描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getCategoryTree, addCategory, updateCategory, deleteCategory, updateCategorySort, updateCategoryStatus } from '../../api/category'
import { formatDate } from '../../utils'
import { useUserStore } from '../../store/modules/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const categories = ref([])
const categoryOptions = ref([])

const searchForm = reactive({
  keyword: ''
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  id: '',
  parentId: [],
  name: '',
  icon: '',
  image: '',
  sort: 0,
  status: 1,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  sort: [{ required: true, message: '请输入排序', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const iconList = [
  'Goods', 'Monitor', 'Iphone', 'Headset', 'Camera', 'VideoCamera',
  'Suitcase', 'Tshirt', 'Van', 'Box', 'Food', 'IceCream',
  'HomeFilled', 'Sofa', 'Bed', 'Bathroom', 'KnifeFork', 'CoffeeCup',
  'Beauty', 'Lipstick', 'Perfume', 'Brush', 'MagicStick', 'Present'
]

const dialogTitle = computed(() => {
  if (isEdit.value) return '编辑分类'
  if (form.parentId?.length) return '新增子分类'
  return '新增顶级分类'
})

const uploadUrl = '/api/upload'
const uploadHeaders = {
  Authorization: `Bearer ${userStore.token}`
}

const buildCategoryOptions = (list) => {
  return list.map(item => ({
    id: item.id,
    name: item.name,
    children: item.children?.length ? buildCategoryOptions(item.children) : []
  }))
}

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getCategoryTree(searchForm.keyword)
    categories.value = res.data || mockCategories
    categoryOptions.value = buildCategoryOptions(categories.value)
  } catch (error) {
    console.error('加载分类列表失败:', error)
    categories.value = mockCategories
    categoryOptions.value = buildCategoryOptions(mockCategories)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.keyword = ''
  loadCategories()
}

const handleAddRoot = () => {
  isEdit.value = false
  Object.assign(form, {
    id: '',
    parentId: [],
    name: '',
    icon: '',
    image: '',
    sort: 0,
    status: 1,
    description: ''
  })
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  isEdit.value = false
  Object.assign(form, {
    id: '',
    parentId: [row.id],
    name: '',
    icon: '',
    image: '',
    sort: 0,
    status: 1,
    description: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    ...row,
    parentId: row.parentId ? [row.parentId] : []
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    if (row.children?.length) {
      ElMessage.warning('该分类下存在子分类，请先删除子分类')
      return
    }
    if (row.productCount > 0) {
      ElMessage.warning('该分类下存在商品，请先处理商品')
      return
    }
    await ElMessageBox.confirm(`确定要删除分类 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    loadCategories()
  } catch {
  }
}

const handleStatusChange = async (row) => {
  try {
    await updateCategoryStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '分类已启用' : '分类已禁用')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

const handleSortChange = async (row) => {
  try {
    await updateCategorySort(row.id, row.sort)
    ElMessage.success('排序更新成功')
  } catch (error) {
    console.error('排序更新失败:', error)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitLoading.value = true
    
    const submitData = {
      ...form,
      parentId: form.parentId?.[form.parentId.length - 1] || 0
    }
    
    if (isEdit.value) {
      await updateCategory(form.id, submitData)
      ElMessage.success('更新成功')
    } else {
      await addCategory(submitData)
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    loadCategories()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleImageSuccess = (response) => {
  form.image = response.data?.url || response.url
}

const beforeImageUpload = (file) => {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('图片只能是 JPG 或 PNG 格式!')
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
  }
  return isJPG && isLt2M
}

const mockCategories = [
  {
    id: 1,
    name: '电子产品',
    icon: 'Monitor',
    image: '',
    sort: 1,
    status: 1,
    productCount: 156,
    createTime: Date.now() - 86400000 * 60,
    parentId: 0,
    children: [
      {
        id: 11,
        name: '手机数码',
        icon: 'Iphone',
        image: '',
        sort: 1,
        status: 1,
        productCount: 56,
        createTime: Date.now() - 86400000 * 50,
        parentId: 1,
        children: [
          { id: 111, name: '智能手机', icon: 'Iphone', image: '', sort: 1, status: 1, productCount: 28, createTime: Date.now() - 86400000 * 40, parentId: 11, children: [] },
          { id: 112, name: '平板电脑', icon: 'Monitor', image: '', sort: 2, status: 1, productCount: 15, createTime: Date.now() - 86400000 * 35, parentId: 11, children: [] },
          { id: 113, name: '智能手表', icon: 'Watch', image: '', sort: 3, status: 1, productCount: 13, createTime: Date.now() - 86400000 * 30, parentId: 11, children: [] }
        ]
      },
      {
        id: 12,
        name: '电脑办公',
        icon: 'Monitor',
        image: '',
        sort: 2,
        status: 1,
        productCount: 45,
        createTime: Date.now() - 86400000 * 45,
        parentId: 1,
        children: [
          { id: 121, name: '笔记本电脑', icon: 'Monitor', image: '', sort: 1, status: 1, productCount: 20, createTime: Date.now() - 86400000 * 38, parentId: 12, children: [] },
          { id: 122, name: '台式电脑', icon: 'Monitor', image: '', sort: 2, status: 1, productCount: 15, createTime: Date.now() - 86400000 * 36, parentId: 12, children: [] },
          { id: 123, name: '外设配件', icon: 'Headset', image: '', sort: 3, status: 1, productCount: 10, createTime: Date.now() - 86400000 * 34, parentId: 12, children: [] }
        ]
      },
      {
        id: 13,
        name: '影音娱乐',
        icon: 'VideoCamera',
        image: '',
        sort: 3,
        status: 1,
        productCount: 55,
        createTime: Date.now() - 86400000 * 48,
        parentId: 1,
        children: [
          { id: 131, name: '耳机音响', icon: 'Headset', image: '', sort: 1, status: 1, productCount: 30, createTime: Date.now() - 86400000 * 32, parentId: 13, children: [] },
          { id: 132, name: '电视投影', icon: 'VideoCamera', image: '', sort: 2, status: 1, productCount: 25, createTime: Date.now() - 86400000 * 28, parentId: 13, children: [] }
        ]
      }
    ]
  },
  {
    id: 2,
    name: '服装鞋帽',
    icon: 'Tshirt',
    image: '',
    sort: 2,
    status: 1,
    productCount: 234,
    createTime: Date.now() - 86400000 * 55,
    parentId: 0,
    children: [
      {
        id: 21,
        name: '男装',
        icon: 'Suitcase',
        image: '',
        sort: 1,
        status: 1,
        productCount: 89,
        createTime: Date.now() - 86400000 * 42,
        parentId: 2,
        children: []
      },
      {
        id: 22,
        name: '女装',
        icon: 'Tshirt',
        image: '',
        sort: 2,
        status: 1,
        productCount: 105,
        createTime: Date.now() - 86400000 * 40,
        parentId: 2,
        children: []
      },
      {
        id: 23,
        name: '鞋靴',
        icon: 'Van',
        image: '',
        sort: 3,
        status: 1,
        productCount: 40,
        createTime: Date.now() - 86400000 * 38,
        parentId: 2,
        children: []
      }
    ]
  },
  {
    id: 3,
    name: '食品饮料',
    icon: 'Food',
    image: '',
    sort: 3,
    status: 1,
    productCount: 178,
    createTime: Date.now() - 86400000 * 50,
    parentId: 0,
    children: [
      {
        id: 31,
        name: '休闲零食',
        icon: 'IceCream',
        image: '',
        sort: 1,
        status: 1,
        productCount: 78,
        createTime: Date.now() - 86400000 * 35,
        parentId: 3,
        children: []
      },
      {
        id: 32,
        name: '酒水饮料',
        icon: 'CoffeeCup',
        image: '',
        sort: 2,
        status: 1,
        productCount: 56,
        createTime: Date.now() - 86400000 * 33,
        parentId: 3,
        children: []
      },
      {
        id: 33,
        name: '粮油调味',
        icon: 'KnifeFork',
        image: '',
        sort: 3,
        status: 1,
        productCount: 44,
        createTime: Date.now() - 86400000 * 30,
        parentId: 3,
        children: []
      }
    ]
  },
  {
    id: 4,
    name: '家居用品',
    icon: 'HomeFilled',
    image: '',
    sort: 4,
    status: 1,
    productCount: 145,
    createTime: Date.now() - 86400000 * 48,
    parentId: 0,
    children: [
      {
        id: 41,
        name: '家具家纺',
        icon: 'Bed',
        image: '',
        sort: 1,
        status: 1,
        productCount: 56,
        createTime: Date.now() - 86400000 * 32,
        parentId: 4,
        children: []
      },
      {
        id: 42,
        name: '家用电器',
        icon: 'Sofa',
        image: '',
        sort: 2,
        status: 1,
        productCount: 89,
        createTime: Date.now() - 86400000 * 30,
        parentId: 4,
        children: []
      }
    ]
  },
  {
    id: 5,
    name: '美妆护肤',
    icon: 'Beauty',
    image: '',
    sort: 5,
    status: 1,
    productCount: 189,
    createTime: Date.now() - 86400000 * 45,
    parentId: 0,
    children: [
      {
        id: 51,
        name: '护肤',
        icon: 'Perfume',
        image: '',
        sort: 1,
        status: 1,
        productCount: 98,
        createTime: Date.now() - 86400000 * 28,
        parentId: 5,
        children: []
      },
      {
        id: 52,
        name: '彩妆',
        icon: 'Lipstick',
        image: '',
        sort: 2,
        status: 1,
        productCount: 67,
        createTime: Date.now() - 86400000 * 26,
        parentId: 5,
        children: []
      },
      {
        id: 53,
        name: '个护',
        icon: 'Brush',
        image: '',
        sort: 3,
        status: 1,
        productCount: 24,
        createTime: Date.now() - 86400000 * 24,
        parentId: 5,
        children: []
      }
    ]
  }
]

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.category-manage {
  padding: 0;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  margin: 0;
  color: #333;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.filter-left {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.filter-right {
  display: flex;
  gap: 10px;
}

.category-image {
  width: 50px;
  height: 50px;
  border-radius: 4px;
}

.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: border-color 0.3s;
    width: 80px;
    height: 80px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  :deep(.el-upload:hover) {
    border-color: #409EFF;
  }

  .upload-image {
    width: 80px;
    height: 80px;
    border-radius: 6px;
  }

  .upload-icon {
    color: #8c939d;
  }
}
</style>
