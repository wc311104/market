<template>
  <div class="role-manage">
    <div class="page-header">
      <h2 class="page-title">角色权限管理</h2>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="10">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>角色列表</span>
              <el-button type="primary" size="small" @click="handleAddRole">
                <el-icon><Plus /></el-icon>
                新增角色
              </el-button>
            </div>
          </template>
          
          <el-table 
            :data="roles" 
            v-loading="loading" 
            style="width: 100%"
            @row-click="handleRoleClick"
            :highlight-current-row="true"
            border
          >
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="角色名称" width="150" />
            <el-table-column prop="description" label="角色描述" min-width="150" show-overflow-tooltip />
            <el-table-column label="用户数量" width="100">
              <template #default="{ row }">
                <el-tag type="primary" size="small">{{ row.userCount || 0 }}</el-tag>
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
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" text @click.stop="handleEditRole(row)">编辑</el-button>
                <el-button type="success" text @click.stop="handleAssignUser(row)">分配用户</el-button>
                <el-button type="danger" text @click.stop="handleDeleteRole(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="14">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>权限配置 - {{ currentRole?.name || '请选择角色' }}</span>
              <el-button 
                type="primary" 
                size="small" 
                :disabled="!currentRole"
                :loading="permissionLoading"
                @click="handleSavePermission"
              >
                保存权限
              </el-button>
            </div>
          </template>
          
          <div v-if="currentRole" class="permission-content">
            <el-tree
              ref="permissionTreeRef"
              :data="permissionTree"
              :props="{ children: 'children', label: 'name', value: 'id' }"
              show-checkbox
              node-key="id"
              default-expand-all
              v-loading="permissionLoading"
            />
          </div>
          <el-empty v-else description="请选择左侧角色查看权限" />
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="roleDialogVisible" :title="isEditRole ? '编辑角色' : '新增角色'" width="500px" destroy-on-close>
      <el-form :model="roleForm" :rules="roleRules" ref="roleFormRef" label-width="100px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="code">
          <el-input v-model="roleForm.code" placeholder="请输入角色标识（如：admin）" :disabled="isEditRole" />
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input v-model="roleForm.description" type="textarea" :rows="3" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="roleSubmitLoading" @click="handleSubmitRole">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="userDialogVisible" :title="`分配用户 - ${currentRole?.name}`" width="600px" destroy-on-close>
      <div class="user-select">
        <div class="user-search">
          <el-input v-model="userKeyword" placeholder="搜索用户名" clearable style="width: 200px;">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <el-transfer
          v-model="selectedUserIds"
          :data="userList"
          :props="{ key: 'id', label: 'username' }"
          filterable
          filter-placeholder="搜索用户"
          :titles="['可选用户', '已选用户']"
          :button-texts="['添加', '移除']"
        />
      </div>
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="userSubmitLoading" @click="handleSubmitUser">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getRoleList, addRole, updateRole, deleteRole, getPermissionTree, saveRolePermissions, getRoleUsers, assignRoleUsers } from '../../api/role'
import { getUserList } from '../../api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const roleSubmitLoading = ref(false)
const userSubmitLoading = ref(false)
const permissionLoading = ref(false)
const roles = ref([])
const currentRole = ref(null)
const permissionTree = ref([])
const permissionTreeRef = ref(null)
const userList = ref([])
const selectedUserIds = ref([])
const userKeyword = ref('')

const roleDialogVisible = ref(false)
const isEditRole = ref(false)
const roleFormRef = ref(null)
const roleForm = reactive({
  id: '',
  name: '',
  code: '',
  description: '',
  status: 1
})

const roleRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色标识', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const userDialogVisible = ref(false)

const loadRoles = async () => {
  loading.value = true
  try {
    const res = await getRoleList()
    roles.value = res.data || mockRoles
  } catch (error) {
    console.error('加载角色列表失败:', error)
    roles.value = mockRoles
  } finally {
    loading.value = false
  }
}

const loadPermissions = async () => {
  permissionLoading.value = true
  try {
    const res = await getPermissionTree()
    permissionTree.value = res.data || mockPermissions
  } catch (error) {
    console.error('加载权限树失败:', error)
    permissionTree.value = mockPermissions
  } finally {
    permissionLoading.value = false
  }
}

const loadUsers = async () => {
  try {
    const res = await getUserList({ pageSize: 1000 })
    userList.value = (res.data?.list || mockUsers).map(user => ({
      id: user.id,
      username: user.username,
      disabled: false
    }))
  } catch (error) {
    console.error('加载用户列表失败:', error)
    userList.value = mockUsers.map(user => ({
      id: user.id,
      username: user.username,
      disabled: false
    }))
  }
}

const handleRoleClick = async (row) => {
  currentRole.value = row
  permissionLoading.value = true
  try {
    const res = await getRoleUsers(row.id)
    const permissionIds = res.data?.permissionIds || [1, 2, 3, 4, 5, 11, 12, 13, 21, 22]
    
    await nextTick()
    if (permissionTreeRef.value) {
      permissionTreeRef.value.setCheckedKeys(permissionIds)
    }
  } catch (error) {
    console.error('加载角色权限失败:', error)
    if (permissionTreeRef.value) {
      permissionTreeRef.value.setCheckedKeys([1, 2, 3, 4, 5, 11, 12, 13, 21, 22])
    }
  } finally {
    permissionLoading.value = false
  }
}

const handleAddRole = () => {
  isEditRole.value = false
  Object.assign(roleForm, {
    id: '',
    name: '',
    code: '',
    description: '',
    status: 1
  })
  roleDialogVisible.value = true
}

const handleEditRole = (row) => {
  isEditRole.value = true
  Object.assign(roleForm, { ...row })
  roleDialogVisible.value = true
}

const handleDeleteRole = async (row) => {
  try {
    if (row.userCount > 0) {
      ElMessage.warning('该角色下存在用户，请先移除用户')
      return
    }
    await ElMessageBox.confirm(`确定要删除角色 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    loadRoles()
    if (currentRole.value?.id === row.id) {
      currentRole.value = null
    }
  } catch {
  }
}

const handleStatusChange = async (row) => {
  try {
    await updateRole(row.id, { status: row.status })
    ElMessage.success(row.status === 1 ? '角色已启用' : '角色已禁用')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

const handleSubmitRole = async () => {
  if (!roleFormRef.value) return
  
  try {
    await roleFormRef.value.validate()
    roleSubmitLoading.value = true
    
    if (isEditRole.value) {
      await updateRole(roleForm.id, roleForm)
      ElMessage.success('更新成功')
    } else {
      await addRole(roleForm)
      ElMessage.success('新增成功')
    }
    
    roleDialogVisible.value = false
    loadRoles()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    roleSubmitLoading.value = false
  }
}

const handleAssignUser = async (row) => {
  currentRole.value = row
  try {
    const res = await getRoleUsers(row.id)
    selectedUserIds.value = res.data?.userIds || [1, 2, 3]
  } catch (error) {
    selectedUserIds.value = [1, 2, 3]
  }
  userDialogVisible.value = true
}

const handleSubmitUser = async () => {
  try {
    userSubmitLoading.value = true
    await assignRoleUsers(currentRole.value.id, { userIds: selectedUserIds.value })
    ElMessage.success('用户分配成功')
    userDialogVisible.value = false
    loadRoles()
  } catch (error) {
    console.error('分配用户失败:', error)
  } finally {
    userSubmitLoading.value = false
  }
}

const handleSavePermission = async () => {
  if (!permissionTreeRef.value || !currentRole.value) return
  
  try {
    permissionLoading.value = true
    const checkedKeys = permissionTreeRef.value.getCheckedKeys(true)
    const halfCheckedKeys = permissionTreeRef.value.getHalfCheckedKeys()
    const allKeys = [...checkedKeys, ...halfCheckedKeys]
    
    await saveRolePermissions(currentRole.value.id, { permissionIds: allKeys })
    ElMessage.success('权限保存成功')
  } catch (error) {
    console.error('保存权限失败:', error)
    ElMessage.error('保存失败')
  } finally {
    permissionLoading.value = false
  }
}

const mockRoles = [
  { id: 1, name: '超级管理员', code: 'super_admin', description: '拥有系统所有权限', userCount: 2, status: 1 },
  { id: 2, name: '系统管理员', code: 'admin', description: '管理用户、商品、订单等', userCount: 5, status: 1 },
  { id: 3, name: '运营人员', code: 'operator', description: '管理商品上下架、订单处理', userCount: 12, status: 1 },
  { id: 4, name: '客服人员', code: 'customer_service', description: '处理售后、在线客服', userCount: 8, status: 1 },
  { id: 5, name: '数据分析师', code: 'analyst', description: '查看统计报表、数据分析', userCount: 3, status: 1 },
  { id: 6, name: '商品管理员', code: 'product_manager', description: '管理商品信息、分类', userCount: 6, status: 0 }
]

const mockPermissions = [
  {
    id: 1,
    name: '仪表盘',
    children: [
      { id: 11, name: '查看仪表盘' },
      { id: 12, name: '查看销售趋势' },
      { id: 13, name: '查看分类统计' }
    ]
  },
  {
    id: 2,
    name: '用户管理',
    children: [
      { id: 21, name: '查看用户列表' },
      { id: 22, name: '新增用户' },
      { id: 23, name: '编辑用户' },
      { id: 24, name: '删除用户' },
      { id: 25, name: '启用/禁用用户' }
    ]
  },
  {
    id: 3,
    name: '商品管理',
    children: [
      { id: 31, name: '查看商品列表' },
      { id: 32, name: '新增商品' },
      { id: 33, name: '编辑商品' },
      { id: 34, name: '删除商品' },
      { id: 35, name: '上架/下架商品' },
      { id: 36, name: '批量操作' }
    ]
  },
  {
    id: 4,
    name: '分类管理',
    children: [
      { id: 41, name: '查看分类列表' },
      { id: 42, name: '新增分类' },
      { id: 43, name: '编辑分类' },
      { id: 44, name: '删除分类' },
      { id: 45, name: '分类排序' }
    ]
  },
  {
    id: 5,
    name: '订单管理',
    children: [
      { id: 51, name: '查看订单列表' },
      { id: 52, name: '查看订单详情' },
      { id: 53, name: '订单发货' },
      { id: 54, name: '修改订单状态' },
      { id: 55, name: '导出订单' },
      { id: 56, name: '售后处理' }
    ]
  },
  {
    id: 6,
    name: '数据统计',
    children: [
      { id: 61, name: '销售统计' },
      { id: 62, name: '用户统计' },
      { id: 63, name: '商品统计' },
      { id: 64, name: '导出报表' }
    ]
  },
  {
    id: 7,
    name: '角色管理',
    children: [
      { id: 71, name: '查看角色列表' },
      { id: 72, name: '新增角色' },
      { id: 73, name: '编辑角色' },
      { id: 74, name: '删除角色' },
      { id: 75, name: '分配权限' },
      { id: 76, name: '分配用户' }
    ]
  },
  {
    id: 8,
    name: '日志管理',
    children: [
      { id: 81, name: '查看日志列表' },
      { id: 82, name: '查看日志详情' },
      { id: 83, name: '导出日志' }
    ]
  },
  {
    id: 9,
    name: '在线客服',
    children: [
      { id: 91, name: '查看在线用户' },
      { id: 92, name: '发送消息' },
      { id: 93, name: '查看历史消息' }
    ]
  }
]

const mockUsers = [
  { id: 1, username: 'admin' },
  { id: 2, username: 'zhangsan' },
  { id: 3, username: 'lisi' },
  { id: 4, username: 'wangwu' },
  { id: 5, username: 'zhaoliu' },
  { id: 6, username: 'qianqi' },
  { id: 7, username: 'sunba' },
  { id: 8, username: 'zhoujiu' },
  { id: 9, username: 'wushi' },
  { id: 10, username: 'zhengshi' }
]

onMounted(() => {
  loadRoles()
  loadPermissions()
  loadUsers()
})
</script>

<style scoped>
.role-manage {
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 500;
}

.permission-content {
  max-height: 600px;
  overflow-y: auto;
}

.user-select {
  .user-search {
    margin-bottom: 20px;
  }
}
</style>
