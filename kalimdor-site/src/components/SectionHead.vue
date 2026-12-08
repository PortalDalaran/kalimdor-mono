<script setup lang="ts">
defineProps<{
  name: string
  note?: string
}>()
</script>

<template>
  <div class="head">
    <span class="head__mark" aria-hidden="true"></span>
    <h2 class="head__name">{{ name }}</h2>
    <span v-if="note" class="head__note">{{ note }}</span>
  </div>
</template>

<style scoped>
.head {
  display: flex;
  align-items: baseline;
  gap: 16px;
  padding-bottom: 10px;
  margin-bottom: 38px;
}

/* 章名前面一颗赭石点，和脚手架页同一套，不再用 01、02 */
.head__mark {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--f-accent);
  align-self: center;
  flex: none;
  transform: translateY(-1px);
}

.head__name {
  margin: 0;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: 24px;
  font-weight: 500;
  letter-spacing: 0.04em;
}

.head__note {
  margin-left: auto;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.08em;
  text-align: right;
}

@media (max-width: 720px) {
  .head__note {
    display: none;
  }

  .head__name {
    font-size: 20px;
  }
}
</style>
