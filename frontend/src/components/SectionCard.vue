<script setup>
defineProps({
  title: {
    type: String,
    default: '',
  },
  description: {
    type: String,
    default: '',
  },
  padding: {
    type: String,
    default: '20px',
  },
})
</script>

<template>
  <section class="section-card" :style="{ '--section-padding': padding }">
    <header v-if="title || description || $slots.actions" class="section-card__header">
      <div>
        <h2 v-if="title">{{ title }}</h2>
        <p v-if="description">{{ description }}</p>
      </div>
      <div v-if="$slots.actions" class="section-card__actions">
        <slot name="actions" />
      </div>
    </header>
    <div class="section-card__body">
      <slot />
    </div>
  </section>
</template>

<style scoped>
.section-card {
  min-width: 0;
  background: var(--color-card);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.section-card__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding: 18px var(--section-padding) 15px;
  border-bottom: 1px solid var(--color-border-light);
}

.section-card__header h2 {
  margin: 0;
  color: var(--color-text);
  font-size: 16px;
  line-height: 1.5;
}

.section-card__header p {
  margin: 4px 0 0;
  color: var(--color-text-tertiary);
  font-size: 12px;
  line-height: 1.6;
}

.section-card__actions {
  flex: 0 0 auto;
}

.section-card__body {
  padding: var(--section-padding);
}
</style>
