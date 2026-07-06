<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: {
    type: String,
    required: true,
  },
  label: {
    type: String,
    default: '',
  },
  size: {
    type: String,
    default: 'small',
  },
})

const statusMap = {
  PAID: { label: '已付款', type: 'primary' },
  SHIPPED: { label: '已发货', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' },
  FINISHED: { label: '已完成', type: 'success' },
  REFUNDED: { label: '已退款', type: 'warning' },
  CANCELLED: { label: '已取消', type: 'info' },
  WAIT_SHIP: { label: '待发货', type: 'warning' },
  RECEIVED: { label: '已签收', type: 'success' },
  SIGNED: { label: '已签收', type: 'success' },
  READ: { label: '已读', type: 'info' },
  UNREAD: { label: '未读', type: 'warning' },
  NORMAL: { label: '库存正常', type: 'success' },
  LOW_STOCK: { label: '低库存', type: 'warning' },
  OUT_OF_STOCK: { label: '已缺货', type: 'danger' },
  HIGH: { label: '高风险', type: 'danger' },
  MEDIUM: { label: '中风险', type: 'warning' },
  MIDDLE: { label: '中风险', type: 'warning' },
  LOW: { label: '低风险', type: 'info' },
  PENDING: { label: '待处理', type: 'warning' },
  RESOLVED: { label: '已处理', type: 'success' },
  HANDLED: { label: '已处理', type: 'success' },
  SUCCESS: { label: '成功', type: 'success' },
  FAILED: { label: '失败', type: 'danger' },
  RUNNING: { label: '同步中', type: 'primary' },
}

const config = computed(() => statusMap[props.status] || { label: props.status, type: 'info' })
const displayLabel = computed(() => props.label || config.value.label)
</script>

<template>
  <el-tag :type="config.type" :size="size" effect="light" round>
    {{ displayLabel }}
  </el-tag>
</template>
