<!-- 第 6 屏：9 个 MCP 工具与三级风险 -->
<script setup lang="ts">
defineProps<{
  title: string
  lead: string
  columns: readonly string[]
  tools: readonly { module: string; name: string; risk: string; body: string }[]
  levels: readonly { name: string; body: string }[]
  note: string
}>()
</script>

<template>
  <section id="agent" class="band">
    <div class="wrap">
      <p class="kicker">AGENT</p>
      <h2 class="display">{{ title }}</h2>
      <p class="lede">{{ lead }}</p>
      <div class="mcp card" role="table">
        <div class="mcp__head" role="row">
          <span v-for="name in columns" :key="name" role="columnheader">{{ name }}</span>
        </div>
        <div v-for="tool in tools" :key="tool.name" class="mcp__row" role="row">
          <span class="mcp__module mono" role="cell">{{ tool.module }}</span>
          <span class="mcp__name mono" role="cell">{{ tool.name }}</span>
          <span role="cell">
            <span class="mcp__risk" :class="{ 'is-write': tool.risk !== '只读' }">{{ tool.risk }}</span>
          </span>
          <span class="mcp__body" role="cell">{{ tool.body }}</span>
        </div>
      </div>

      <p class="mcp__label mono">风险三级</p>
      <ul class="grid-3">
        <li v-for="level in levels" :key="level.name" class="card cell">
          <h3>{{ level.name }}</h3>
          <p>{{ level.body }}</p>
        </li>
      </ul>

      <p class="mcp__note">{{ note }}</p>
    </div>
  </section>
</template>

<style scoped>
.mcp {
  overflow: hidden;
}

.mcp__head,
.mcp__row {
  display: grid;
  grid-template-columns: 6.5em 20em 5em minmax(0, 1fr);
  gap: 14px;
  align-items: baseline;
  padding: 12px 18px;
  border-bottom: 1px solid var(--km-divider);
}

.mcp__head {
  padding: 10px 18px;
  background: var(--km-bg-section);
  color: var(--km-text-3);
  font-family: var(--km-mono);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.1em;
}

.mcp__row:last-child {
  border-bottom: 0;
}

.mcp__module {
  color: var(--km-text-3);
  font-size: 12px;
}

.mcp__name {
  color: var(--km-primary-dk);
  font-size: 12.5px;
  font-weight: 600;
  word-break: break-all;
}

.mcp__risk {
  display: inline-block;
  padding: 2px 8px;
  border: 1px solid var(--km-divider);
  border-radius: 999px;
  background: var(--km-primary-lt);
  color: var(--km-primary-dk);
  font-size: 11px;
  white-space: nowrap;
}

.mcp__risk.is-write {
  border-color: var(--km-accent);
  background: var(--km-accent-lt);
  color: var(--km-accent-dk);
}

.mcp__body {
  color: var(--km-text-2);
  font-size: 13px;
  line-height: 1.7;
}

.mcp__label {
  margin: 24px 0 10px;
  color: var(--km-accent-dk);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.mcp__note {
  margin: 16px 0 0;
  color: var(--km-text-2);
  font-size: 13px;
  line-height: 1.8;
}

@media (max-width: 860px) {
  .mcp__head {
    display: none;
  }

  .mcp__row {
    grid-template-columns: 5.5em minmax(0, 1fr);
    gap: 6px 12px;
    padding: 14px 16px;
  }

  .mcp__body {
    grid-column: 1 / -1;
  }
}
</style>
