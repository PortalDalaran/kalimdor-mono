<!-- 脚手架页第 3 屏：四步走完一个新实体 -->
<script setup lang="ts">
import { FLOW } from '../content'
</script>

<template>
  <section id="flow" class="band">
    <div class="wrap">
      <p class="kicker">FLOW</p>
      <h2 class="display">{{ FLOW.title }}</h2>
      <p class="lede">{{ FLOW.lead }}</p>
      <div class="flow" role="table">
        <div class="flow__head" role="row">
          <span v-for="name in FLOW.columns" :key="name" role="columnheader">{{ name }}</span>
        </div>
        <div v-for="step in FLOW.steps" :key="step.n" class="flow__row" role="row">
          <span class="flow__n mono" role="cell">0{{ step.n }}</span>
          <span class="flow__cell" role="cell">
            <strong>{{ step.title }}</strong>
            <span class="flow__body">{{ step.body }}</span>
          </span>
          <span class="flow__result" role="cell">{{ step.result }}</span>
        </div>
      </div>
      <p class="flow__note">{{ FLOW.note }}</p>
    </div>
  </section>
</template>

<style scoped>
.flow {
  border-top: 1px solid var(--km-divider);
}

.flow__head,
.flow__row {
  display: grid;
  grid-template-columns: 3.5em minmax(0, 1fr) 19em;
  gap: 16px;
  padding: 14px 0;
  border-bottom: 1px solid var(--km-divider);
}

.flow__head {
  padding: 10px 0;
  color: var(--km-text-3);
  font-family: var(--km-mono);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.1em;
}

.flow__n {
  color: var(--km-accent-dk);
  font-size: 12px;
  font-weight: 700;
}

.flow__cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.flow__cell strong {
  color: var(--km-text);
  font-size: 14.5px;
}

.flow__body {
  color: var(--km-text-2);
  font-size: 13.5px;
  line-height: 1.8;
}

.flow__result {
  color: var(--km-primary-dk);
  font-size: 13px;
  line-height: 1.8;
}

.flow__note {
  margin: 14px 0 0;
  color: var(--km-text-2);
  font-size: 13px;
}

@media (max-width: 800px) {
  .flow__head {
    display: none;
  }

  .flow__row {
    grid-template-columns: 3em minmax(0, 1fr);
    gap: 6px 12px;
  }

  .flow__result {
    grid-column: 2;
  }
}
</style>
