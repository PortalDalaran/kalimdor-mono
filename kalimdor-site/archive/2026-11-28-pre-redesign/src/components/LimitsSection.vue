<!-- 第 5 屏：图注 —— 边界、来源与下一步 -->
<script setup lang="ts">
import SectionHead from './SectionHead.vue'

defineProps<{
  title: string
  limits: readonly { title: string; body: string }[]
  next: readonly { label: string; body: string; href: string }[]
  license: {
    label: string
    origin: string
    items: readonly { name: string; body: string; href: string }[]
    note: string
  }
}>()
</script>

<template>
  <section id="limits" class="sec">
    <div class="wrap">
      <SectionHead no="05" name="图注" :note="title" />

      <div class="notes">
        <div v-for="item in limits" :key="item.title" class="notes__row">
          <span class="notes__k">{{ item.title }}</span>
          <span class="notes__v">{{ item.body }}</span>
        </div>
      </div>

      <div class="lic">
        <p class="lic__label">{{ license.label }}</p>
        <p class="lic__origin">{{ license.origin }}</p>
        <ul class="lic__list">
          <li v-for="item in license.items" :key="item.name">
            <a v-if="item.href" class="lic__name" :href="item.href" target="_blank" rel="noopener">
              {{ item.name }}
            </a>
            <span v-else class="lic__name">{{ item.name }}</span>
            <span class="lic__body">{{ item.body }}</span>
          </li>
        </ul>
        <p class="lic__note">{{ license.note }}</p>
      </div>

      <div class="next">
        <p class="next__label">下一步</p>
        <ul class="next__list">
          <li v-for="item in next" :key="item.label">
            <a v-if="item.href" class="next__link" :href="item.href">{{ item.label }}</a>
            <span v-else class="next__link next__link--off">{{ item.label }}</span>
            <span class="next__body">{{ item.body }}</span>
          </li>
        </ul>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.notes {
  border-top: 1px solid var(--f-rule-2);
}

.notes__row {
  display: grid;
  grid-template-columns: 11em minmax(0, 1fr);
  gap: 16px;
  align-items: baseline;
  padding: 15px 0;
  border-bottom: 1px solid var(--f-rule);
}

.notes__k {
  color: var(--f-ink);
  font-size: 14px;
  font-weight: 700;
}

.notes__v {
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.8;
}

.lic,
.next {
  margin-top: 44px;
  padding-top: 20px;
  border-top: 1px solid var(--f-rule-2);
}

.lic__label,
.next__label {
  margin: 0 0 12px;
  color: var(--f-accent);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.16em;
}

.lic__origin {
  margin: 0 0 12px;
  color: var(--f-ink);
  font-size: 13.5px;
  line-height: 1.85;
}

.lic__list,
.next__list {
  display: grid;
  gap: 10px;
  padding: 0;
  margin: 0;
  list-style: none;
}

.lic__list li,
.next__list li {
  display: grid;
  grid-template-columns: 16em minmax(0, 1fr);
  gap: 14px;
  align-items: baseline;
}

.lic__name,
.next__link {
  justify-self: start;
  padding-bottom: 1px;
  border-bottom: 1px solid var(--f-accent);
  color: var(--f-ink);
  font-size: 13.5px;
  font-weight: 700;
}

.next__link--off {
  border-bottom: 0;
  color: var(--f-ink-3);
}

.lic__body,
.next__body {
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.8;
}

.lic__note {
  margin: 14px 0 0;
  color: var(--f-ink-3);
  font-size: 12.5px;
  line-height: 1.8;
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .notes__row,
  .lic__list li,
  .next__list li {
    grid-template-columns: minmax(0, 1fr);
    gap: 2px;
  }

  .next__list li {
    gap: 4px;
  }
}
</style>
