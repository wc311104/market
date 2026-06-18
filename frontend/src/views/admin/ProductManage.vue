<template>
  <div class="product-manage">
    <div class="page-header">
      <h2 class="page-title">商品管理</h2>
    </div>
    
    <el-card>
      <div class="filter-bar">
        <div class="filter-left">
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable @change="loadProducts" style="width: 150px;">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable @change="loadProducts" style="width: 120px;">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
          <el-input v-model="searchForm.keyword" placeholder="搜索商品名称" clearable @keyup.enter="loadProducts" style="width: 250px;">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" icon="Search" @click="loadProducts">搜索</el-button>
          <el-button icon="Refresh" @click="resetSearch">重置</el-button>
        </div>
        <div class="filter-right">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增商品
          </el-button>
          <el-button type="success" :disabled="!selectedProducts.length" @click="handleBatchOnSale">
            <el-icon><Top /></el-icon>
            批量上架
          </el-button>
          <el-button type="warning" :disabled="!selectedProducts.length" @click="handleBatchOffSale">
            <el-icon><Bottom /></el-icon>
            批量下架
          </el-button>
          <el-button type="danger" :disabled="!selectedProducts.length" @click="handleBatchDelete">
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </div>
      </div>

      <el-table 
        :data="products" 
        v-loading="loading" 
        style="width: 100%"
        @selection-change="handleSelectionChange"
        border
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" sortable />
        <el-table-column label="商品图片" width="100">
          <template #default="{ row }">
            <el-image :src="row.image" :preview-src-list="[row.image]" fit="cover" class="product-image" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column label="价格" width="120" sortable>
          <template #default="{ row }">
            <div class="price-info">
              <span class="price">¥{{ row.price?.toFixed(2) }}</span>
              <span v-if="row.originalPrice" class="original-price">¥{{ row.originalPrice?.toFixed(2) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" sortable>
          <template #default="{ row }">
            <el-tag :type="row.stock < 10 ? 'danger' : row.stock < 50 ? 'warning' : 'success'" size="small">
              {{ row.stock }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="100" sortable />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch 
              v-model="row.status" 
              :active-value="1" 
              :inactive-value="0"
              @change="handleStatusChange(row)"
              active-text="上架"
              inactive-text="下架"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" sortable>
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" text v-if="row.status === 0" @click="handleOnSale(row)">上架</el-button>
            <el-button type="warning" text v-else @click="handleOffSale(row)">下架</el-button>
            <el-button type="danger" text @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadProducts"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="800px" destroy-on-close>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="售价" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="原价" prop="originalPrice">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品图片" prop="image">
          <el-upload
            :action="uploadUrl"
            :headers="uploadHeaders"
            list-type="picture-card"
            :limit="5"
            :file-list="imageList"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
            :on-remove="handleImageRemove"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">只能上传 jpg/png 文件，且不超过 2MB</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="SKU规格" prop="skus">
          <el-button type="primary" text @click="addSku">
            <el-icon><Plus /></el-icon>
            添加规格
          </el-button>
          <el-table :data="form.skus" style="width: 100%; margin-top: 10px;" border>
            <el-table-column prop="spec" label="规格名称" width="150">
              <template #default="{ row }">
                <el-input v-model="row.spec" placeholder="如：颜色、尺寸" />
              </template>
            </el-table-column>
            <el-table-column prop="value" label="规格值">
              <template #default="{ row }">
                <el-input v-model="row.value" placeholder="如：红色、XL" />
              </template>
            </el-table-column>
            <el-table-column prop="price" label="加价" width="120">
              <template #default="{ row }">
                <el-input-number v-model="row.price" :min="0" :precision="2" />
              </template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="120">
              <template #default="{ row }">
                <el-input-number v-model="row.stock" :min="0" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ $index }">
                <el-button type="danger" text @click="removeSku($index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
        <el-form-item label="商品状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="5" placeholder="请输入商品描述" />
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
import { ref, reactive, onMounted } from 'vue'
import { getProductList, addProduct, updateProduct, deleteProduct, updateProductStatus } from '../../api/product'
import { getCategoryList } from '../../api/category'
import { formatDate } from '../../utils'
import { useUserStore } from '../../store/modules/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const products = ref([])
const categories = ref([])
const selectedProducts = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  categoryId: '',
  status: '',
  keyword: ''
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const imageList = ref([])

const form = reactive({
  id: '',
  name: '',
  categoryId: '',
  price: 0,
  originalPrice: 0,
  stock: 0,
  status: 1,
  description: '',
  image: '',
  images: [],
  skus: []
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入商品库存', trigger: 'blur' }],
  status: [{ required: true, message: '请选择商品状态', trigger: 'change' }]
}

const uploadUrl = '/api/upload'
const uploadHeaders = {
  Authorization: `Bearer ${userStore.token}`
}

const handleSelectionChange = (val) => {
  selectedProducts.value = val
}

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data || mockCategories
  } catch (error) {
    console.error('加载分类失败:', error)
    categories.value = mockCategories
  }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getProductList({
      page: page.value,
      pageSize: pageSize.value,
      ...searchForm
    })
    products.value = res.data?.list || mockProducts
    total.value = res.data?.total || mockProducts.length
  } catch (error) {
    console.error('加载商品列表失败:', error)
    products.value = mockProducts
    total.value = mockProducts.length
  } finally {
    loading.value = false
  }
}

const handleSizeChange = () => {
  page.value = 1
  loadProducts()
}

const resetSearch = () => {
  searchForm.categoryId = ''
  searchForm.status = ''
  searchForm.keyword = ''
  loadProducts()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: '',
    name: '',
    categoryId: '',
    price: 0,
    originalPrice: 0,
    stock: 0,
    status: 1,
    description: '',
    image: '',
    images: [],
    skus: []
  })
  imageList.value = []
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row, skus: row.skus || [] })
  imageList.value = form.images?.map((url, index) => ({
    name: `image-${index}`,
    url
  })) || []
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除商品 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    loadProducts()
  } catch {
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedProducts.value.length} 个商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await Promise.all(selectedProducts.value.map(product => deleteProduct(product.id)))
    ElMessage.success('批量删除成功')
    loadProducts()
  } catch {
  }
}

const handleStatusChange = async (row) => {
  try {
    await updateProductStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '商品已上架' : '商品已下架')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

const handleOnSale = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要上架商品 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await updateProductStatus(row.id, 1)
    row.status = 1
    ElMessage.success('上架成功')
  } catch {
  }
}

const handleOffSale = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要下架商品 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateProductStatus(row.id, 0)
    row.status = 0
    ElMessage.success('下架成功')
  } catch {
  }
}

const handleBatchOnSale = async () => {
  try {
    await ElMessageBox.confirm(`确定要上架选中的 ${selectedProducts.value.length} 个商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    await Promise.all(selectedProducts.value.map(product => updateProductStatus(product.id, 1)))
    ElMessage.success('批量上架成功')
    loadProducts()
  } catch {
  }
}

const handleBatchOffSale = async () => {
  try {
    await ElMessageBox.confirm(`确定要下架选中的 ${selectedProducts.value.length} 个商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await Promise.all(selectedProducts.value.map(product => updateProductStatus(product.id, 0)))
    ElMessage.success('批量下架成功')
    loadProducts()
  } catch {
  }
}

const addSku = () => {
  form.skus.push({
    spec: '',
    value: '',
    price: 0,
    stock: 0
  })
}

const removeSku = (index) => {
  form.skus.splice(index, 1)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitLoading.value = true
    
    form.images = imageList.value.map(item => item.url)
    form.image = form.images[0] || ''
    
    if (isEdit.value) {
      await updateProduct(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await addProduct(form)
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    loadProducts()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleImageSuccess = (response, file) => {
  imageList.value.push({
    name: file.name,
    url: response.data?.url || response.url
  })
}

const handleImageRemove = (file) => {
  const index = imageList.value.findIndex(item => item.name === file.name)
  if (index > -1) {
    imageList.value.splice(index, 1)
  }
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
  { id: 1, name: '电子产品' },
  { id: 2, name: '服装鞋帽' },
  { id: 3, name: '食品饮料' },
  { id: 4, name: '家居用品' },
  { id: 5, name: '美妆护肤' }
]

const mockProducts = [
  { id: 1, name: 'iPhone 15 Pro Max 256GB', categoryId: 1, categoryName: '电子产品', price: 9999, originalPrice: 10999, stock: 156, sales: 1256, status: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20smartphone%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 30, skus: [] },
  { id: 2, name: 'MacBook Pro 14寸 M3 Pro', categoryId: 1, categoryName: '电子产品', price: 17999, originalPrice: 19999, stock: 89, sales: 892, status: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 25, skus: [] },
  { id: 3, name: 'AirPods Pro 2代', categoryId: 1, categoryName: '电子产品', price: 1899, originalPrice: 1999, stock: 5, sales: 756, status: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202%20wireless%20earbuds%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 20, skus: [] },
  { id: 4, name: 'Nike Air Max 270 运动鞋', categoryId: 2, categoryName: '服装鞋帽', price: 1199, originalPrice: 1399, stock: 234, sales: 567, status: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Nike%20Air%20Max%20270%20sneakers%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 15, skus: [] },
  { id: 5, name: 'Levi\'s 501 经典牛仔裤', categoryId: 2, categoryName: '服装鞋帽', price: 799, originalPrice: 899, stock: 0, sales: 456, status: 0, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Levi%27s%20501%20jeans%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 10, skus: [] },
  { id: 6, name: 'Dyson V15 无线吸尘器', categoryId: 4, categoryName: '家居用品', price: 4999, originalPrice: 5499, stock: 67, sales: 389, status: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Dyson%20V15%20vacuum%20cleaner%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 8, skus: [] },
  { id: 7, name: 'SK-II 神仙水 230ml', categoryId: 5, categoryName: '美妆护肤', price: 1590, originalPrice: 1790, stock: 45, sales: 345, status: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=SK-II%20facial%20treatment%20essence%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 6, skus: [] },
  { id: 8, name: '三只松鼠 坚果大礼包', categoryId: 3, categoryName: '食品饮料', price: 199, originalPrice: 259, stock: 567, sales: 892, status: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=mixed%20nuts%20gift%20box%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 4, skus: [] },
  { id: 9, name: 'iPad Air 5代 256GB', categoryId: 1, categoryName: '电子产品', price: 5499, originalPrice: 5999, stock: 8, sales: 634, status: 1, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Air%20tablet%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 3, skus: [] },
  { id: 10, name: 'Sony WH-1000XM5 降噪耳机', categoryId: 1, categoryName: '电子产品', price: 2699, originalPrice: 2999, stock: 123, sales: 456, status: 0, image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20headphones%20product%20photo&image_size=square', createTime: Date.now() - 86400000 * 2, skus: [] }
]

onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<style scoped>
.product-manage {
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
}

.filter-right {
  display: flex;
  gap: 10px;
}

.product-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
}

.price-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}

.original-price {
  color: #909399;
  text-decoration: line-through;
  font-size: 12px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-upload--picture-card) {
  width: 100px;
  height: 100px;
  line-height: 100px;
}
</style>
