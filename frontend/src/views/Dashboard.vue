<script setup>
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import { getDashboardOverview, getLatestAlerts, getLowStockTop, getOrderTrend, getSalesTrend } from '../api/dashboard'
import { generateReport } from '../api/report'
import { syncMockAll } from '../api/sync'
import { formatDateTime } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import SectionCard from '../components/SectionCard.vue'
import StatCard from '../components/StatCard.vue'
import StatusTag from '../components/StatusTag.vue'
import TrendChart from '../components/TrendChart.vue'

const isSyncing = ref(false)
const isGenerating = ref(false)
const loading = ref(false)
const loadError = ref('')
const overview = ref(null)
const salesTrend = ref({ xAxis: [], seriesData: [] })
const orderTrend = ref({ xAxis: [], seriesData: [] })
const lowStockTop = ref([])
const latestAlerts = ref([])

const displayOverview = computed(() => overview.value ? [
  { key: 'salesAmount', title: '今日销售额', value: `¥${Number(overview.value.todaySalesAmount || 0).toLocaleString()}`, trend: `较昨日 ${Number(overview.value.salesGrowthRate || 0) >= 0 ? '+' : ''}${overview.value.salesGrowthRate || 0}%`, type: 'normal' },
  { key: 'orderCount', title: '今日订单数', value: overview.value.todayOrderCount || 0, unit: '单', trend: `较昨日 ${Number(overview.value.orderGrowthRate || 0) >= 0 ? '+' : ''}${overview.value.orderGrowthRate || 0}%`, type: 'success' },
  { key: 'refundAmount', title: '今日退款额', value: `¥${Number(overview.value.todayRefundAmount || 0).toLocaleString()}`, trend: `退款率 ${overview.value.refundRate || 0}%`, type: 'warning' },
  { key: 'lowStockCount', title: '低库存商品', value: overview.value.lowStockCount || 0, unit: '个', trend: '需优先处理', type: 'warning' },
  { key: 'alertCount', title: '异常预警数', value: overview.value.alertCount || 0, unit: '条', trend: '待处理经营风险', type: 'danger' },
] : [])

const hasDashboardData = computed(() => Number(overview.value?.todayOrderCount || 0) > 0 || salesTrend.value.seriesData.some(Number))
const alertTypeLabels = { LOW_STOCK: '库存', REFUND_ABNORMAL: '退款', SYNC_FAIL: '同步' }
const mapTrend = (rows, valueKey) => ({
  xAxis: rows.map((item) => item.date?.slice(5) || ''),
  seriesData: rows.map((item) => Number(item[valueKey] || 0)),
})

const loadDashboard = async (showMessage = false) => {
  loading.value = true
  loadError.value = ''
  try {
    const [overviewResult, sales, orders, stocks, alerts] = await Promise.all([
      getDashboardOverview(), getSalesTrend(), getOrderTrend(), getLowStockTop(), getLatestAlerts(),
    ])
    overview.value = overviewResult
    salesTrend.value = mapTrend(sales || [], 'salesAmount')
    orderTrend.value = mapTrend(orders || [], 'orderCount')
    lowStockTop.value = (stocks || []).map((item) => ({ ...item, warehouse: item.warehouseName, availableStock: item.availableStockQty, safetyStock: item.safeStockQty, status: item.warningStatus }))
    latestAlerts.value = (alerts || []).map((item) => ({ id: item.id, type: item.alertType, level: item.alertLevel, title: item.alertTitle, content: item.alertContent, createdAt: item.createdAt }))
    if (showMessage) ElMessage.success('经营数据已刷新')
  } catch (error) {
    loadError.value = error.message
    ElMessage.error(error.message)
  } finally { loading.value = false }
}

const handleSync = async () => {
  isSyncing.value = true
  try {
    await syncMockAll()
    await loadDashboard()
    ElMessage.success('模拟 ERP 数据同步成功，经营看板已更新')
  } catch (error) { ElMessage.error(error.message) }
  finally { isSyncing.value = false }
}

const handleGenerateReport = async () => {
  isGenerating.value = true
  try { await generateReport(); ElMessage.success('今日经营日报已生成，可前往经营日报页面查看') }
  catch (error) { ElMessage.error(error.message) }
  finally { isGenerating.value = false }
}

const handleRefresh = () => loadDashboard(true)
onMounted(loadDashboard)
</script>

<template>
  <section v-loading="loading" class="dashboard-page">
    <PageHeader
      title="首页经营看板"
      description="汇总订单、退款、库存和预警数据，自动呈现今日经营情况"
    >
      <template #actions>
        <el-button type="primary" :loading="isSyncing" @click="handleSync">
          同步模拟 ERP 数据
        </el-button>
        <el-button :loading="isGenerating" @click="handleGenerateReport">
          生成经营日报
        </el-button>
        <el-button @click="handleRefresh">刷新</el-button>
      </template>
    </PageHeader>

    <el-alert v-if="loadError" class="load-error" type="error" :title="loadError" :closable="false" show-icon />

    <template v-if="hasDashboardData">
      <div class="stat-grid">
        <StatCard
          v-for="item in displayOverview"
          :key="item.key"
          v-bind="item"
        />
      </div>

      <div class="chart-grid">
        <SectionCard title="近 7 日销售额趋势" :description="`今日销售额 ¥${Number(overview?.todaySalesAmount || 0).toLocaleString()}，较昨日 ${Number(overview?.salesGrowthRate || 0) >= 0 ? '+' : ''}${overview?.salesGrowthRate || 0}%`">
          <TrendChart
            title="销售额"
            :x-axis="salesTrend.xAxis"
            :series-data="salesTrend.seriesData"
            type="line"
            :height="250"
          />
        </SectionCard>

        <SectionCard title="近 7 日订单量趋势" :description="`今日完成 ${overview?.todayOrderCount || 0} 单，较昨日 ${Number(overview?.orderGrowthRate || 0) >= 0 ? '+' : ''}${overview?.orderGrowthRate || 0}%`">
          <TrendChart
            title="订单量"
            :x-axis="orderTrend.xAxis"
            :series-data="orderTrend.seriesData"
            type="bar"
            :height="250"
          />
        </SectionCard>
      </div>

      <div class="risk-grid">
        <SectionCard title="Top 5 低库存商品" description="依据可售库存与安全库存自动识别">
          <el-table :data="lowStockTop" class="risk-table" size="small">
            <el-table-column prop="productName" label="商品" min-width="150" show-overflow-tooltip />
            <el-table-column prop="warehouse" label="仓库" width="110" show-overflow-tooltip />
            <el-table-column prop="availableStock" label="可售库存" width="84" align="right" />
            <el-table-column prop="safetyStock" label="安全库存" width="84" align="right" />
            <el-table-column label="状态" width="88" align="center">
              <template #default="scope">
                <StatusTag :status="scope.row.status" />
              </template>
            </el-table-column>
          </el-table>
        </SectionCard>

        <SectionCard title="最新异常预警" description="优先关注高风险与待处理事项">
          <div class="alert-list">
            <article v-for="alert in latestAlerts" :key="alert.id" class="alert-item">
              <div class="alert-item__main">
                <div class="alert-item__title-row">
                  <span class="alert-type">{{ alertTypeLabels[alert.type] }}</span>
                  <strong>{{ alert.title }}</strong>
                </div>
                <p>{{ alert.content }}</p>
                <time>{{ formatDateTime(alert.createdAt) }}</time>
              </div>
              <StatusTag :status="alert.level" />
            </article>
            <el-empty v-if="!latestAlerts.length" description="暂无异常预警" :image-size="72" />
          </div>
        </SectionCard>
      </div>
    </template>

    <el-empty
      v-else
      class="dashboard-empty"
      description="暂无经营数据，请先点击「同步模拟 ERP 数据」生成演示数据。"
    >
      <el-button type="primary" :loading="isSyncing" @click="handleSync">
        同步模拟 ERP 数据
      </el-button>
    </el-empty>
  </section>
</template>

<style scoped>
.dashboard-page {
  min-height: calc(100vh - 104px);
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.chart-grid,
.risk-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 18px;
}

.risk-table {
  width: 100%;
}

.risk-table :deep(.el-table__header th) {
  color: var(--color-text-secondary);
  font-weight: 600;
  background: #fafbfc;
}

.alert-list {
  display: flex;
  min-height: 226px;
  flex-direction: column;
}

.alert-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 0;
  border-bottom: 1px solid var(--color-border-light);
}

.alert-item:first-child { padding-top: 2px; }
.alert-item:last-child { padding-bottom: 2px; border-bottom: 0; }

.alert-item__main {
  min-width: 0;
}

.alert-item__title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.alert-item__title-row strong {
  overflow: hidden;
  color: var(--color-text);
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.alert-type {
  flex: 0 0 auto;
  padding: 2px 6px;
  color: var(--color-primary);
  font-size: 11px;
  background: var(--color-primary-soft);
  border-radius: 4px;
}

.alert-item p {
  display: -webkit-box;
  margin: 6px 0 5px;
  overflow: hidden;
  color: var(--color-text-secondary);
  font-size: 12px;
  line-height: 1.55;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
}

.alert-item time {
  color: var(--color-text-tertiary);
  font-size: 11px;
}

.dashboard-empty {
  min-height: 520px;
  background: var(--color-card);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

</style>
