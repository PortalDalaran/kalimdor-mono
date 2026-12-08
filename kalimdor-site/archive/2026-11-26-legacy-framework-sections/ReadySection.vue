<!-- 第 2 屏：「你要做的事 → 现成的东西 → 凭证」三列对照 -->
<script setup lang="ts">
defineProps<{
  title: string
  lead: string
  columns: readonly string[]
  rows: readonly {
    need: string
    have: string
    proof: readonly string[]
  }[]
}>()
</script>

<template>
  <section id="ready" class="band">
    <div class="wrap">
      <p class="kicker">READY</p>
      <h2 class="display">{{ title }}</h2>
      <p class="lede">{{ lead }}</p>
      <div class="ready" role="table" :aria-label="title">
        <div class="ready__head" role="row">
          <span v-for="name in columns" :key="name" role="columnheader">{{ name }}</span>
        </div>
        <div v-for="row in rows" :key="row.need" class="ready__row" role="row">
          <span class="ready__need" role="cell">{{ row.need }}</span>
          <span class="ready__have" role="cell">{{ row.have }}</span>
          <span class="ready__proof" role="cell">
            <code v-for="item in row.proof" :key="item">{{ item }}</code>
          </span>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.ready {
  border-top: 1px solid var(--km-divider);
}

.ready__head,
.ready__row {
  display: grid;
  grid-template-columns: 13em minmax(0, 1fr) 19em;
  gap: 20px;
  padding: 14px 0;
  border-bottom: 1px solid var(--km-divider);
}

.ready__head {
  padding: 10px 0;
  color: var(--km-text-3);
  font-family: var(--km-mono);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.1em;
}

.ready__need {
  color: var(--km-text);
  font-size: 14px;
  font-weight: 700;
  line-height: 1.6;
}

.ready__have {
  color: var(--km-text-2);
  font-size: 14px;
  line-height: 1.8;
}

.ready__proof {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-content: start;
}

.ready__proof code {
  padding: 3px 8px;
  border: 1px solid var(--km-divider);
  border-radius: 4px;
  background: var(--km-primary-lt);
  color: var(--km-primary-dk);
  font-size: 11px;
  line-height: 1.6;
  word-break: break-all;
}

@media (max-width: 900px) {
  .ready__head {
    display: none;
  }

  .ready__row {
    grid-template-columns: minmax(0, 1fr);
    gap: 6px;
    padding: 16px 0;
  }
}
</style>
