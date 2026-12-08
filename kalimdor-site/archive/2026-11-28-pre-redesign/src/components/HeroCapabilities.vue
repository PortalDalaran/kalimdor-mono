<script setup lang="ts">
defineProps<{
  groups: readonly {
    title: string
    items: readonly { name: string; desc: string }[]
  }[]
}>()
</script>

<template>
  <ul class="caps">
    <li v-for="group in groups" :key="group.title" class="caps__group">
      <p class="caps__title">{{ group.title }}</p>
      <dl class="caps__list">
        <div v-for="item in group.items" :key="item.name" class="caps__row">
          <dt class="caps__name">{{ item.name }}</dt>
          <dd class="caps__desc">{{ item.desc }}</dd>
        </div>
      </dl>
    </li>
  </ul>
</template>

<style scoped>
.caps {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) minmax(0, 1.3fr);
  gap: 28px;
  padding: 0;
  margin: 0;
  list-style: none;
}

.caps__group {
  padding-top: 14px;
  border-top: 1px solid var(--km-hero-line);
}

.caps__title {
  margin: 0 0 10px;
  color: var(--km-hero-fg);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.caps__list {
  display: grid;
  gap: 8px;
  margin: 0;
}

.caps__row {
  display: grid;
  gap: 2px;
}

.caps__name {
  color: var(--km-hero-fg);
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.caps__desc {
  margin: 0;
  color: var(--km-hero-muted);
  font-size: 12px;
  line-height: 1.55;
  text-wrap: pretty;
  /* content.ts 里用 \n 手动断行，避免把「6 种」劈成 6 / 种 */
  white-space: pre-line;
}

@media (max-width: 980px) {
  .caps {
    grid-template-columns: minmax(0, 1fr);
    gap: 20px;
  }
}
</style>
