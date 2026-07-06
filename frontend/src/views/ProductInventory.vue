<script setup>
import { ElMessage } from 'element-plus'
import { computed, onMounted, ref } from 'vue'
import { generateAlerts } from '../api/alert'
import { getInventories, getLowStockInventories, recalculateInventories } from '../api/inventory'
import PageHeader from '../components/PageHeader.vue'
import SectionCard from '../components/SectionCard.vue'
import StatusTag from '../components/StatusTag.vue'
const rows = ref([])
const lowStockRows = ref([])
const activeAction = ref('')
const loading = ref(false)
const loadError = ref('')
const riskCount = computed(() => lowStockRows.value.length)
const mapInventory = (item) => ({ ...item, warehouse: item.warehouseName, currentStock: item.stockQty, lockedStock: item.lockedStockQty, availableStock: item.availableStockQty, safetyStock: item.safeStockQty, sales7d: item.recent7dSales, suggestedReplenishment: item.suggestedReplenishQty, status: item.warningStatus })
const loadInventories = async (showMessage = false) => {
  loading.value = true
  loadError.value = ''
  try {
    const [page, lowStocks] = await Promise.all([getInventories({ pageNo: 1, pageSize: 100 }), getLowStockInventories()])
    rows.value = (page?.records || []).map(mapInventory)
    lowStockRows.value = lowStocks || []
    if (showMessage) ElMessage.success('库存数据已刷新')
  } catch (error) { loadError.value = error.message; rows.value = []; lowStockRows.value = []; ElMessage.error(error.message) }
  finally { loading.value = false }
}
const runAction = async (action) => {
  activeAction.value = action
  try {
    if (action === 'calculate') {
      const count = await recalculateInventories()
      await loadInventories()
      ElMessage.success(`库存指标已重新计算，共更新 ${count} 条记录`)
    } else {
      const result = await generateAlerts()
      ElMessage.success(`库存风险扫描完成，新增 ${result.generatedCount} 条预警`)
    }
  } catch (error) { ElMessage.error(error.message) }
  finally { activeAction.value = '' }
}
const rowClassName = ({ row }) => row.status === 'OUT_OF_STOCK' ? 'inventory-row--danger' : row.status === 'LOW_STOCK' ? 'inventory-row--warning' : ''
onMounted(loadInventories)
</script>

<template>
  <section class="business-page">
    <PageHeader title="商品库存" description="根据当前库存、安全库存和近 7 日销量自动识别库存风险">
      <template #actions><el-button type="primary" :loading="activeAction === 'calculate'" @click="runAction('calculate')">重新计算库存</el-button><el-button :loading="activeAction === 'alert'" @click="runAction('alert')">生成库存预警</el-button><el-button @click="loadInventories(true)">刷新</el-button></template>
    </PageHeader>
    <el-alert v-if="loadError" class="load-error" type="error" :title="loadError" :closable="false" show-icon />
    <el-alert class="rule-alert" type="info" :closable="false" show-icon><template #title><strong>库存风险计算规则</strong></template><div>可售库存 = 当前库存 - 锁定库存　｜　低库存判断 = 可售库存 ≤ 安全库存　｜　建议补货量 = max(近7日销量 × 2 - 可售库存, 0)</div></el-alert>
    <SectionCard title="商品库存明细" :description="`当前 ${rows.length} 个 SKU，其中 ${riskCount} 个存在风险`">
      <el-table v-loading="loading" :data="rows" :max-height="560" :row-class-name="rowClassName" stripe>
        <el-table-column prop="productCode" label="商品编码" width="116" fixed="left" /><el-table-column prop="productName" label="商品名称" min-width="142" fixed="left" /><el-table-column prop="warehouse" label="仓库" min-width="112" />
        <el-table-column prop="currentStock" label="当前库存" width="84" align="right" /><el-table-column prop="lockedStock" label="锁定库存" width="84" align="right" /><el-table-column prop="availableStock" label="可售库存" width="84" align="right" /><el-table-column prop="safetyStock" label="安全库存" width="84" align="right" /><el-table-column prop="sales7d" label="近7日销量" width="90" align="right" />
        <el-table-column label="建议补货" width="92" align="right"><template #default="scope"><strong class="replenishment">{{ scope.row.suggestedReplenishment }}</strong></template></el-table-column><el-table-column label="状态" width="90" align="center" fixed="right"><template #default="scope"><StatusTag :status="scope.row.status" /></template></el-table-column>
      </el-table>
      <el-empty v-if="!loading && !rows.length" description="暂无库存数据，请先同步模拟 ERP 数据" />
    </SectionCard>
  </section>
</template>

<style scoped>
.business-page { min-height: calc(100vh - 104px); }
.rule-alert { margin-bottom: 18px; border: 1px solid #cfe3ff; }
.replenishment { color: var(--color-danger); font-size: 15px; }
:deep(.inventory-row--warning td) { background: #fffaf0 !important; }
:deep(.inventory-row--danger td) { background: #fff2f0 !important; }
</style>
