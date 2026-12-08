<!-- 商务合作页第 2 屏：六项提升。通栏四列，右列挂仓库里的锚点 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import SectionHead from './SectionHead.vue'

const { COOP_GAINS } = useCopy()
</script>

<template>
  <section id="gains" class="sec">
    <div class="wrap">
      <SectionHead :name="COOP_GAINS.name" :note="COOP_GAINS.note" />

      <p class="lead">{{ COOP_GAINS.lead }}</p>

      <div class="rows">
        <div v-for="row in COOP_GAINS.rows" :key="row.k" class="row">
          <p class="row__no">{{ row.no }}</p>
          <p class="row__k">{{ row.k }}</p>
          <p class="row__v">{{ row.v }}</p>
          <p class="row__anchor">{{ row.anchor }}</p>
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
  margin: -18px 0 30px;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.9;
}

.rows {
  border-top: 1px solid var(--f-rule);
}

.row {
  display: grid;
  grid-template-columns: 2.4em 8em minmax(0, 1fr) 12em;
  gap: 24px;
  align-items: baseline;
  padding: 15px 0;
  border-bottom: 1px solid var(--f-rule);
}

.row:last-child {
  border-bottom: 0;
}

.row__no {
  margin: 0;
  color: var(--f-accent);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.1em;
}

.row__k {
  margin: 0;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: 18px;
  font-weight: 500;
  letter-spacing: 0.04em;
}

.row__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.8;
}

.row__anchor {
  margin: 0;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.04em;
  line-height: 1.7;
  text-align: right;
}

@media (max-width: 1020px) {
  .row {
    grid-template-columns: 2.4em 6em minmax(0, 1fr);
    gap: 6px 20px;
  }

  .row__v {
    grid-column: 3;
  }

  .row__anchor {
    grid-column: 2 / 4;
    text-align: left;
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .lead {
    margin-top: -10px;
  }

  .row {
    grid-template-columns: 2.4em minmax(0, 1fr);
    gap: 4px 14px;
  }

  .row__k {
    font-size: 17px;
  }

  .row__v,
  .row__anchor {
    grid-column: 2;
  }
}
</style>
