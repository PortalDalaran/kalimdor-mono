<!-- 框架页第 4 屏：上手。本地五步 + 每步的完成标准，版面沿用 02/03 的通栏表 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import SectionHead from './SectionHead.vue'

const { QUICKSTART } = useCopy()
</script>

<template>
  <section id="start" class="sec">
    <div class="wrap">
      <SectionHead :name="QUICKSTART.name" :note="QUICKSTART.note" />

      <p class="cap">{{ QUICKSTART.caption }}</p>
      <p class="lead">{{ QUICKSTART.lead }}</p>

      <div class="dx">
        <div v-for="step in QUICKSTART.steps" :key="step.n" class="row">
          <p class="row__n">{{ step.n }}</p>
          <p class="row__k">{{ step.title }}</p>
          <p class="row__v">{{ step.body }}</p>
          <p class="row__done">{{ step.done }}</p>
        </div>
      </div>

      <p class="tail">{{ QUICKSTART.closing }}</p>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.cap {
  margin: 0 0 14px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.06em;
}

.lead {
  max-width: 40em;
  margin: 0 0 26px;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.9;
}

.dx {
  border-top: 1px solid var(--f-rule);
}

.row {
  display: grid;
  grid-template-columns: 1.6em 8em minmax(0, 1fr) 13em;
  gap: 24px;
  align-items: baseline;
  padding: 14px 0;
  border-bottom: 1px solid var(--f-rule);
}

.row:last-child {
  border-bottom: 0;
}

.row__n {
  margin: 0;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.row__k {
  margin: 0;
  color: var(--f-ink);
  font-size: 15px;
  font-weight: 700;
}

.row__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.75;
}

.row__done {
  margin: 0;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11.5px;
  line-height: 1.8;
}

.tail {
  margin: 26px 0 0;
  padding-top: 16px;
  border-top: 1px solid var(--f-rule-2);
  color: var(--f-ink-2);
  font-size: 13px;
  line-height: 1.9;
}

@media (max-width: 900px) {
  .row {
    grid-template-columns: 1.6em 8em minmax(0, 1fr);
    gap: 6px 20px;
  }

  .row__v {
    grid-column: 3;
  }

  .row__done {
    grid-column: 2 / 4;
    font-family: var(--f-sans);
    color: var(--f-ink-4);
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .row {
    grid-template-columns: 1.6em minmax(0, 1fr);
    gap: 4px 14px;
  }

  .row__v {
    grid-column: 2;
  }

  .row__done {
    grid-column: 2;
  }

  .lead {
    margin-bottom: 20px;
  }
}
</style>
