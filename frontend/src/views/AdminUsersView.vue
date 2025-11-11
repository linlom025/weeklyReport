<template>
  <section class="page-section">
    <header class="flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
      <div>
        <p class="text-sm uppercase tracking-[0.18em] text-slate-400">Admin</p>
        <h2 class="text-3xl font-semibold text-slate-900">后台用户管理</h2>
        <p class="text-sm text-slate-500">管理员可在这里创建或维护账号，密码按甲方要求明文存储。</p>
      </div>
      <div class="flex flex-wrap gap-3">
        <el-input
          v-model="keyword"
          placeholder="搜索账号 / 姓名"
          clearable
          class="w-60"
          @keyup.enter="loadUsers"
        />
        <el-button :loading="loading" @click="loadUsers">查询</el-button>
        <el-button type="primary" @click="openForm()">新增用户</el-button>
      </div>
    </header>

    <DataStateWrapper :loading="loading" :error-message="errorMessage" @retry="loadUsers">
      <div class="table-card">
        <el-table :data="users" border stripe empty-text="暂无用户">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="account" label="账号" min-width="150" />
          <el-table-column prop="username" label="姓名" min-width="150" />
          <el-table-column prop="role" label="角色" width="140">
            <template #default="{ row }">
              <el-tag :type="row.role === 'MANAGER' ? 'success' : 'info'">{{ row.role }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="忽略统计" width="140">
            <template #default="{ row }">
              <el-tag :type="row.ignored ? 'warning' : 'info'">{{ row.ignored ? '是' : '否' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right" align="right">
            <template #default="{ row }">
              <el-button text type="primary" @click="openForm(row)">编辑</el-button>
              <el-button
                text
                type="danger"
                :disabled="row.account === 'admin'"
                @click="removeUser(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </DataStateWrapper>

    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-500">共 {{ total }} 条记录</p>
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="page"
        :page-size="size"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog v-model="dialogVisible" width="520px" destroy-on-close class="slide-up">
      <template #header>
        <h3 class="text-xl font-semibold text-slate-900">
          {{ editing ? '编辑用户' : '新增用户' }}
        </h3>
      </template>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="96px"
        class="py-2"
      >
        <el-form-item label="账号" prop="account">
          <el-input v-model="form.account" :disabled="editing" />
        </el-form-item>
        <el-form-item label="姓名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色">
            <el-option label="EMPLOYEE" value="EMPLOYEE" />
            <el-option label="MANAGER" value="MANAGER" />
          </el-select>
        </el-form-item>
        <el-form-item label="忽略统计" prop="ignored">
          <el-switch v-model="form.ignored" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeForm">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">
          {{ saving ? '保存中...' : '保存' }}
        </el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { createUser, deleteUser, fetchUsers, updateUser } from '@/api/admin'
import type { AdminUser, AdminUserPayload } from '@/types/admin'
import DataStateWrapper from '@/components/common/DataStateWrapper.vue'
import { feedback } from '@/composables/useFeedback'

const users = ref<AdminUser[]>([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')
const saving = ref(false)
const editing = ref(false)
const currentId = ref<number | null>(null)
const dialogVisible = ref(false)
const loading = ref(false)
const errorMessage = ref('')
const formRef = ref<FormInstance | null>(null)

const form = reactive<AdminUserPayload>({
  account: '',
  username: '',
  password: '',
  role: 'EMPLOYEE',
  ignored: false,
})

const rules: FormRules<AdminUserPayload> = {
  account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  username: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
}

const loadUsers = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const response = await fetchUsers({
      page: page.value - 1,
      size: size.value,
      keyword: keyword.value,
    })
    users.value = response.data.records
    total.value = response.data.total
  } catch (error) {
    const message = (error as Error).message || '加载失败'
    errorMessage.value = message
    feedback.error(message)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (nextPage: number) => {
  page.value = nextPage
  loadUsers()
}

const openForm = (user?: AdminUser) => {
  editing.value = Boolean(user)
  currentId.value = user?.id ?? null
  form.account = user?.account ?? ''
  form.username = user?.username ?? ''
  form.password = ''
  form.role = user?.role ?? 'EMPLOYEE'
  form.ignored = user?.ignored ?? false
  dialogVisible.value = true
  formRef.value?.clearValidate()
}

const closeForm = () => {
  dialogVisible.value = false
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      if (editing.value && currentId.value) {
        await updateUser(currentId.value, form)
        feedback.success('用户已更新')
      } else {
        await createUser(form)
        feedback.success('用户已创建')
      }
      closeForm()
      loadUsers()
    } finally {
      saving.value = false
    }
  })
}

const removeUser = async (user: AdminUser) => {
  try {
    await feedback.confirm(`确认删除用户「${user.username}」吗？`, '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await deleteUser(user.id)
    feedback.success('用户已删除')
    loadUsers()
  } catch {
    // 用户取消，不处理
  }
}

onMounted(() => {
  loadUsers()
})
</script>
