<script setup lang="ts">
import { useCopy } from '../i18n'
import SectionHead from './SectionHead.vue'

const { PILLARS } = useCopy()

type PillarRow = { k: string; tag?: string; v: string }

type PillarGroup = {
  key: string
  index: string
  name: string
  claim: string
  count: string
  rows: PillarRow[]
}

/** content.ts 里是 as const 字面量，个别行没有 tag，这里统一成可选的形状 */
const groups = PILLARS.groups as unknown as PillarGroup[]
</script>

<template>
  <section id="proof" class="sec">
    <div class="wrap">
      <SectionHead :name="PILLARS.name" :note="PILLARS.note" />

      <div v-for="group in groups" :key="group.key" class="grp">
        <div class="grp__head">
          <h3 class="grp__name">{{ group.name }}</h3>
          <span class="grp__count">{{ group.count }}</span>
        </div>
        <p class="grp__claim">{{ group.claim }}</p>

        <div class="grp__rows">
          <div v-for="row in group.rows" :key="row.k" class="row">
            <div class="row__k">
              {{ row.k }}
              <span v-if="row.tag" class="row__tag">{{ row.tag }}</span>
            </div>
            <div class="row__v">
              {{ row.v }}
            </div>
          </div>
        </div>
      </div>
      <div class="tail">
        <p v-for="row in PILLARS.foot" :key="row.k" class="tail__row">
          <span class="tail__k">{{ row.k }}</span>
          <span class="tail__v">{{ row.v }}</span>
        </p>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.grp + .grp {
  margin-top: 30px;
  padding-top: 28px;
  border-top: 1px solid var(--f-rule);
}

.grp__head {
  display: flex;
  align-items: baseline;
  gap: 14px;
}

.grp__name {
  margin: 0;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: 20px;
  font-weight: 500;
  line-height: 1.4;
  letter-spacing: 0.04em;
}

.grp__count {
  margin-left: auto;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.1em;
}

.grp__claim {
  max-width: 42em;
  margin: 10px 0 0;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.9;
}

.grp__rows {
  margin-top: 26px;
  border-top: 1px solid var(--f-rule);
}

.row {
  display: grid;
  grid-template-columns: 10em minmax(0, 1fr);
  gap: 24px;
  align-items: baseline;
  padding: 13px 0;
  border-bottom: 1px solid var(--f-rule);
}

.row:last-child {
  border-bottom: 0;
}

.row__k {
  color: var(--f-ink);
  font-size: 15.5px;
  font-weight: 700;
}

.row__tag {
  display: inline-block;
  margin-left: 8px;
  padding: 0 5px;
  border: 1px solid var(--f-rule-2);
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10px;
  font-weight: 400;
  letter-spacing: 0.04em;
  vertical-align: 1px;
}

.row__v {
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.75;
}

/* 三组之后的附注：组名左、内容右，跟上面表格同一个左边缘 */
.tail {
  margin-top: 34px;
  padding-top: 18px;
  border-top: 1px solid var(--f-rule-2);
}

.tail__row {
  display: grid;
  grid-template-columns: 10em minmax(0, 1fr);
  gap: 24px;
  align-items: baseline;
  margin: 0;
  padding: 6px 0;
}

.tail__k {
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.tail__v {
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.85;
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .grp + .grp {
    margin-top: 40px;
    padding-top: 32px;
  }

  .grp__head {
    gap: 10px;
  }

  .grp__name {
    font-size: 22px;
  }

  .grp__claim {
    margin-top: 8px;
  }

  .grp__rows {
    margin-top: 20px;
  }

  .row {
    grid-template-columns: minmax(0, 1fr);
    gap: 4px;
  }

  .row__tag {
    margin-left: 6px;
  }
}
</style>
