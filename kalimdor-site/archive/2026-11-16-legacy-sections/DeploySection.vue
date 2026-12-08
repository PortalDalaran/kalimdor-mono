<script setup lang="ts">
import { DEPLOY } from '../content'
</script>

<template>
  <section id="deploy" class="band band--mist">
    <div class="wrap">
      <h2 class="display">{{ DEPLOY.title }}</h2>
      <p class="lede">{{ DEPLOY.lead }}</p>
      <ol class="steps">
        <li v-for="(item, index) in DEPLOY.steps" :key="item.title">
          <span class="n mono">0{{ index + 1 }}</span>
          <div>
            <h3>{{ item.title }}</h3>
            <p>{{ item.body }}</p>
          </div>
        </li>
      </ol>
    </div>
  </section>
</template>

<style scoped>
.steps {
  display: grid;
  gap: 0;
  padding: 0;
  margin: 0;
  list-style: none;
}

.steps li {
  display: grid;
  grid-template-columns: 52px minmax(0, 1fr);
  gap: 8px;
  padding: 16px 0;
  border-top: 1px solid var(--km-divider);
}

.n {
  color: var(--km-accent-dk);
  font-size: 18px;
  font-weight: 700;
  line-height: 1.3;
}

h3 {
  margin: 0 0 4px;
  font-size: 16px;
}

p {
  margin: 0;
  color: var(--km-text-2);
  font-size: 14px;
  line-height: 1.7;
}
</style>
