<script setup>
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import { getNotifyRecords, testFeishuNotify } from '../api/notify'
import { formatDateTime } from '../utils/format'
import PageHeader from '../components/PageHeader.vue'
import SectionCard from '../components/SectionCard.vue'
import StatusTag from '../components/StatusTag.vue'
const records = ref([])
const testing = ref(false)
const loading = ref(false)
const loadError = ref('')
const webhookMissing = computed(() => {
  if (loading.value || !records.value.length) return false
  const hasSuccess = records.value.some((item) => item.status === 'SUCCESS')
  const hasMissingWebhookFailure = records.value.some((item) =>
    item.status === 'FAILED' && item.failureReason?.includes('Webhook 未配置'))
  return !hasSuccess && hasMissingWebhookFailure
})
const typeLabels = { DAILY_REPORT: '经营日报', INVENTORY_ALERT: '库存预警', SYNC_ALERT: '同步预警', TEST: '测试消息' }
const loadRecords = async (showMessage = false) => {
  loading.value = true
  loadError.value = ''
  try {
    const result = await getNotifyRecords({ pageNo: 1, pageSize: 100 })
    records.value = (result?.records || []).map((item) => ({ ...item, contentSummary: item.content, failureReason: item.failReason, sentAt: item.sentAt || item.createdAt }))
    if (showMessage) ElMessage.success('通知记录已刷新')
  } catch (error) { loadError.value = error.message; records.value = []; ElMessage.error(error.message) }
  finally { loading.value = false }
}
const testNotify = async () => {
  testing.value = true
  try {
    const result = await testFeishuNotify({ message: '电商 ERP Demo 飞书 Webhook 连通性测试' })
    await loadRecords()
    if (result.status === 'SUCCESS') ElMessage.success('飞书测试通知发送成功')
    else ElMessage.warning(`${result.failReason}，已生成失败记录用于演示`)
  } catch (error) { ElMessage.error(error.message) }
  finally { testing.value = false }
}
onMounted(loadRecords)
</script>

<template>
  <section class="business-page">
    <PageHeader title="飞书通知" description="记录经营日报、库存预警等消息的飞书推送结果">
      <template #actions><el-button type="primary" :loading="testing" @click="testNotify">测试飞书通知</el-button><el-button @click="loadRecords(true)">刷新</el-button></template>
    </PageHeader>
    <el-alert v-if="loadError" class="load-error" type="error" :title="loadError" :closable="false" show-icon />
    <el-alert v-if="webhookMissing" class="webhook-alert" title="当前未配置飞书 Webhook，推送会生成失败记录，但不影响演示流程。" type="warning" :closable="false" show-icon />
    <SectionCard title="通知记录" :description="`共 ${records.length} 条推送记录`">
      <el-table v-loading="loading" :data="records" :max-height="520" stripe>
        <el-table-column label="类型" width="104"><template #default="scope">{{ typeLabels[scope.row.notifyType] }}</template></el-table-column><el-table-column prop="channel" label="渠道" width="80" /><el-table-column prop="title" label="标题" min-width="210" show-overflow-tooltip /><el-table-column prop="contentSummary" label="内容摘要" min-width="300" show-overflow-tooltip />
        <el-table-column label="状态" width="86" align="center"><template #default="scope"><StatusTag :status="scope.row.status" /></template></el-table-column><el-table-column prop="failureReason" label="失败原因" min-width="160"><template #default="scope"><span :class="{ failure: scope.row.failureReason }">{{ scope.row.failureReason || '--' }}</span></template></el-table-column><el-table-column label="发送时间" width="158"><template #default="scope">{{ formatDateTime(scope.row.sentAt) }}</template></el-table-column>
      </el-table>
      <el-empty v-if="!loading && !records.length" description="暂无通知记录，请先生成日报并尝试推送飞书" />
    </SectionCard>
  </section>
</template>

<style scoped>
.business-page { min-height: calc(100vh - 104px); }
.webhook-alert { margin-bottom: 18px; border: 1px solid #ffe2a8; }
.failure { color: var(--color-danger); }
</style>
