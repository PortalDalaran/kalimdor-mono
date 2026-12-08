<!-- 脚手架页第 6 屏：本地五步 -->
<script setup lang="ts">
import { START } from '../content'
</script>

<template>
  <section id="start" class="band">
    <div class="wrap">
      <p class="kicker">START</p>
      <h2 class="display">{{ START.title }}</h2>
      <p class="lede">{{ START.lead }}</p>
      <div class="start" role="table">
        <div class="start__head" role="row">
          <span v-for="name in START.columns" :key="name" role="columnheader">{{ name }}</span>
        </div>
        <div v-for="step in START.steps" :key="step.n" class="start__row" role="row">
          <span class="start__n mono" role="cell">0{{ step.n }}</span>
          <span class="start__cell" role="cell">
            <strong>{{ step.title }}</strong>
            <span class="start__body">{{ step.body }}</span>
          </span>
          <span class="start__done" role="cell">{{ step.done }}</span>
        </div>
      </div>
      <p class="start__closing">{{ START.closing }}</p>
    </div>
  </section>
</template>

<style scoped>
.start {
  border-top: 1px solid var(--km-divider);
}

.start__head,
.start__row {
  display: grid;
  grid-template-columns: 3.5em minmax(0, 1fr) 18em;
  gap: 16px;
  padding: 14px 0;
  border-bottom: 1px solid var(--km-divider);
}

.start__head {
  padding: 10px 0;
  color: var(--km-text-3);
  font-family: var(--km-mono);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.1em;
}

.start__n {
  color: var(--km-accent-dk);
  font-size: 12px;
  font-weight: 700;
}

.start__cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.start__cell strong {
  color: var(--km-text);
  font-size: 14.5px;
}

.start__body {
  color: var(--km-text-2);
  font-size: 13.5px;
  line-height: 1.8;
}

.start__done {
  color: var(--km-primary-dk);
  font-size: 13px;
  line-height: 1.8;
}

.start__closing {
  margin: 18px 0 0;
  color: var(--km-text-2);
  font-size: 13px;
}

@media (max-width: 800px) {
  .start__head {
    display: none;
  }

  .start__row {
    grid-template-columns: 3em minmax(0, 1fr);
    gap: 6px 12px;
  }

  .start__done {
    grid-column: 2;
  }
}
</style>
