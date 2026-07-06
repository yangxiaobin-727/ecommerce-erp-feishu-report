<script setup>
import { ElMessage } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import { getOrderDetail, getOrders } from '../api/order'
import { formatDateTime } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import SectionCard from '../components/SectionCard.vue'
import StatusTag from '../components/StatusTag.vue'
const filterForm = reactive({ shopId: '', platform: '', status: '', dateRange: [], orderNo: '' })
const drawerVisible = ref(false)
const selectedOrder = ref(null)
const rows = ref([])
const total = ref(0)
const pageNo = ref(1)
const pageSize = ref(20)
const loading = ref(false)
const detailLoading = ref(false)
const loadError = ref('')
const shopOptions = computed(() => [...new Map(rows.value.map((item) => [item.shopId, { id: item.shopId, name: item.shopName }])).values()])
const platformOptions = ['TMALL', 'TAOBAO', 'JD', 'PDD', 'DOUYIN', 'SHOPIFY']
const statusOptions = ['PAID', 'SHIPPED', 'FINISHED', 'REFUNDED', 'CANCELLED']
const platformLabels = { TMALL: '天猫', TAOBAO: '淘宝', JD: '京东', PDD: '拼多多', DOUYIN: '抖音', SHOPIFY: 'Shopify' }
const orderStatusLabels = { PAID: '已付款', SHIPPED: '已发货', FINISHED: '已完成', REFUNDED: '已退款', CANCELLED: '已取消' }

const mapOrder = (item) => ({ ...item, buyerName: item.buyerNick, orderAmount: item.totalAmount, paidAmount: item.payAmount, status: item.orderStatus, shippingStatus: item.deliveryStatus, paidAt: item.payTime })
const loadOrders = async () => {
  loading.value = true
  loadError.value = ''
  try {
    const result = await getOrders({
      pageNo: pageNo.value, pageSize: pageSize.value,
      shopId: filterForm.shopId || undefined,
      platform: filterForm.platform || undefined,
      orderStatus: filterForm.status || undefined,
      startDate: filterForm.dateRange?.[0], endDate: filterForm.dateRange?.[1],
      orderNo: filterForm.orderNo || undefined,
    })
    rows.value = (result?.records || []).map(mapOrder)
    total.value = result?.total || 0
  } catch (error) { loadError.value = error.message; rows.value = []; total.value = 0; ElMessage.error(error.message) }
  finally { loading.value = false }
}

const handleSearch = () => { pageNo.value = 1; loadOrders() }
const handleReset = () => { Object.assign(filterForm, { shopId: '', platform: '', status: '', dateRange: [], orderNo: '' }); handleSearch() }
const openOrder = async (order) => {
  drawerVisible.value = true
  detailLoading.value = true
  selectedOrder.value = null
  try {
    const result = await getOrderDetail(order.id)
    selectedOrder.value = { ...mapOrder(result.order), items: (result.items || []).map((item) => ({ ...item, amount: item.totalAmount })) }
  } catch (error) { ElMessage.error(error.message); drawerVisible.value = false }
  finally { detailLoading.value = false }
}
const money = (value) => `¥${Number(value).toLocaleString('zh-CN', { minimumFractionDigits: 2 })}`
onMounted(loadOrders)
</script>

<template>
  <section class="business-page">
    <PageHeader title="订单列表" description="汇总展示多店铺订单数据，为经营分析和日报生成提供数据基础" />
    <el-alert v-if="loadError" class="load-error" type="error" :title="loadError" :closable="false" show-icon />
    <SectionCard class="filter-card" padding="16px 18px">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="店铺"><el-select v-model="filterForm.shopId" clearable placeholder="全部店铺" style="width: 150px"><el-option v-for="item in shopOptions" :key="item.id" :label="item.name" :value="item.id" /></el-select></el-form-item>
        <el-form-item label="平台"><el-select v-model="filterForm.platform" clearable placeholder="全部平台" style="width: 120px"><el-option v-for="item in platformOptions" :key="item" :label="platformLabels[item]" :value="item" /></el-select></el-form-item>
        <el-form-item label="订单状态"><el-select v-model="filterForm.status" clearable placeholder="全部状态" style="width: 120px"><el-option v-for="item in statusOptions" :key="item" :label="orderStatusLabels[item]" :value="item" /></el-select></el-form-item>
        <el-form-item label="支付日期"><el-date-picker v-model="filterForm.dateRange" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始日期" end-placeholder="结束日期" style="width: 230px" /></el-form-item>
        <el-form-item label="订单号"><el-input v-model="filterForm.orderNo" clearable placeholder="请输入订单号" style="width: 180px" @keyup.enter="handleSearch" /></el-form-item>
        <el-form-item><el-button type="primary" @click="handleSearch">查询</el-button><el-button @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </SectionCard>
    <SectionCard title="订单明细" :description="`共 ${total} 条跨平台订单`">
      <el-table v-loading="loading" :data="rows" :max-height="560" stripe>
        <el-table-column label="订单号" min-width="174" fixed="left"><template #default="scope"><el-link type="primary" underline="never" @click="openOrder(scope.row)">{{ scope.row.orderNo }}</el-link></template></el-table-column>
        <el-table-column prop="shopName" label="店铺" min-width="136" show-overflow-tooltip />
        <el-table-column label="平台" width="92"><template #default="scope">{{ platformLabels[scope.row.platform] }}</template></el-table-column>
        <el-table-column prop="buyerName" label="买家" width="84" />
        <el-table-column label="订单金额" width="108" align="right"><template #default="scope">{{ money(scope.row.orderAmount) }}</template></el-table-column>
        <el-table-column label="支付金额" width="108" align="right"><template #default="scope"><strong>{{ money(scope.row.paidAmount) }}</strong></template></el-table-column>
        <el-table-column label="状态" width="88" align="center"><template #default="scope"><StatusTag :status="scope.row.status" /></template></el-table-column>
        <el-table-column label="发货状态" width="96" align="center"><template #default="scope"><StatusTag :status="scope.row.shippingStatus" /></template></el-table-column>
        <el-table-column label="支付时间" min-width="158"><template #default="scope">{{ formatDateTime(scope.row.paidAt) }}</template></el-table-column>
      </el-table>
      <el-empty v-if="!loading && !rows.length" description="暂无订单数据，请先同步模拟 ERP 数据" />
      <el-pagination v-if="total > pageSize" v-model:current-page="pageNo" v-model:page-size="pageSize" class="table-pagination" layout="total, prev, pager, next" :total="total" @current-change="loadOrders" />
    </SectionCard>
    <el-drawer v-model="drawerVisible" title="订单详情" size="520px">
      <div v-loading="detailLoading" class="drawer-content"><template v-if="selectedOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号" :span="2">{{ selectedOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="店铺">{{ selectedOrder.shopName }}</el-descriptions-item><el-descriptions-item label="平台">{{ platformLabels[selectedOrder.platform] }}</el-descriptions-item>
          <el-descriptions-item label="买家">{{ selectedOrder.buyerName }}</el-descriptions-item><el-descriptions-item label="订单状态"><StatusTag :status="selectedOrder.status" /></el-descriptions-item>
          <el-descriptions-item label="支付金额">{{ money(selectedOrder.paidAmount) }}</el-descriptions-item><el-descriptions-item label="支付时间">{{ formatDateTime(selectedOrder.paidAt) }}</el-descriptions-item>
        </el-descriptions>
        <h3 class="drawer-title">订单商品明细</h3>
        <el-table :data="selectedOrder.items" border><el-table-column prop="productName" label="商品名称" min-width="180" /><el-table-column prop="quantity" label="数量" width="76" align="right" /><el-table-column label="金额" width="110" align="right"><template #default="scope">{{ money(scope.row.amount) }}</template></el-table-column></el-table>
      </template></div>
    </el-drawer>
  </section>
</template>

<style scoped>
.business-page { min-height: calc(100vh - 104px); }
.filter-card { margin-bottom: 18px; }
.filter-form { margin-bottom: -16px; }
.drawer-title { margin: 26px 0 12px; font-size: 16px; }
.drawer-content { min-height: 260px; }
.table-pagination { justify-content: flex-end; margin-top: 18px; }
</style>
