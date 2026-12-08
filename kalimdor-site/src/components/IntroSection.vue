<!-- 框架页首屏：标题、说明、构成三条自上而下，与合作页同一套竖向结构 -->
<script setup lang="ts">
defineProps<{
  brand: string
  claim: string
  lede: string
  points?: readonly { k: string; v: string }[]
  spec: readonly { k: string; v: string; note: string }[]
  /** 品牌名与主张太长时，主张另起一行，避免断在词中间 */
  stack?: boolean
}>()
</script>

<template>
  <section id="intro" class="sec">
    <div class="wrap">
      <h1 :class="{ 'h1--stack': stack }">
        <span class="h1__brand">{{ brand }}</span>
        <span class="h1__claim">{{ claim }}</span>
      </h1>

      <p class="lede">{{ lede }}</p>

      <ul v-if="points" class="points">
        <li v-for="point in points" :key="point.k" class="point">
          <p class="point__k">{{ point.k }}</p>
          <p class="point__v">{{ point.v }}</p>
        </li>
      </ul>

      <ul class="facts">
        <li v-for="row in spec" :key="row.k" class="fact">
          <p class="fact__k">{{ row.k }}</p>
          <p class="fact__v">
            {{ row.v }}<span>{{ row.note }}</span>
          </p>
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

h1 {
  margin: 0;
  padding-top: 6px;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: clamp(38px, 4.6vw, 58px);
  font-weight: 500;
  line-height: 1.32;
  letter-spacing: 0.01em;
}

.h1__brand {
  margin-right: 0.34em;
  font-family: var(--f-brand);
  letter-spacing: 0.005em;
}

.h1__claim {
  color: var(--f-ink);
}

/* 主张另起一行：品牌名收掉右距，两行等宽大字 */
.h1--stack .h1__brand,
.h1--stack .h1__claim {
  display: block;
}

.h1--stack .h1__brand {
  margin-right: 0;
  margin-bottom: 0.04em;
}

.lede {
  max-width: 44em;
  margin: 28px 0 0;
  color: var(--f-ink-2);
  font-size: 15.5px;
  line-height: 1.95;
  white-space: pre-line;
}

/* 首屏主张：名称一列、说明一列，行间用细线 */
.points {
  padding: 0;
  margin: 34px 0 0;
  list-style: none;
  border-top: 1px solid var(--f-rule);
}

.point {
  display: grid;
  grid-template-columns: 8em minmax(0, 1fr);
  gap: 20px;
  align-items: baseline;
  padding: 13px 0;
  border-bottom: 1px solid var(--f-rule);
}

.point__k {
  margin: 0;
  color: var(--f-ink);
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.01em;
}

.point__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.75;
}

/* 构成三条通栏一排，竖线分格，与合作页首屏同一套规矩 */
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

.fact__v span {
  display: block;
  margin-top: 4px;
  color: var(--f-ink-3);
  font-size: 12px;
  line-height: 1.7;
  white-space: pre-line;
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

  h1 {
    font-size: 32px;
    line-height: 1.38;
  }

  .lede {
    margin-top: 22px;
    font-size: 15px;
    line-height: 1.85;
  }

  .point {
    grid-template-columns: minmax(0, 1fr);
    gap: 4px;
  }
}
</style>
