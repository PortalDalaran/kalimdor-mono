<script setup lang="ts">
defineProps<{
  no: string
  name: string
  note?: string
}>()
</script>

<template>
  <div class="head">
    <span class="head__no">{{ no }}</span>
    <span class="head__name">{{ name }}</span>
    <span v-if="note" class="head__note">{{ note }}</span>
  </div>
</template>

<style scoped>
.head {
  display: flex;
  align-items: baseline;
  gap: 16px;
  padding-bottom: 14px;
  margin-bottom: 34px;
  border-bottom: 1px solid var(--f-rule-2);
}

.head__no {
  font-family: var(--f-num);
  font-size: 26px;
  line-height: 1;
  color: var(--f-accent);
}

.head__name {
  color: var(--f-ink-2);
  font-size: 13px;
  letter-spacing: 0.3em;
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
}
</style>
