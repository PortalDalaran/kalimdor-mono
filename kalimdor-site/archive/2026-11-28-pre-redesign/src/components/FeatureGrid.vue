<script setup lang="ts">
import { FEATURES } from '../content'
import SectionHead from './SectionHead.vue'
</script>

<template>
  <section id="features" class="sec">
    <div class="wrap">
      <SectionHead :no="FEATURES.no" :name="FEATURES.name" :note="FEATURES.note" />

      <div class="bom">
        <div class="bom__head">
          <span>{{ FEATURES.columns[0] }}</span>
          <span>{{ FEATURES.columns[1] }}</span>
          <span>{{ FEATURES.columns[2] }}</span>
        </div>
        <div v-for="row in FEATURES.rows" :key="row.group" class="bom__row">
          <span class="bom__group">{{ row.group }}</span>
          <span class="bom__items">{{ row.items }}</span>
          <span class="bom__count">{{ row.count }}</span>
        </div>
      </div>

      <p class="bom__foot">{{ FEATURES.foot }}</p>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.bom {
  border-top: 1px solid var(--f-rule-2);
}

.bom__head,
.bom__row {
  display: grid;
  grid-template-columns: 7.5em minmax(0, 1fr) 8em;
  gap: 20px;
  align-items: baseline;
}

.bom__head {
  padding: 8px 0 10px;
  border-bottom: 1px solid var(--f-rule);
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.16em;
}

.bom__head span:last-child {
  text-align: right;
}

.bom__row {
  padding: 16px 0;
  border-bottom: 1px solid var(--f-rule);
}

.bom__group {
  color: var(--f-ink);
  font-size: 14.5px;
  font-weight: 700;
}

.bom__items {
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.8;
}

.bom__count {
  color: var(--f-ink-4);
  font-family: var(--f-mono);
  font-size: 11.5px;
  text-align: right;
  letter-spacing: 0.04em;
}

.bom__foot {
  margin: 18px 0 0;
  color: var(--f-ink-4);
  font-family: var(--f-mono);
  font-size: 11.5px;
  letter-spacing: 0.03em;
  line-height: 1.9;
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .bom__head {
    display: none;
  }

  .bom__row {
    grid-template-columns: minmax(0, 1fr) auto;
    gap: 6px;
  }

  .bom__items {
    grid-column: 1 / -1;
    color: var(--f-ink-2);
  }
}
</style>
