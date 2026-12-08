<!-- 脚手架页第 4 屏：仓库六个目录与三端端口 -->
<script setup lang="ts">
import { SHAPE } from '../content'
import SectionHead from './SectionHead.vue'
</script>

<template>
  <section id="shape" class="sec">
    <div class="wrap">
      <SectionHead no="04" name="仓库" note="六目录 · 端口固定" />

      <p class="cap">表 4-1　一个仓库，六个目录，各管一件事</p>

      <div class="dx">
        <div v-for="dir in SHAPE.dirs" :key="dir.name" class="row">
          <p class="row__k">{{ dir.name }}</p>
          <p class="row__v">{{ dir.body }}</p>
        </div>
      </div>

      <p class="tail">{{ SHAPE.ports }}</p>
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
  grid-template-columns: 11em minmax(0, 1fr);
  gap: 24px;
  align-items: baseline;
  padding: 14px 0;
  border-bottom: 1px solid var(--f-rule);
}

.row:last-child {
  border-bottom: 0;
}

.row__k {
  margin: 0;
  color: var(--f-ink);
  font-family: var(--f-mono);
  font-size: 12.5px;
  font-weight: 400;
  letter-spacing: 0.02em;
}

.row__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.75;
}

.tail {
  margin: 26px 0 0;
  padding-top: 16px;
  border-top: 1px solid var(--f-rule-2);
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11.5px;
  line-height: 1.9;
  letter-spacing: 0.02em;
}

@media (max-width: 720px) {
  .sec { padding-top: 64px; }

  .row {
    grid-template-columns: minmax(0, 1fr);
    gap: 4px;
  }
}
</style>
