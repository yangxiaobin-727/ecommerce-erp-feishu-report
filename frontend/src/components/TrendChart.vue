<script setup>
import * as echarts from 'echarts'
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const props = defineProps({
  title: {
    type: String,
    default: '',
  },
  xAxis: {
    type: Array,
    default: () => [],
  },
  seriesData: {
    type: Array,
    default: () => [],
  },
  type: {
    type: String,
    default: 'line',
    validator: (value) => ['line', 'bar'].includes(value),
  },
  height: {
    type: [String, Number],
    default: 300,
  },
})

const chartRef = ref(null)
let chartInstance = null
let resizeObserver = null

const chartHeight = computed(() => (
  typeof props.height === 'number' ? `${props.height}px` : props.height
))

const normalizedSeries = computed(() => {
  if (!props.seriesData.length) return []
  if (typeof props.seriesData[0] === 'object' && Array.isArray(props.seriesData[0].data)) {
    return props.seriesData.map((series) => ({
      ...series,
      type: series.type || props.type,
      smooth: (series.type || props.type) === 'line',
      barMaxWidth: 28,
    }))
  }
  return [{
    name: props.title,
    type: props.type,
    data: props.seriesData,
    smooth: props.type === 'line',
    barMaxWidth: 28,
  }]
})

const renderChart = async () => {
  await nextTick()
  if (!chartRef.value) return
  if (!chartInstance) chartInstance = echarts.init(chartRef.value)

  chartInstance.setOption({
    color: ['#1677ff', '#52c41a', '#faad14'],
    tooltip: { trigger: 'axis' },
    grid: { left: 12, right: 18, top: 20, bottom: 8, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: props.type === 'bar',
      data: props.xAxis,
      axisLine: { lineStyle: { color: '#e5e6eb' } },
      axisTick: { show: false },
      axisLabel: { color: '#8f959e' },
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#8f959e' },
      splitLine: { lineStyle: { color: '#f0f1f2', type: 'dashed' } },
    },
    series: normalizedSeries.value.map((series) => ({
      ...series,
      showSymbol: false,
      lineStyle: { width: 3 },
      areaStyle: series.type === 'line' ? { opacity: 0.08 } : undefined,
      itemStyle: { borderRadius: series.type === 'bar' ? [5, 5, 0, 0] : 0 },
    })),
  }, true)
}

onMounted(() => {
  renderChart()
  if (typeof ResizeObserver !== 'undefined') {
    resizeObserver = new ResizeObserver(() => chartInstance?.resize())
    resizeObserver.observe(chartRef.value)
  } else {
    window.addEventListener('resize', handleResize)
  }
})

const handleResize = () => chartInstance?.resize()

watch(() => [props.xAxis, props.seriesData, props.type], renderChart, { deep: true })

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
  chartInstance = null
})
</script>

<template>
  <div ref="chartRef" class="trend-chart" :style="{ height: chartHeight }" />
</template>

<style scoped>
.trend-chart {
  width: 100%;
  min-height: 220px;
}
</style>
