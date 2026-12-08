<!-- 商务合作页第 4 屏：交付方式与边界。钱怎么算、什么不含，写在前头 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import SectionHead from './SectionHead.vue'

const { COOP_SCOPE, CHROME } = useCopy()
</script>

<template>
  <section id="scope" class="sec">
    <div class="wrap">
      <SectionHead :name="COOP_SCOPE.name" :note="COOP_SCOPE.note" />

      <p class="lead">{{ COOP_SCOPE.lead }}</p>

      <div class="block">
        <p class="block__label">{{ CHROME.deliveryLabel }}</p>
        <div class="rows">
          <div v-for="row in COOP_SCOPE.deliver" :key="row.k" class="row">
            <p class="row__k">{{ row.k }}</p>
            <p class="row__v">{{ row.v }}</p>
          </div>
        </div>
      </div>

      <div class="block">
        <p class="block__label">{{ CHROME.boundaryLabel }}</p>
        <div class="cards">
          <div v-for="row in COOP_SCOPE.bounds" :key="row.k" class="card">
            <p class="card__k">{{ row.k }}</p>
            <p class="card__v">{{ row.v }}</p>
          </div>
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

.lead {
  max-width: 42em;
  margin: -18px 0 32px;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.9;
}

.block + .block {
  margin-top: 46px;
}

.block__label {
  margin: 0 0 12px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.14em;
}

/* 交付两条：通栏表，名称一列说明一列 */
.rows {
  border-top: 2px solid var(--f-ink);
}

.row {
  display: grid;
  grid-template-columns: 11em minmax(0, 1fr);
  gap: 24px;
  align-items: baseline;
  padding: 14px 0 15px;
  border-bottom: 1px solid var(--f-rule);
}

.row__k {
  margin: 0;
  color: var(--f-ink);
  font-size: 15px;
  font-weight: 700;
  line-height: 1.5;
}

.row__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.8;
}

/* 边界四条：两列铺开，上沿同一条墨线，条目之间只留细线 */
.cards {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 48px;
  border-top: 2px solid var(--f-ink);
}

.card {
  padding: 14px 0 16px;
  border-bottom: 1px solid var(--f-rule);
}

.card__k {
  margin: 0 0 5px;
  color: var(--f-ink);
  font-size: 15px;
  font-weight: 700;
  line-height: 1.5;
}

.card__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.8;
}

@media (max-width: 900px) {
  .cards {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .lead {
    margin-top: -10px;
  }

  .block + .block {
    margin-top: 36px;
  }

  .row {
    grid-template-columns: minmax(0, 1fr);
    gap: 4px;
  }
}
</style>
