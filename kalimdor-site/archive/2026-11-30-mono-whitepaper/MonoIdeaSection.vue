<!-- 脚手架页第 5 屏：三条主张，收束全页 -->
<script setup lang="ts">
import { IDEA } from '../content'
import SectionHead from './SectionHead.vue'

const rows = IDEA.points.map((point, i) => ({ no: `0${i + 1}`, ...point }))
</script>

<template>
  <section id="idea" class="sec">
    <div class="wrap">
      <SectionHead no="05" name="理念" note="三条主张 · 每条都落在代码上" />

      <p class="cap">表 5-1　为什么这么设计</p>

      <div class="dx">
        <div v-for="row in rows" :key="row.no" class="row">
          <p class="row__n">{{ row.no }}</p>
          <p class="row__k">{{ row.title }}</p>
          <p class="row__v">{{ row.body }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.cap {
  margin: 0 0 26px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.06em;
}

.dx {
  border-top: 1px solid var(--f-rule);
}

.row {
  display: grid;
  grid-template-columns: 2.4em 10em minmax(0, 1fr);
  gap: 24px;
  align-items: baseline;
  padding: 16px 0;
  border-bottom: 1px solid var(--f-rule);
}

.row:last-child {
  border-bottom: 0;
}

.row__n {
  margin: 0;
  color: var(--f-accent);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.row__k {
  margin: 0;
  color: var(--f-ink);
  font-size: 15.5px;
  font-weight: 700;
}

.row__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.8;
}

@media (max-width: 720px) {
  .sec { padding-top: 64px; }

  .row {
    grid-template-columns: 2.4em minmax(0, 1fr);
    gap: 5px 14px;
  }

  .row__v { grid-column: 2; }
}
</style>
