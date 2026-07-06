<script setup>
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import { generateAlerts, getAlerts, handleAlert } from '../api/alert'
import { formatDateTime } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import SectionCard from '../components/SectionCard.vue'
import StatCard from '../components/StatCard.vue'
import StatusTag from '../components/StatusTag.vue'
const rows = ref([])
const generating = ref(false)
const loading = ref(false)
const handlingAll = ref(false)
const loadError = ref('')
const typeLabels = { LOW_STOCK: '库存不足', REFUND_ABNORMAL: '退款异常', SYNC_FAIL: '同步失败' }
const stats = computed(() => [
  { title: '高风险', value: rows.value.filter((item) => item.level === 'HIGH').length, unit: '条', trend: '需优先处理', type: 'danger' },
  { title: '中风险', value: rows.value.filter((item) => ['MEDIUM', 'MIDDLE'].includes(item.level)).length, unit: '条', trend: '建议今日处理', type: 'warning' },
  { title: '低风险', value: rows.value.filter((item) => item.level === 'LOW').length, unit: '条', trend: '持续观察', type: 'normal' },
  { title: '待处理', value: rows.value.filter((item) => item.status === 'PENDING').length, unit: '条', trend: '尚未关闭', type: 'warning' },
])
const mapAlert = (item) => ({ id: item.id, bizId: item.bizId, type: item.alertType, level: item.alertLevel, title: item.alertTitle, content: item.alertContent, status: item.status, createdAt: item.createdAt })
const loadAlerts = async (showMessage = false) => {
  loading.value = true
  loadError.value = ''
  try {
    const result = await getAlerts({ pageNo: 1, pageSize: 100 })
    rows.value = (result?.records || []).map(mapAlert)
    if (showMessage) ElMessage.success('预警数据已刷新')
  } catch (error) { loadError.value = error.message; rows.value = []; ElMessage.error(error.message) }
  finally { loading.value = false }
}
const generateAlert = async () => {
  generating.value = true
  try {
    const result = await generateAlerts()
    await loadAlerts()
    ElMessage.success(`经营风险扫描完成，新增 ${result.generatedCount} 条，跳过重复 ${result.skippedCount} 条`)
  } catch (error) { ElMessage.error(error.message) }
  finally { generating.value = false }
}
const markAllRead = async () => {
  const pending = rows.value.filter((item) => item.status === 'PENDING')
  if (!pending.length) { ElMessage.info('当前没有待处理预警'); return }
  handlingAll.value = true
  try { await Promise.all(pending.map((item) => handleAlert(item.id))); await loadAlerts(); ElMessage.success('全部待处理预警已处理') }
  catch (error) { ElMessage.error(error.message) }
  finally { handlingAll.value = false }
}
const resolveAlert = async (row) => {
  try { await handleAlert(row.id); await loadAlerts(); ElMessage.success('预警已处理') }
  catch (error) { ElMessage.error(error.message) }
}
onMounted(loadAlerts)
</script>

<template>
  <section class="business-page">
    <PageHeader title="预警中心" description="自动识别低库存、退款异常和同步失败等经营风险">
      <template #actions><el-button type="primary" :loading="generating" @click="generateAlert">生成预警</el-button><el-button :loading="handlingAll" @click="markAllRead">全部标记已处理</el-button><el-button @click="loadAlerts(true)">刷新</el-button></template>
    </PageHeader>
    <el-alert v-if="loadError" class="load-error" type="error" :title="loadError" :closable="false" show-icon />
    <div class="stat-grid"><StatCard v-for="(item, index) in stats" :key="index" v-bind="item" /></div>
    <SectionCard title="风险预警明细" :description="`共 ${rows.length} 条预警记录`">
      <el-table v-loading="loading" :data="rows" :max-height="520" stripe>
        <el-table-column label="类型" width="96"><template #default="scope">{{ typeLabels[scope.row.type] }}</template></el-table-column><el-table-column label="等级" width="86" align="center"><template #default="scope"><StatusTag :status="scope.row.level" /></template></el-table-column>
        <el-table-column prop="title" label="标题" min-width="190" show-overflow-tooltip /><el-table-column prop="content" label="内容" min-width="320" show-overflow-tooltip /><el-table-column label="状态" width="90" align="center"><template #default="scope"><StatusTag :status="scope.row.status" /></template></el-table-column><el-table-column label="创建时间" width="158"><template #default="scope">{{ formatDateTime(scope.row.createdAt) }}</template></el-table-column>
        <el-table-column label="操作" width="110" fixed="right"><template #default="scope"><el-button link type="primary" :disabled="scope.row.status === 'HANDLED'" @click="resolveAlert(scope.row)">标记处理</el-button></template></el-table-column>
      </el-table>
      <el-empty v-if="!loading && !rows.length" description="暂无预警数据，请先同步模拟 ERP 数据并生成预警" />
    </SectionCard>
  </section>
</template>

<style scoped>
.business-page { min-height: calc(100vh - 104px); }
.stat-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; margin-bottom: 18px; }
</style>
