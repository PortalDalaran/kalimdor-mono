<!-- 商务合作页第 3 屏：替换四步，每步挂交付物；末尾一段交代为什么不做局部缝补 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import SectionHead from './SectionHead.vue'

const { COOP_STEPS, CHROME } = useCopy()
</script>

<template>
  <section id="steps" class="sec">
    <div class="wrap">
      <SectionHead :name="COOP_STEPS.name" :note="COOP_STEPS.note" />

      <p class="lead">{{ COOP_STEPS.lead }}</p>

      <div class="steps">
        <article v-for="step in COOP_STEPS.steps" :key="step.n" class="step">
          <p class="step__n">{{ step.n }}</p>
          <h3 class="step__title">{{ step.title }}</h3>
          <p class="step__body">{{ step.body }}</p>
          <p class="step__out">
            <span class="step__label">{{ CHROME.deliverable }}</span
            >{{ step.out }}
          </p>
        </article>
      </div>

      <div class="why">
        <div class="why__intro">
          <h3 class="why__title">{{ COOP_STEPS.whyTitle }}</h3>
          <p class="why__lede">{{ COOP_STEPS.whyLede }}</p>
        </div>
        <ul class="why__list">
          <li v-for="item in COOP_STEPS.why" :key="item.k" class="why__item">
            <p class="why__k">{{ item.k }}</p>
            <p class="why__v">{{ item.v }}</p>
          </li>
        </ul>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.lead {
  max-width: 42em;
  margin: -18px 0 32px;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.9;
}

/* 四步一排：顶部墨线压住卡片上沿，不再给底色，保持纸面干净 */
.steps {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0 26px;
}

.step {
  display: flex;
  flex-direction: column;
  min-width: 0;
  padding-top: 14px;
  border-top: 2px solid var(--f-ink);
}

.step__n {
  margin: 0;
  color: var(--f-accent);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.14em;
}

.step__title {
  margin: 8px 0 10px;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: 21px;
  font-weight: 500;
  line-height: 1.4;
  letter-spacing: 0.04em;
}

.step__body {
  margin: 0 0 14px;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.8;
}

.step__out {
  margin: auto 0 0;
  padding-top: 10px;
  border-top: 1px solid var(--f-rule);
  color: var(--f-ink-3);
  font-size: 11.5px;
  line-height: 1.75;
}

.step__label {
  display: block;
  margin-bottom: 3px;
  font-family: var(--f-mono);
  font-size: 10px;
  letter-spacing: 0.14em;
}

/* 为什么整体换：浅墨底 + 赭石细边，作为这一屏的收束，不抢四步 */
.why {
  display: grid;
  grid-template-columns: minmax(0, 22em) minmax(0, 1fr);
  gap: 32px 56px;
  margin-top: 44px;
  padding: 24px 28px 26px;
  background: color-mix(in srgb, var(--f-ink) 4%, transparent);
  border-left: 2px solid var(--f-accent);
}

.why__title {
  margin: 0 0 10px;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: 19px;
  font-weight: 500;
  line-height: 1.45;
  letter-spacing: 0.04em;
}

.why__lede {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 13px;
  line-height: 1.85;
}

.why__list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px 28px;
  padding: 0;
  margin: 0;
  list-style: none;
}

.why__item {
  min-width: 0;
  padding-top: 2px;
}

.why__k {
  margin: 0 0 5px;
  color: var(--f-ink);
  font-size: 13.5px;
  font-weight: 700;
}

.why__v {
  margin: 0;
  color: var(--f-ink-3);
  font-size: 12.5px;
  line-height: 1.8;
}

@media (max-width: 1020px) {
  .steps {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 30px 26px;
  }

  .why {
    grid-template-columns: minmax(0, 1fr);
    gap: 22px;
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .lead {
    margin-top: -10px;
  }

  .steps {
    grid-template-columns: minmax(0, 1fr);
    gap: 26px;
  }

  .why {
    grid-template-columns: minmax(0, 1fr);
    padding: 20px 18px 22px;
  }

  .why__list {
    grid-template-columns: minmax(0, 1fr);
    gap: 14px;
  }
}
</style>
