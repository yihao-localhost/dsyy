<template>
  <div>
    <el-card shadow="never" style="margin-bottom:16px">
      <el-row :gutter="16" align="middle">
        <el-col :span="4">
          <el-select v-model="query.type" placeholder="活动类型" clearable>
            <el-option label="满减" value="FULL_REDUCE" />
            <el-option label="折扣" value="DISCOUNT" />
            <el-option label="限时秒杀" value="FLASH_SALE" />
            <el-option label="优惠券" value="COUPON" />
            <el-option label="组合促销" value="BUNDLE" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-select v-model="query.status" placeholder="状态" clearable>
            <el-option label="草稿" value="DRAFT" />
            <el-option label="进行中" value="ACTIVE" />
            <el-option label="已暂停" value="PAUSED" />
            <el-option label="已结束" value="ENDED" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button type="success" @click="openDialog()">创建活动</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="活动名称" min-width="180" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="typeColor[row.type]" size="small">{{ typeMap[row.type] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="活动时间" width="310">
          <template #default="{ row }">{{ row.startTime }} ~ {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column prop="budget" label="预算" width="100">
          <template #default="{ row }">¥{{ row.budget }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="sTypeColor[row.status]">{{ sMap[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button v-if="row.status==='DRAFT'" size="small" type="success" @click="changeStatus(row.id,'ACTIVE')">启动</el-button>
            <el-button v-if="row.status==='ACTIVE'" size="small" type="warning" @click="changeStatus(row.id,'PAUSED')">暂停</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:16px;justify-content:flex-end;display:flex"
        v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
        layout="total, prev, pager, next" @current-change="loadData" />
    </el-card>

    <!-- 创建/编辑活动 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑活动' : '创建活动'" width="650px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="活动名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="form.type" style="width:100%">
            <el-option v-for="(v,k) in typeMap" :key="k" :label="v" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动描述"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="活动时间">
          <el-date-picker v-model="form.timeRange" type="datetimerange" start-placeholder="开始" end-placeholder="结束" style="width:100%" />
        </el-form-item>
        <el-form-item label="预算(元)"><el-input-number v-model="form.budget" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="促销规则"><el-input v-model="form.rules" type="textarea" :rows="3" placeholder='JSON格式，如：{"threshold":100,"reduce":20}' /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const typeMap = { FULL_REDUCE: '满减', DISCOUNT: '折扣', FLASH_SALE: '秒杀', COUPON: '优惠券', BUNDLE: '组合促销' }
const typeColor = { FULL_REDUCE: 'danger', DISCOUNT: 'warning', FLASH_SALE: 'danger', COUPON: 'success', BUNDLE: 'primary' }
const sMap = { DRAFT: '草稿', ACTIVE: '进行中', PAUSED: '已暂停', ENDED: '已结束' }
const sTypeColor = { DRAFT: 'info', ACTIVE: 'success', PAUSED: 'warning', ENDED: '' }

const query = ref({ page: 1, size: 10, type: null, status: null })
const list = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({})

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/promotions', { params: query.value })
    list.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}

function openDialog(row) {
  form.value = row ? { ...row, timeRange: [row.startTime, row.endTime] }
    : { status: 'DRAFT', budget: 0, type: 'FULL_REDUCE' }
  dialogVisible.value = true
}

async function handleSave() {
  const f = { ...form.value }
  if (f.timeRange) { f.startTime = f.timeRange[0]; f.endTime = f.timeRange[1] }
  delete f.timeRange
  if (f.id) await request.put(`/promotions/${f.id}`, f)
  else await request.post('/promotions', f)
  ElMessage.success('保存成功')
  dialogVisible.value = false; loadData()
}

async function changeStatus(id, status) {
  await request.put(`/promotions/${id}/status`, null, { params: { status } })
  ElMessage.success('状态已更新'); loadData()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
  await request.delete(`/promotions/${id}`); ElMessage.success('已删除'); loadData()
}
</script>