<!-- 屏 5：边界 —— 不含什么、来源与下一步 -->
<script setup lang="ts">
import SectionHead from './SectionHead.vue'

defineProps<{
  name: string
  title: string
  limits: readonly { title: string; body: string }[]
  license: {
    label: string
    origin: string
    note: string
  }
}>()
</script>

<template>
  <section id="limits" class="sec">
    <div class="wrap">
      <SectionHead :name="name" :note="title" />

      <div class="notes">
        <div v-for="item in limits" :key="item.title" class="notes__row">
          <span class="notes__k">{{ item.title }}</span>
          <span class="notes__v">{{ item.body }}</span>
        </div>
      </div>

      <div class="lic">
        <p class="lic__label">{{ license.label }}</p>
        <p class="lic__origin">{{ license.origin }}</p>
        <p class="lic__note">{{ license.note }}</p>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.notes {
  border-top: 1px solid var(--f-rule);
}

.notes__row {
  display: grid;
  grid-template-columns: 10em minmax(0, 1fr);
  gap: 24px;
  align-items: baseline;
  padding: 15px 0;
  border-bottom: 1px solid var(--f-rule);
}

.notes__k {
  color: var(--f-ink);
  font-size: 14px;
  font-weight: 700;
}

.notes__v {
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.8;
}

.lic {
  margin-top: 48px;
  padding-top: 24px;
  border-top: 1px solid var(--f-rule);
}

.lic__label {
  margin: 0 0 14px;
  color: var(--f-ink-4);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.2em;
}

.lic__origin {
  max-width: none;
  margin: 0 0 14px;
  color: var(--f-ink);
  font-size: 14px;
  line-height: 2.05;
}

.lic__note {
  margin: 0;
  color: var(--f-ink-3);
  font-size: 12px;
  line-height: 1.9;
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .notes__row {
    grid-template-columns: minmax(0, 1fr);
    gap: 2px;
  }
}
</style>
