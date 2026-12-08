<!-- 脚手架页第 2 屏：六类场景，按「日常开发 / 交付形态」两组，每张卡先写痛点再给解法 -->
<script setup lang="ts">
import { SCENES } from '../content'
</script>

<template>
  <section id="scene" class="band band--mist">
    <div class="wrap">
      <p class="kicker">SCENES</p>
      <h2 class="display">{{ SCENES.title }}</h2>
      <p class="lede">{{ SCENES.lead }}</p>
      <div v-for="group in SCENES.groups" :key="group.name" class="scene">
        <p class="scene__name mono">{{ group.name }}</p>
        <ul class="grid-3">
          <li v-for="item in group.items" :key="item.title" class="card cell scene__card">
            <h3>{{ item.title }}</h3>
            <p class="scene__pain">{{ item.pain }}</p>
            <p class="scene__fix">{{ item.fix }}</p>
            <ul class="scene__tags">
              <li v-for="tag in item.tags" :key="tag">{{ tag }}</li>
            </ul>
          </li>
        </ul>
      </div>
    </div>
  </section>
</template>

<style scoped>
.scene {
  margin-bottom: 26px;
}

.scene__name {
  margin: 0 0 10px;
  color: var(--km-accent-dk);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.scene__card {
  display: flex;
  flex-direction: column;
}

.scene__pain {
  color: var(--km-text-3);
  font-size: 13px;
  line-height: 1.75;
}

.scene__pain::before {
  content: '痛点 ';
  color: var(--km-danger);
  font-family: var(--km-mono);
  font-size: 11px;
  letter-spacing: 0.06em;
}

.scene__fix {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed var(--km-divider);
  color: var(--km-text);
  font-size: 13.5px;
  line-height: 1.8;
}

.scene__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 0;
  margin: 12px 0 0;
  list-style: none;
}

.scene__tags li {
  padding: 2px 8px;
  border: 1px solid var(--km-divider);
  border-radius: 999px;
  background: var(--km-primary-lt);
  color: var(--km-primary-dk);
  font-family: var(--km-mono);
  font-size: 11px;
}

@media (max-width: 800px) {
  .grid-3 {
    grid-template-columns: 1fr;
  }
}
</style>
