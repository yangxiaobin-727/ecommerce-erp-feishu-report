<script setup>
import { ElMessage } from 'element-plus'
import { ref } from 'vue'
import { askBusinessQuestion } from '../api/ai'
import PageHeader from '../components/PageHeader.vue'
import SectionCard from '../components/SectionCard.vue'
import StatusTag from '../components/StatusTag.vue'
const aiQuestions = ['今天经营情况怎么样？', '今天哪些商品库存不足？', '退款金额是否异常？', '帮我生成今天的老板日报']

const question = ref('')
const loading = ref(false)
const answer = ref('')
const relatedType = ref('')
const relatedData = ref([])

const ask = async (presetQuestion = '') => {
  if (presetQuestion) question.value = presetQuestion
  if (!question.value.trim()) { ElMessage.warning('请输入经营问题'); return }
  loading.value = true
  try {
    const result = await askBusinessQuestion(question.value.trim())
    answer.value = result.answer
    const raw = result.relatedData || []
    if (result.intent === 'LOW_STOCK_ANALYSIS') {
      relatedType.value = 'inventory'
      relatedData.value = raw.map((item) => ({ ...item, warehouse: item.warehouseName, availableStock: item.availableStockQty, safetyStock: item.safeStockQty, suggestedReplenishment: item.suggestedReplenishQty, status: item.warningStatus }))
    } else if (['BUSINESS_OVERVIEW', 'REFUND_ANALYSIS'].includes(result.intent)) {
      const data = raw[0] || {}
      relatedType.value = 'overview'
      relatedData.value = [
        { key: 'sales', title: '今日销售额', value: `¥${Number(data.todaySalesAmount || 0).toLocaleString()}`, unit: '' },
        { key: 'orders', title: '今日订单数', value: data.todayOrderCount || 0, unit: '单' },
        { key: 'refund', title: '今日退款额', value: `¥${Number(data.todayRefundAmount || 0).toLocaleString()}`, unit: '' },
        { key: 'stock', title: '低库存', value: data.lowStockCount || 0, unit: '个' },
        { key: 'alerts', title: '待处理预警', value: data.alertCount || 0, unit: '条' },
      ]
    } else if (result.intent === 'BOSS_REPORT') {
      relatedType.value = 'report'
      relatedData.value = raw.map((item) => ({ ...item, content: `${item.reportSummary || ''}\n\n${item.businessSuggestion || ''}` }))
    } else { relatedType.value = 'suggestion'; relatedData.value = [] }
  } catch (error) { answer.value = ''; relatedData.value = []; ElMessage.error(error.message) }
  finally { loading.value = false }
}
</script>

<template>
  <section class="ai-page">
    <PageHeader title="AI 经营问答" description="基于订单、库存、退款和日报数据，支持自然语言查询经营情况" />
    <div class="ai-grid">
      <SectionCard title="常用经营问题" description="点击问题即可快速生成分析结果">
        <div class="question-list"><el-button v-for="item in aiQuestions" :key="item" class="question-chip" plain @click="ask(item)">{{ item }}</el-button></div>
      </SectionCard>
      <SectionCard title="向经营助手提问" description="当前连接后端规则问答服务，不需要真实大模型 Key">
        <div class="ask-box"><el-input v-model="question" size="large" placeholder="例如：今天哪些商品库存不足？" clearable @keyup.enter="ask()" /><el-button type="primary" size="large" :loading="loading" @click="ask()">提问</el-button></div>
      </SectionCard>
    </div>

    <SectionCard class="answer-card" title="经营分析回答" description="AI 根据当前经营数据给出的摘要与建议">
      <div v-loading="loading" class="answer-content" :class="{ empty: !answer }">
        <template v-if="answer"><div class="ai-avatar">AI</div><div class="answer-text">{{ answer }}</div></template>
        <el-empty v-else description="请选择常用问题，或输入问题后点击提问" :image-size="86" />
      </div>
    </SectionCard>

    <SectionCard v-if="relatedData.length" class="related-card" title="关联经营数据" description="回答所引用的实时业务数据">
      <el-table v-if="relatedType === 'inventory'" :data="relatedData" stripe><el-table-column prop="productName" label="商品" min-width="160" /><el-table-column prop="warehouse" label="仓库" min-width="120" /><el-table-column prop="availableStock" label="可售库存" width="90" align="right" /><el-table-column prop="safetyStock" label="安全库存" width="90" align="right" /><el-table-column prop="suggestedReplenishment" label="建议补货" width="90" align="right" /><el-table-column label="状态" width="90" align="center"><template #default="scope"><StatusTag :status="scope.row.status" /></template></el-table-column></el-table>
      <el-descriptions v-else-if="relatedType === 'overview'" :column="5" border><el-descriptions-item v-for="item in relatedData" :key="item.key" :label="item.title">{{ item.value }} {{ item.unit }}</el-descriptions-item></el-descriptions>
      <div v-else class="report-reference">{{ relatedData[0]?.content }}</div>
    </SectionCard>
  </section>
</template>

<style scoped>
.ai-page { min-height: calc(100vh - 104px); }
.ai-grid { display: grid; grid-template-columns: minmax(420px, .8fr) minmax(0, 1.2fr); gap: 18px; margin-bottom: 18px; }
.question-list { display: flex; flex-wrap: wrap; gap: 10px; }
.question-chip { margin: 0; }
.ask-box { display: flex; gap: 12px; }
.answer-card, .related-card { margin-bottom: 18px; }
.answer-content { min-height: 150px; display: flex; align-items: flex-start; gap: 16px; }
.answer-content.empty { align-items: center; justify-content: center; }
.ai-avatar { display: grid; width: 42px; height: 42px; flex: 0 0 auto; color: #fff; font-weight: 800; background: linear-gradient(135deg, #1677ff, #7c5cff); border-radius: 12px; place-items: center; }
.answer-text, .report-reference { color: var(--color-text); font-size: 14px; line-height: 1.9; white-space: pre-line; }
</style>
