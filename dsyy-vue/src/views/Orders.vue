<template>
  <div>
    <!-- 搜索栏 -->
    <el-card shadow="never" style="margin-bottom:16px">
      <el-row :gutter="16" align="middle">
        <el-col :span="5">
          <el-input v-model="query.keyword" placeholder="订单号/客户名" clearable @clear="loadData" />
        </el-col>
        <el-col :span="4">
          <el-select v-model="query.status" placeholder="订单状态" clearable>
            <el-option label="待付款" value="PENDING" />
            <el-option label="已付款" value="PAID" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button type="success" @click="openDialog">新增订单</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 订单列表 -->
    <el-card shadow="never">
      <el-table :data="orders" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="170" />
        <el-table-column prop="customerName" label="客户" width="80" />
        <el-table-column prop="totalAmount" label="总额" width="90">
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠" width="80">
          <template #default="{ row }">-¥{{ row.discountAmount || 0 }}</template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付" width="90">
          <template #default="{ row }"><b>¥{{ row.payAmount }}</b></template>
        </el-table-column>
        <el-table-column prop="channelSource" label="渠道" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ channelMap[row.channelSource] || row.channelSource || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType[row.status]">{{ statusMap[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="primary" @click="editOrder(row)">编辑</el-button>
            <el-button v-if="row.status==='PENDING'" size="small" type="success" @click="updateStatus(row.id,'PAID')">确认付款</el-button>
            <el-button v-if="row.status==='PAID'" size="small" type="warning" @click="updateStatus(row.id,'SHIPPED')">发货</el-button>
            <el-button v-if="row.status==='SHIPPED'" size="small" type="primary" @click="updateStatus(row.id,'COMPLETED')">完成</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination style="margin-top:16px;justify-content:flex-end;display:flex"
        v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" layout="total, sizes, prev, pager, next"
        @size-change="loadData" @current-change="loadData" />
    </el-card>

    <!-- 新增订单弹窗 -->
    <el-dialog v-model="dialogVisible" title="新增订单" width="800px" :close-on-click-modal="false">
      <el-form :model="editingOrder" :rules="rules" ref="formRef" label-width="80px">

        <el-divider content-position="left">客户信息</el-divider>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="客户姓名" prop="customerName">
              <el-input v-model="editingOrder.customerName" placeholder="请输入客户姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="customerPhone">
              <el-input v-model="editingOrder.customerPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="收货地址" prop="customerAddr">
          <el-input v-model="editingOrder.customerAddr" placeholder="请输入收货地址" />
        </el-form-item>

        <el-divider content-position="left">订单信息</el-divider>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="来源渠道">
              <el-select v-model="editingOrder.channelSource" style="width:100%">
                <el-option label="微信" value="WECHAT" />
                <el-option label="抖音" value="DOUYIN" />
                <el-option label="小红书" value="XIAOHONGSHU" />
                <el-option label="直接访问" value="DIRECT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单状态">
              <el-select v-model="editingOrder.status" style="width:100%">
                <el-option label="待付款" value="PENDING" />
                <el-option label="已付款" value="PAID" />
                <el-option label="已发货" value="SHIPPED" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已取消" value="CANCELLED" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <!-- 活动下拉：来自 GET /api/promotions/active -->
            <el-form-item label="关联活动">
              <el-select
                v-model="editingOrder.promotionId"
                placeholder="请选择活动（可选）"
                clearable
                style="width:100%"
              >
                <el-option
                  v-for="p in activePromotions"
                  :key="p.id"
                  :label="p.name"
                  :value="p.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优惠金额">
              <el-input-number
                v-model="editingOrder.discountAmount"
                :min="0" :precision="2" style="width:100%"
                @change="calcPayAmount"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="editingOrder.remark" type="textarea" :rows="2" placeholder="订单备注（可选）" />
        </el-form-item>

        <el-divider content-position="left">商品明细</el-divider>
        <el-table :data="orderItems" border size="small" style="margin-bottom:10px">
          <!-- 商品下拉：来自 GET /api/products，选中后自动回填名称和单价 -->
          <el-table-column label="选择商品" width="220">
            <template #default="{ row }">
              <el-select
                v-model="row.productId"
                placeholder="搜索商品"
                filterable
                remote
                :remote-method="(q) => fetchProducts(q)"
                :loading="productLoading"
                style="width:100%"
                size="small"
                @change="(id) => onProductSelect(row, id)"
              >
                <el-option
                  v-for="p in productOptions"
                  :key="p.id"
                  :value="p.id"
                  :label="`${p.name}（¥${p.price}）`"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="商品名称" min-width="130">
            <template #default="{ row }">
              <el-input v-model="row.productName" size="small" placeholder="自动填入" disabled/>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">
              <el-input-number
                v-model="row.productPrice" :min="0" :precision="2"
                size="small" style="width:100%"
                @change="calcItemSubtotal(row); calcTotal()"
              />
            </template>
          </el-table-column>
          <el-table-column label="数量" width="100">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity" :min="1"
                size="small" style="width:100%"
                @change="calcItemSubtotal(row); calcTotal()"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="90">
            <template #default="{ row }">
              <span>¥{{ row.subtotal?.toFixed(2) ?? '0.00' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="70">
            <template #default="{ $index }">
              <el-button type="danger" size="small" link @click="removeItem($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-button type="primary" plain size="small" @click="addItem">+ 添加商品行</el-button>

        <div style="text-align:right;margin-top:12px;font-size:14px;line-height:2">
          <span>商品总额：<b>¥{{ editingOrder.totalAmount?.toFixed(2) ?? '0.00' }}</b></span>
          &emsp;
          <span>优惠：<b style="color:#f56c6c">-¥{{ (editingOrder.discountAmount || 0).toFixed(2) }}</b></span>
          &emsp;
          <span style="font-size:16px">实付：<b style="color:#e6a23c">¥{{ editingOrder.payAmount?.toFixed(2) ?? '0.00' }}</b></span>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗（只读） -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType[currentOrder.status]">{{ statusMap[currentOrder.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="客户">{{ currentOrder.customerName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentOrder.customerPhone }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ currentOrder.customerAddr }}</el-descriptions-item>
        <el-descriptions-item label="渠道">{{ channelMap[currentOrder.channelSource] || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentOrder.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detailItems" style="margin-top:16px" border>
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="productPrice" label="单价" width="90">
          <template #default="{ row }">¥{{ row.productPrice }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="70" />
        <el-table-column prop="subtotal" label="小计" width="90">
          <template #default="{ row }">¥{{ row.subtotal }}</template>
        </el-table-column>
      </el-table>
      <div style="text-align:right;margin-top:12px;font-size:14px;line-height:2">
        <span>总额：<b>¥{{ currentOrder.totalAmount }}</b></span>
        &emsp;
        <span>优惠：<b style="color:#f56c6c">-¥{{ currentOrder.discountAmount || 0 }}</b></span>
        &emsp;
        <span style="font-size:16px">实付：<b style="color:#e6a23c">¥{{ currentOrder.payAmount }}</b></span>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const statusMap  = { PENDING: '待付款', PAID: '已付款', SHIPPED: '已发货', COMPLETED: '已完成', CANCELLED: '已取消' }
const statusType = { PENDING: 'warning', PAID: 'primary', SHIPPED: '', COMPLETED: 'success', CANCELLED: 'info' }
const channelMap = { WECHAT: '微信', DOUYIN: '抖音', XIAOHONGSHU: '小红书', DIRECT: '直接访问' }

// ── 列表 ──────────────────────────────────────────────
const query   = ref({ page: 1, size: 10, keyword: '', status: null })
const orders  = ref([])
const total   = ref(0)
const loading = ref(false)

onMounted(() => {
  loadData()
  loadActivePromotions()
  fetchProducts('')   // 预加载商品列表
})

async function loadData() {
  loading.value = true
  try {
    const res = await request.get('/orders', { params: query.value })
    orders.value = res.data.records
    total.value  = res.data.total
  } finally { loading.value = false }
}

async function updateStatus(id, status) {
  await request.put(`/orders/${id}/status`, null, { params: { status } })
  ElMessage.success('状态更新成功')
  loadData()
}

// ── 活动下拉 ───────────────────────────────────────────
const activePromotions = ref([])

async function loadActivePromotions() {
  try {
    const res = await request.get('/promotions/active')
    activePromotions.value = res.data
  } catch { activePromotions.value = [] }
}

// ── 商品下拉（支持远程搜索） ────────────────────────────
const productOptions = ref([])
const productLoading = ref(false)
// 缓存完整商品对象，用于选中时回填
const productMap = ref({})

async function fetchProducts(keyword = '') {
  productLoading.value = true
  try {
    const res = await request.get('/products', { params: { page: 1, size: 50, keyword, status: 1 } })
    productOptions.value = res.data.records
    // 更新缓存
    res.data.records.forEach(p => { productMap.value[p.id] = p })
  } catch { productOptions.value = [] }
  finally { productLoading.value = false }
}

// 选中商品后自动回填名称、单价
function onProductSelect(row, productId) {
  const p = productMap.value[productId]
  if (!p) return
  row.productName  = p.name
  row.productPrice = p.price
  calcItemSubtotal(row)
  calcTotal()
}

// ── 详情（只读） ───────────────────────────────────────
const detailVisible = ref(false)
const currentOrder  = ref({})
const detailItems   = ref([])

async function viewDetail(row) {
  currentOrder.value = row
  const res = await request.get(`/orders/${row.id}/items`)
  detailItems.value = res.data
  detailVisible.value = true
}

// ── 新增订单 ───────────────────────────────────────────
const dialogVisible = ref(false)
const saving        = ref(false)
const formRef       = ref(null)
const editingOrder  = ref({})
const orderItems    = ref([])

const rules = {
  customerName:  [{ required: true, message: '请输入客户姓名', trigger: 'blur' }],
  customerPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  customerAddr:  [{ required: true, message: '请输入收货地址', trigger: 'blur' }],
}

function newItem() {
  return { productId: null, productName: '', productPrice: 0, quantity: 1, subtotal: 0 }
}

function addItem()        { orderItems.value.push(newItem()) }
function removeItem(idx)  { orderItems.value.splice(idx, 1); calcTotal() }

function calcItemSubtotal(row) {
  row.subtotal = parseFloat(((row.productPrice || 0) * (row.quantity || 0)).toFixed(2))
}

function calcTotal() {
  const t = orderItems.value.reduce((s, r) => s + (r.subtotal || 0), 0)
  editingOrder.value.totalAmount = parseFloat(t.toFixed(2))
  calcPayAmount()
}

function calcPayAmount() {
  const t = editingOrder.value.totalAmount || 0
  const d = editingOrder.value.discountAmount || 0
  editingOrder.value.payAmount = parseFloat(Math.max(0, t - d).toFixed(2))
}

function openDialog() {
  editingOrder.value = {
    status: 'PENDING',
    channelSource: 'DIRECT',
    discountAmount: 0,
    totalAmount: 0,
    payAmount: 0,
  }
  orderItems.value = [newItem()]
  dialogVisible.value = true
}

async function editOrder(row) {
  // 获取订单详情
  const orderRes = await request.get(`/orders/${row.id}`)
  const itemsRes = await request.get(`/orders/${row.id}/items`)
  
  // 设置编辑的订单信息
  editingOrder.value = { ...orderRes.data }
  orderItems.value = itemsRes.data.map(item => ({ ...item }))
  
  // 重新计算总计
  calcTotal()
  
  dialogVisible.value = true
}

async function handleSave() {
  await formRef.value?.validate()
  if (!orderItems.value.length) {
    ElMessage.warning('请至少添加一条商品明细')
    return
  }
  if (orderItems.value.some(i => !i.productId)) {
    ElMessage.warning('请为每行选择商品')
    return
  }
  if (orderItems.value.some(i => !i.productName?.trim())) {
    ElMessage.warning('商品名称不能为空')
    return
  }

  saving.value = true
  try {
    if (editingOrder.value.id) {
      // 更新现有订单
      await request.put(`/orders/${editingOrder.value.id}`, {
        order: { ...editingOrder.value },
        items: orderItems.value,
      })
      ElMessage.success('订单更新成功')
    } else {
      // 创建新订单
      await request.post('/orders', {
        order: { ...editingOrder.value },
        items: orderItems.value,
      })
      ElMessage.success('订单创建成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}
</script>