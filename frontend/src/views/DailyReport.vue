<script setup>
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import { generateReport, getReports, pushReportToFeishu } from '../api/report'
import PageHeader from '../components/PageHeader.vue'
import SectionCard from '../components/SectionCard.vue'
import StatCard from '../components/StatCard.vue'
import StatusTag from '../components/StatusTag.vue'
const reports = ref([])
const selectedReport = ref(null)
const activeAction = ref('')
const loading = ref(false)
const loadError = ref('')
const mapReport = (item) => ({
  ...item,
  salesAmount: Number(item.totalSalesAmount || 0), orderCount: item.totalOrderCount || 0,
  alertCount: item.abnormalAlertCount || 0, feishuPushed: Boolean(item.feishuPushed),
  content: `【${item.reportDate} 电商经营日报】\n\n一、核心指标\n销售额：¥${Number(item.totalSalesAmount || 0).toLocaleString()}\n订单数：${item.totalOrderCount || 0} 单\n退款金额：¥${Number(item.refundAmount || 0).toLocaleString()}\n低库存商品：${item.lowStockCount || 0} 个\n异常预警：${item.abnormalAlertCount || 0} 条\n\n二、经营摘要\n${item.reportSummary || '暂无经营摘要'}\n\n三、风险提醒与经营建议\n${item.businessSuggestion || '暂无经营建议'}`,
})
const metrics = computed(() => [
  { title: '销售额', value: `¥${Number(selectedReport.value?.salesAmount || 0).toLocaleString()}`, trend: '当日已支付订单', type: 'normal' },
  { title: '订单数', value: selectedReport.value?.orderCount || 0, unit: '单', trend: '当日订单规模', type: 'success' },
  { title: '退款金额', value: `¥${Number(selectedReport.value?.refundAmount || 0).toLocaleString()}`, trend: '关注退款波动', type: 'warning' },
  { title: '低库存商品', value: selectedReport.value?.lowStockCount || 0, unit: '个', trend: '需优先处理', type: 'warning' },
  { title: '异常预警', value: selectedReport.value?.alertCount || 0, unit: '条', trend: '经营风险汇总', type: 'danger' },
])
const loadReports = async (preferredId, showMessage = false) => {
  loading.value = true
  loadError.value = ''
  try {
    const result = await getReports({ pageNo: 1, pageSize: 100 })
    reports.value = (result?.records || []).map(mapReport)
    selectedReport.value = reports.value.find((item) => item.id === preferredId) || reports.value[0] || null
    if (showMessage) ElMessage.success('经营日报已刷新')
  } catch (error) { loadError.value = error.message; reports.value = []; selectedReport.value = null; ElMessage.error(error.message) }
  finally { loading.value = false }
}
const runAction = async (action) => {
  activeAction.value = action
  try {
    if (action === 'generate') {
      const report = await generateReport()
      await loadReports(report.id)
      ElMessage.success('今日经营日报已生成')
    } else {
      if (!selectedReport.value) { ElMessage.warning('请先生成经营日报'); return }
      const result = await pushReportToFeishu(selectedReport.value.id)
      await loadReports(selectedReport.value.id)
      if (result.status === 'SUCCESS') ElMessage.success('经营日报已推送至飞书')
      else ElMessage.warning(`${result.failReason}，失败记录已保存，可继续演示`)
    }
  } catch (error) { ElMessage.error(error.message) }
  finally { activeAction.value = '' }
}
const copyReport = async () => {
  if (!selectedReport.value) { ElMessage.warning('请先生成经营日报'); return }
  try { await navigator.clipboard.writeText(selectedReport.value.content); ElMessage.success('日报内容已复制') }
  catch { ElMessage.warning('浏览器未授权剪贴板，请手动复制日报内容') }
}
onMounted(loadReports)
</script>

<template>
  <section class="report-page">
    <PageHeader title="经营日报" description="自动汇总销售、订单、退款、库存和异常预警，生成老板日报">
      <template #actions><el-button type="primary" :loading="activeAction === 'generate'" @click="runAction('generate')">生成日报</el-button><el-button :loading="activeAction === 'push'" @click="runAction('push')">推送飞书</el-button><el-button @click="copyReport">复制日报</el-button></template>
    </PageHeader>
    <el-alert v-if="loadError" class="load-error" type="error" :title="loadError" :closable="false" show-icon />
    <div v-if="selectedReport" v-loading="loading">
    <div class="metric-grid"><StatCard v-for="(item, index) in metrics" :key="index" v-bind="item" /></div>
    <div class="report-grid">
      <SectionCard title="老板视角经营日报" :description="`日报日期：${selectedReport.reportDate}`">
        <template #actions><StatusTag :status="selectedReport.feishuPushed ? 'SUCCESS' : 'PENDING'" :label="selectedReport.feishuPushed ? '已推送飞书' : '待推送'" /></template>
        <div class="report-paper">{{ selectedReport.content }}</div>
      </SectionCard>
      <SectionCard title="历史日报" description="点击记录查看历史日报内容">
        <el-table :data="reports" highlight-current-row @row-click="selectedReport = $event">
          <el-table-column prop="reportDate" label="日期" min-width="108" /><el-table-column prop="salesAmount" label="销售额" min-width="100" align="right"><template #default="scope">¥{{ scope.row.salesAmount.toLocaleString() }}</template></el-table-column><el-table-column prop="orderCount" label="订单" width="72" align="right" /><el-table-column label="飞书" width="86" align="center"><template #default="scope"><StatusTag :status="scope.row.feishuPushed ? 'SUCCESS' : 'PENDING'" :label="scope.row.feishuPushed ? '已推送' : '待推送'" /></template></el-table-column>
        </el-table>
      </SectionCard>
    </div>
    </div>
    <el-empty v-else-if="!loading" description="暂无经营日报，请先同步模拟 ERP 数据并生成日报"><el-button type="primary" @click="runAction('generate')">生成今日日报</el-button></el-empty>
  </section>
</template>

<style scoped>
.report-page { min-height: calc(100vh - 104px); }
.metric-grid { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 14px; margin-bottom: 18px; }
.report-grid { display: grid; grid-template-columns: minmax(0, 1.35fr) minmax(360px, .65fr); gap: 18px; align-items: start; }
.report-paper { min-height: 450px; padding: 24px 28px; color: var(--color-text); font-size: 14px; line-height: 2; white-space: pre-line; background: linear-gradient(#fff, #fcfdff); border: 1px solid var(--color-border-light); border-radius: 8px; }
</style>
