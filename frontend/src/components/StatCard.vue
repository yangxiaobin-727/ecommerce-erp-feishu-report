<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: {
    type: String,
    required: true,
  },
  value: {
    type: [String, Number],
    required: true,
  },
  unit: {
    type: String,
    default: '',
  },
  trend: {
    type: [String, Number, Object],
    default: '',
  },
  type: {
    type: String,
    default: 'normal',
    validator: (value) => ['normal', 'success', 'warning', 'danger'].includes(value),
  },
})

const trendText = computed(() => {
  if (props.trend && typeof props.trend === 'object') {
    return props.trend.label || props.trend.value || ''
  }
  return props.trend
})

const trendDirection = computed(() => {
  if (props.trend && typeof props.trend === 'object') {
    return props.trend.direction || 'flat'
  }
  const content = String(props.trend || '')
  if (content.includes('+') || content.includes('↑')) return 'up'
  if (content.includes('-') || content.includes('↓')) return 'down'
  return 'flat'
})
</script>

<template>
  <article class="stat-card" :class="`stat-card--${type}`">
    <div class="stat-card__title">{{ title }}</div>
    <div class="stat-card__metric">
      <strong>{{ value }}</strong>
      <span v-if="unit">{{ unit }}</span>
    </div>
    <div v-if="trendText" class="stat-card__trend" :class="`is-${trendDirection}`">
      <span class="trend-dot" />
      {{ trendText }}
    </div>
    <slot />
  </article>
</template>

<style scoped>
.stat-card {
  position: relative;
  min-width: 0;
  padding: 18px 20px;
  overflow: hidden;
  background: var(--color-card);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.stat-card::before {
  position: absolute;
  inset: 0 auto 0 0;
  width: 3px;
  background: var(--stat-accent, var(--color-primary));
  content: '';
}

.stat-card--success { --stat-accent: var(--color-success); }
.stat-card--warning { --stat-accent: var(--color-warning); }
.stat-card--danger { --stat-accent: var(--color-danger); }

.stat-card__title {
  margin-bottom: 12px;
  color: var(--color-text-secondary);
  font-size: 13px;
}

.stat-card__metric {
  display: flex;
  align-items: baseline;
  gap: 5px;
  color: var(--color-text);
}

.stat-card__metric strong {
  overflow: hidden;
  font-size: 28px;
  font-weight: 750;
  line-height: 1.15;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stat-card__metric span {
  color: var(--color-text-secondary);
  font-size: 13px;
}

.stat-card__trend {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 12px;
  color: var(--color-text-tertiary);
  font-size: 12px;
}

.trend-dot {
  width: 6px;
  height: 6px;
  background: currentcolor;
  border-radius: 50%;
}

.stat-card__trend.is-up { color: var(--color-success); }
.stat-card__trend.is-down { color: var(--color-danger); }
</style>
