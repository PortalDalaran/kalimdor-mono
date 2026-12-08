<script setup lang="ts">
import { IDEA } from '../content'
</script>

<template>
  <section id="idea" class="band">
    <div class="wrap">
      <h2 class="display">{{ IDEA.title }}</h2>
      <p class="lede">{{ IDEA.lead }}</p>
      <ol class="ideas">
        <li v-for="(item, index) in IDEA.points" :key="item.title" class="card cell">
          <span class="n mono">0{{ index + 1 }}</span>
          <h3>{{ item.title }}</h3>
          <p>{{ item.body }}</p>
        </li>
      </ol>
    </div>
  </section>
</template>

<style scoped>
.ideas {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  padding: 0;
  margin: 0;
  list-style: none;
}

.n {
  display: block;
  margin-bottom: 10px;
  color: var(--km-accent-dk);
  font-size: 12px;
  font-weight: 700;
}

@media (max-width: 980px) {
  .ideas {
    grid-template-columns: 1fr;
  }
}
</style>
