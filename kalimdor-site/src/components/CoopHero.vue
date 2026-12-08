<!-- 商务合作页首屏：一句主张 + 三条事实（范围、上线方式、交付物） -->
<script setup lang="ts">
import { useCopy } from '../i18n'

const { COOP_INTRO } = useCopy()
</script>

<template>
  <section id="coop" class="sec">
    <div class="wrap">
      <h1 class="claim">
        <span v-for="line in COOP_INTRO.claim" :key="line">{{ line }}</span>
      </h1>

      <p class="lede">{{ COOP_INTRO.lede }}</p>

      <ul class="facts">
        <li v-for="fact in COOP_INTRO.facts" :key="fact.k" class="fact">
          <p class="fact__k">{{ fact.k }}</p>
          <p class="fact__v">{{ fact.v }}</p>
        </li>
      </ul>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 56px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.claim {
  margin: 0;
  padding-top: 6px;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: clamp(38px, 4.6vw, 58px);
  font-weight: 500;
  line-height: 1.32;
  letter-spacing: 0.01em;
}

.claim span {
  display: block;
}

.lede {
  max-width: 44em;
  margin: 28px 0 0;
  color: var(--f-ink-2);
  font-size: 15.5px;
  line-height: 1.95;
}

/* 三条事实通栏一排：竖线分格，与页脚的细线同一套规矩 */
.facts {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  padding: 0;
  margin: 56px 0 0;
  list-style: none;
  border-top: 1px solid var(--f-rule-2);
}

.fact {
  min-width: 0;
  padding: 16px 28px 0;
  border-left: 1px solid var(--f-rule);
}

.fact:first-child {
  padding-left: 0;
  border-left: 0;
}

.fact__k {
  margin: 0 0 6px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.14em;
}

.fact__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.8;
}

@media (max-width: 900px) {
  .facts {
    grid-template-columns: minmax(0, 1fr);
    margin-top: 44px;
  }

  .fact {
    padding: 14px 0 16px;
    border-left: 0;
    border-top: 1px solid var(--f-rule);
  }

  .fact:first-child {
    border-top: 0;
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 38px;
  }

  .claim {
    font-size: 32px;
    line-height: 1.38;
  }

  .lede {
    margin-top: 22px;
    font-size: 15px;
    line-height: 1.85;
  }
}
</style>
