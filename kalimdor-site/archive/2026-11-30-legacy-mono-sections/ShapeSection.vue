<!-- 脚手架页第 4 屏：仓库六个目录与端口 -->
<script setup lang="ts">
import { SHAPE } from '../content'
</script>

<template>
  <section id="shape" class="band band--mist">
    <div class="wrap">
      <p class="kicker">LAYOUT</p>
      <h2 class="display">{{ SHAPE.title }}</h2>
      <p class="lede">{{ SHAPE.lead }}</p>
      <ul class="grid-3 shape">
        <li v-for="dir in SHAPE.dirs" :key="dir.name" class="card cell">
          <h3 class="mono">{{ dir.name }}</h3>
          <p>{{ dir.body }}</p>
        </li>
      </ul>
      <p class="shape__ports mono">{{ SHAPE.ports }}</p>
    </div>
  </section>
</template>

<style scoped>
.shape h3 {
  color: var(--km-primary-dk);
  font-size: 14px;
}

.shape__ports {
  margin: 18px 0 0;
  color: var(--km-text-3);
  font-size: 12px;
  letter-spacing: 0.04em;
}

@media (max-width: 800px) {
  .grid-3 {
    grid-template-columns: 1fr;
  }
}
</style>
