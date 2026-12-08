<script setup lang="ts">
import { PILLARS } from '../content'
import SectionHead from './SectionHead.vue'

type PillarRow = { k: string; tag?: string; v: string; ev: string }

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
      <SectionHead :no="PILLARS.no" :name="PILLARS.name" :note="PILLARS.note" />

      <div v-for="group in groups" :key="group.key" class="pillar">
        <div class="pillar__rail">
          <p class="pillar__index">{{ group.index }}</p>
          <h3 class="pillar__name">{{ group.name }}</h3>
          <p class="pillar__claim">{{ group.claim }}</p>
          <p class="pillar__count">{{ group.count }}</p>
        </div>

        <div class="pillar__rows">
          <div v-for="row in group.rows" :key="row.k" class="row">
            <div class="row__k">
              {{ row.k }}
              <span v-if="row.tag" class="row__tag">{{ row.tag }}</span>
            </div>
            <div class="row__v">
              {{ row.v }}
              <span class="row__ev">{{ row.ev }}</span>
            </div>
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

.pillar {
  display: grid;
  grid-template-columns: minmax(0, 3.4fr) minmax(0, 8fr);
  gap: 56px;
  padding: 8px 0 56px;
  border-bottom: 1px solid var(--f-rule);
}

.pillar + .pillar {
  padding-top: 44px;
}

.pillar__rail {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.pillar__index {
  margin: 0;
  color: var(--f-ink-3);
  font-family: var(--f-num);
  font-size: 12px;
  letter-spacing: 0.1em;
}

.pillar__name {
  margin: 0;
  color: var(--f-ink);
  font-size: 32px;
  font-weight: 700;
  line-height: 1.3;
  letter-spacing: -0.01em;
}

.pillar__claim {
  max-width: 100%;
  margin: 4px 0 0;
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.85;
}

.pillar__count {
  margin: 14px 0 0;
  color: var(--f-accent);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.1em;
}

.pillar__rows {
  padding-left: 28px;
  border-top: 1px solid var(--f-rule-2);
  border-left: 1px solid var(--f-rule);
}

.row {
  display: grid;
  grid-template-columns: 9.5em minmax(0, 1fr);
  gap: 16px;
  align-items: baseline;
  padding: 15px 0 14px;
  border-bottom: 1px solid var(--f-rule);
}

.row:last-child {
  border-bottom: 0;
}

.row__k {
  color: var(--f-ink);
  font-size: 14.5px;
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

.row__ev {
  display: block;
  margin-top: 5px;
  color: var(--f-ink-4);
  font-family: var(--f-mono);
  font-size: 11.5px;
  letter-spacing: 0.02em;
  word-break: break-word;
}

@media (max-width: 980px) {
  .pillar {
    grid-template-columns: minmax(0, 1fr);
    gap: 24px;
  }

  .pillar__name {
    font-size: 26px;
  }

  .pillar__claim {
    max-width: none;
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .row {
    grid-template-columns: minmax(0, 1fr);
    gap: 4px;
  }
}
</style>
