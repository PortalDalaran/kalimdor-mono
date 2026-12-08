<script setup lang="ts">
import { FRAMEWORK } from '../content'
import PartHeader from './PartHeader.vue'
</script>

<template>
  <section id="framework" class="band">
    <div class="wrap">
      <PartHeader
        :n="FRAMEWORK.part"
        :kicker="FRAMEWORK.kicker"
        :title="FRAMEWORK.title"
        :lead="FRAMEWORK.lead"
      />
      <ul class="grid-2">
        <li v-for="item in FRAMEWORK.highlights" :key="item.n" class="card cell hl">
          <span class="hl__n mono">{{ item.n }}</span>
          <h3>{{ item.title }}</h3>
          <p>{{ item.body }}</p>
        </li>
      </ul>
    </div>
  </section>
</template>

<style scoped>
.hl {
  display: grid;
  grid-template-columns: 28px minmax(0, 1fr);
  column-gap: 10px;
  align-items: start;
}

.hl__n {
  grid-row: span 2;
  color: var(--km-accent-dk);
  font-size: 14px;
  font-weight: 700;
  line-height: 1.7;
}
</style>
