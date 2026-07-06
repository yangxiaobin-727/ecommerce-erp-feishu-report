<script setup>
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import { getSyncLogs, syncMockAll } from '../api/sync'
import { formatDateTime } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import SectionCard from '../components/SectionCard.vue'
import StatCard from '../components/StatCard.vue'
import StatusTag from '../components/StatusTag.vue'
const logs = ref([])
const activeSyncType = ref('')
const loading = ref(false)
const loadError = ref('')

const syncTypeLabels = {
  ALL: '全部数据',
  ORDER: '订单',
  INVENTORY: '库存',
  REFUND: '退款',
}

const overview = computed(() => {
  const today = new Date().toLocaleDateString('sv-SE')
  const todayLogs = logs.value.filter((item) => item.startedAt?.startsWith(today))
  return [
    { title: '今日同步次数', value: todayLogs.length, unit: '次', trend: '包含全部同步类型', type: 'normal' },
    { title: '成功批次', value: todayLogs.filter((item) => item.status === 'SUCCESS').length, unit: '批', trend: '数据写入正常', type: 'success' },
    { title: '失败批次', value: todayLogs.filter((item) => item.status === 'FAILED').length, unit: '批', trend: '需要检查并重试', type: 'danger' },
    { title: '最近同步时间', value: todayLogs[0]?.startedAt?.slice(11, 16) || '--', unit: '', trend: todayLogs[0] ? syncTypeLabels[todayLogs[0].syncType] : '暂无同步', type: 'warning' },
  ]
})

const normalizeLog = (item) => ({
  ...item,
  startedAt: item.startTime,
  finishedAt: item.endTime,
  durationMs: item.startTime && item.endTime ? Math.max(new Date(item.endTime) - new Date(item.startTime), 0) : null,
})

const loadLogs = async (showMessage = false) => {
  loading.value = true
  loadError.value = ''
  try {
    const result = await getSyncLogs({ pageNo: 1, pageSize: 100 })
    logs.value = (result?.records || []).map(normalizeLog)
    if (showMessage) ElMessage.success('同步日志已刷新')
  } catch (error) { loadError.value = error.message; ElMessage.error(error.message) }
  finally { loading.value = false }
}

const handleSync = async (syncType) => {
  activeSyncType.value = syncType
  try {
    await syncMockAll()
    await loadLogs()
    ElMessage.success(`${syncTypeLabels[syncType]}同步成功，已刷新同步记录`)
  } catch (error) { ElMessage.error(error.message) }
  finally { activeSyncType.value = '' }
}

const handleRefresh = () => loadLogs(true)

const formatDuration = (durationMs) => (
  durationMs === null || durationMs === undefined ? '--' : `${(durationMs / 1000).toFixed(1)} 秒`
)

onMounted(loadLogs)
</script>

<template>
  <section v-loading="loading" class="sync-page">
    <PageHeader
      title="数据同步"
      description="模拟从 ERP / 店铺系统同步商品、订单、库存和退款数据"
    >
      <template #actions>
        <el-button type="primary" :loading="activeSyncType === 'ALL'" @click="handleSync('ALL')">
          同步全部数据
        </el-button>
        <el-button :loading="activeSyncType === 'ORDER'" @click="handleSync('ORDER')">
          同步订单
        </el-button>
        <el-button :loading="activeSyncType === 'INVENTORY'" @click="handleSync('INVENTORY')">
          同步库存
        </el-button>
        <el-button @click="handleRefresh">刷新</el-button>
      </template>
    </PageHeader>

    <el-alert v-if="loadError" class="load-error" type="error" :title="loadError" :closable="false" show-icon />

    <div class="sync-overview">
      <StatCard
        v-for="(item, index) in overview"
        :key="index"
        v-bind="item"
      />
    </div>

    <SectionCard title="同步日志" description="展示模拟 ERP 数据同步批次、结果与执行耗时">
      <el-table :data="logs" :max-height="520" class="sync-table" size="small" stripe>
        <el-table-column prop="batchNo" label="批次号" min-width="178" fixed="left" />
        <el-table-column label="同步类型" width="92" align="center">
          <template #default="scope">{{ syncTypeLabels[scope.row.syncType] }}</template>
        </el-table-column>
        <el-table-column label="状态" width="88" align="center">
          <template #default="scope"><StatusTag :status="scope.row.status" /></template>
        </el-table-column>
        <el-table-column prop="totalCount" label="总数" width="76" align="right" />
        <el-table-column prop="successCount" label="成功" width="76" align="right" />
        <el-table-column prop="failedCount" label="失败" width="76" align="right">
          <template #default="scope">
            <span :class="{ 'failed-count': scope.row.failedCount > 0 }">{{ scope.row.failedCount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="耗时" width="86" align="right">
          <template #default="scope">{{ formatDuration(scope.row.durationMs) }}</template>
        </el-table-column>
        <el-table-column label="开始时间" min-width="158"><template #default="scope">{{ formatDateTime(scope.row.startedAt) }}</template></el-table-column>
        <el-table-column prop="finishedAt" label="结束时间" min-width="158">
          <template #default="scope">{{ formatDateTime(scope.row.finishedAt) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && !logs.length" description="暂无同步记录，请先同步模拟 ERP 数据" />
    </SectionCard>
  </section>
</template>

<style scoped>
.sync-page {
  min-height: calc(100vh - 104px);
}

.sync-overview {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.sync-table {
  width: 100%;
}

.sync-table :deep(.el-table__header th) {
  color: var(--color-text-secondary);
  font-weight: 600;
  background: #fafbfc;
}

.sync-table :deep(.el-table__row) {
  height: 52px;
}

.failed-count {
  color: var(--color-danger);
  font-weight: 700;
}
</style>
