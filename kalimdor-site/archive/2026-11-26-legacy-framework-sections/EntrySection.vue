<!-- 第 4 屏：三类入口按包名分派 -->
<script setup lang="ts">
defineProps<{
  title: string
  lead: string
  columns: readonly string[]
  rows: readonly { prefix: string; pkg: string; user: string }[]
  note: string
}>()
</script>

<template>
  <section id="entry" class="band">
    <div class="wrap">
      <p class="kicker">ENTRY</p>
      <h2 class="display">{{ title }}</h2>
      <p class="lede">{{ lead }}</p>
      <div class="entry card" role="table">
        <div class="entry__head" role="row">
          <span v-for="name in columns" :key="name" role="columnheader">{{ name }}</span>
        </div>
        <div v-for="row in rows" :key="row.prefix" class="entry__row" role="row">
          <span class="entry__prefix mono" role="cell">{{ row.prefix }}</span>
          <span class="entry__pkg mono" role="cell">{{ row.pkg }}</span>
          <span class="entry__user" role="cell">{{ row.user }}</span>
        </div>
      </div>
      <p class="entry__note">{{ note }}</p>
    </div>
  </section>
</template>

<style scoped>
.entry {
  overflow: hidden;
}

.entry__head,
.entry__row {
  display: grid;
  grid-template-columns: 12em minmax(0, 1fr) 10em;
  gap: 16px;
  padding: 14px 20px;
  border-bottom: 1px solid var(--km-divider);
}

.entry__head {
  padding: 10px 20px;
  background: var(--km-bg-section);
  color: var(--km-text-3);
  font-family: var(--km-mono);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.1em;
}

.entry__row:last-child {
  border-bottom: 0;
}

.entry__prefix {
  color: var(--km-primary-dk);
  font-size: 13px;
  font-weight: 700;
}

.entry__pkg {
  color: var(--km-text-2);
  font-size: 13px;
  word-break: break-all;
}

.entry__user {
  color: var(--km-text);
  font-size: 13px;
}

.entry__note {
  margin: 12px 0 0;
  color: var(--km-text-2);
  font-size: 13px;
}

@media (max-width: 800px) {
  .entry__head {
    display: none;
  }

  .entry__row {
    grid-template-columns: minmax(0, 1fr);
    gap: 4px;
    padding: 14px 16px;
  }
}
</style>
