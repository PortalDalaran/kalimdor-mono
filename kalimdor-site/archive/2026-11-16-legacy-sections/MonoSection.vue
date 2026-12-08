<script setup lang="ts">
import { MONO } from '../content'
import PartHeader from './PartHeader.vue'
</script>

<template>
  <section id="mono" class="band band--mist">
    <div class="wrap">
      <PartHeader
        :n="MONO.part"
        :kicker="MONO.kicker"
        :title="MONO.title"
        :lead="MONO.lead"
      />
      <div class="prose">
        <p v-for="(paragraph, index) in MONO.paragraphs" :key="index">{{ paragraph }}</p>
      </div>
      <p class="sub">仓库组成</p>
      <ul class="grid-3">
        <li v-for="item in MONO.repo" :key="item.name" class="card cell repo">
          <code>{{ item.name }}</code>
          <p>{{ item.body }}</p>
        </li>
      </ul>
      <p class="sub">本地端口</p>
      <ul class="ports">
        <li v-for="item in MONO.ports" :key="item.name">
          <span>{{ item.name }}</span>
          <code>{{ item.port }}</code>
        </li>
      </ul>
    </div>
  </section>
</template>

<style scoped>
.prose {
  max-width: 44em;
  margin-bottom: 8px;
}

.prose p {
  margin: 0 0 14px;
  color: var(--km-text-2);
  font-size: 15px;
  line-height: 1.85;
}

.sub {
  margin: 28px 0 12px;
  color: var(--km-text);
  font-family: var(--km-display);
  font-size: 20px;
  font-weight: 700;
}

.repo code {
  display: block;
  margin-bottom: 8px;
  color: var(--km-primary-dk);
  font-size: 13px;
  font-weight: 600;
}

.ports {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 0;
  margin: 0;
  list-style: none;
}

.ports li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  background: var(--km-surface);
  border: 1px solid var(--km-divider);
  border-radius: var(--km-radius);
  font-size: 13px;
  color: var(--km-text-2);
}

.ports code {
  color: var(--km-primary-dk);
  font-weight: 700;
}
</style>
