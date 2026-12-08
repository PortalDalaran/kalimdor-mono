<script setup lang="ts">
defineProps<{
  n: string
  kicker: string
  title: string
  lead: string
}>()
</script>

<template>
  <div class="part">
    <p class="part__kicker">
      <span class="part__n mono">{{ n }}</span>
      {{ kicker }}
    </p>
    <h2 class="display">{{ title }}</h2>
    <p class="lede">{{ lead }}</p>
  </div>
</template>

<style scoped>
.part {
  padding-top: 20px;
  margin-bottom: 28px;
  border-top: 2px solid var(--km-accent);
}

.part__kicker {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 12px;
  color: var(--km-accent-dk);
  font-family: var(--km-mono);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.14em;
}

.part__n {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border: 1px solid var(--km-accent);
  border-radius: 50%;
  color: var(--km-accent-dk);
  font-size: 13px;
  letter-spacing: 0;
}

.lede {
  margin-bottom: 0;
}
</style>
