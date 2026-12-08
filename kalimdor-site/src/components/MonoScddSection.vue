<!-- 脚手架页第 4 屏：SCDD 闭环开发范式介绍，四步闭环 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import MonoHead from './MonoHead.vue'

const { SCDD, CHROME } = useCopy()
</script>

<template>
  <section id="scdd" class="sec">
    <div class="wrap">
      <MonoHead name="SCDD" :note="CHROME.scddNote" />

      <div class="scdd">
        <div class="scdd__intro">
          <p class="scdd__title">
            {{ SCDD.title }}
            <span v-if="SCDD.tag" class="scdd__tag">{{ SCDD.tag }}</span>
          </p>
          <p class="scdd__full">{{ SCDD.full }}</p>
          <p class="scdd__lead">{{ SCDD.lead }}</p>
        </div>

        <div class="loop">
          <article v-for="(step, i) in SCDD.loop" :key="step.k" class="loop__item">
            <span class="loop__no">0{{ i + 1 }}</span>
            <h3 class="loop__k">{{ step.k }}</h3>
            <p class="loop__v">{{ step.v }}</p>
          </article>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
/* 末屏：上留白与其它屏一致，下留白补足到页脚的间距 */
.sec {
  padding: 128px 0 80px;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.scdd {
  display: grid;
  grid-template-columns: minmax(0, 320px) minmax(0, 1fr);
  gap: 48px;
  padding-top: 8px;
}

.scdd__title {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin: 0 0 10px;
  color: var(--m-ink);
  font-size: 22px;
  font-weight: 700;
  line-height: 1.3;
}

.scdd__tag {
  padding: 1px 7px;
  border: 1px solid var(--m-line-2);
  color: var(--m-ink-3);
  font-family: var(--m-mono);
  font-size: 9.5px;
  font-weight: 400;
  letter-spacing: 0.08em;
}

.scdd__full {
  margin: 0 0 14px;
  color: var(--m-ink-3);
  font-family: var(--m-mono);
  font-size: 12px;
  letter-spacing: 0.02em;
}

.scdd__lead {
  margin: 0;
  color: var(--m-ink-2);
  font-size: 14px;
  line-height: 1.85;
}

.loop {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 24px 32px;
  border-top: 1px solid var(--m-line-2);
}

.loop__item {
  min-width: 0;
  padding-top: 20px;
  border-top: 1px solid var(--m-line);
}

.loop__no {
  display: block;
  margin-bottom: 8px;
  color: var(--m-accent);
  font-family: var(--m-mono);
  font-size: 10px;
  letter-spacing: 0.14em;
}

.loop__k {
  margin: 0 0 6px;
  color: var(--m-ink);
  font-size: 15px;
  font-weight: 700;
}

.loop__v {
  margin: 0;
  color: var(--m-ink-2);
  font-size: 13px;
  line-height: 1.8;
}

@media (max-width: 1020px) {
  .scdd {
    grid-template-columns: minmax(0, 1fr);
    gap: 32px;
  }
}

@media (max-width: 720px) {
  .sec {
    padding: 84px 0 48px;
  }

  .loop {
    grid-template-columns: minmax(0, 1fr);
    gap: 20px;
  }
}
</style>
