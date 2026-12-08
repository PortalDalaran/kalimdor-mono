<!-- 脚手架页第 2 屏：六类场景，日常开发与交付形态各三条，先写处境再给解法 -->
<script setup lang="ts">
import { SCENES } from '../content'
import SectionHead from './SectionHead.vue'

type SceneItem = {
  title: string
  pain: string
  fix: string
  tags: readonly string[]
}

type SceneGroup = { name: string; items: readonly SceneItem[] }

const groups = SCENES.groups as unknown as SceneGroup[]
</script>

<template>
  <section id="scene" class="sec">
    <div class="wrap">
      <SectionHead no="02" name="场景" note="六类处境 · 三日常三交付" />

      <p class="cap">表 2-1　六类使用场景，先写处境，再给解法</p>

      <div v-for="group in groups" :key="group.name" class="grp">
        <div class="grp__head">
          <h3 class="grp__name">{{ group.name }}</h3>
          <span class="grp__count">{{ group.items.length }} 类</span>
        </div>

        <div class="grp__rows">
          <div v-for="item in group.items" :key="item.title" class="row">
            <p class="row__k">{{ item.title }}</p>
            <p class="row__pain"><span class="row__mark">处境</span>{{ item.pain }}</p>
            <p class="row__fix"><span class="row__mark">解法</span>{{ item.fix }}</p>
            <p class="row__tags">
              <span v-for="tag in item.tags" :key="tag">{{ tag }}</span>
            </p>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.cap {
  margin: 0 0 26px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.06em;
}

.grp + .grp {
  margin-top: 30px;
  padding-top: 28px;
  border-top: 1px solid var(--f-rule);
}

.grp__head {
  display: flex;
  align-items: baseline;
  gap: 14px;
}

.grp__name {
  margin: 0;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: 20px;
  font-weight: 500;
  line-height: 1.4;
  letter-spacing: 0.04em;
}

.grp__count {
  margin-left: auto;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.1em;
}

.grp__rows {
  margin-top: 22px;
  border-top: 1px solid var(--f-rule);
}

.row {
  display: grid;
  grid-template-columns: 11.5em minmax(0, 1fr) minmax(0, 1.12fr) 7.5em;
  gap: 22px;
  align-items: baseline;
  padding: 15px 0;
  border-bottom: 1px solid var(--f-rule);
}

.row:last-child {
  border-bottom: 0;
}

.row__k {
  margin: 0;
  color: var(--f-ink);
  font-size: 14.5px;
  font-weight: 700;
  line-height: 1.65;
}

.row__pain,
.row__fix {
  margin: 0;
  font-size: 13.5px;
  line-height: 1.85;
}

.row__pain { color: var(--f-ink-3); }

.row__fix { color: var(--f-ink-2); }

/* 行内的两个引导词：等宽小字，比正文低一档 */
.row__mark {
  margin-right: 7px;
  color: var(--f-ink-4);
  font-family: var(--f-mono);
  font-size: 9.5px;
  letter-spacing: 0.1em;
  vertical-align: 1px;
}

.row__tags {
  margin: 0;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  line-height: 1.9;
  letter-spacing: 0.02em;
}

.row__tags span { display: block; }

@media (max-width: 1020px) {
  .row {
    grid-template-columns: 8.5em minmax(0, 1fr) minmax(0, 1fr);
    gap: 8px 20px;
  }

  .row__tags {
    grid-column: 2 / 4;
  }
}

@media (max-width: 720px) {
  .sec { padding-top: 64px; }

  .grp + .grp {
    margin-top: 40px;
    padding-top: 32px;
  }

  .grp__name { font-size: 22px; }

  .row {
    grid-template-columns: minmax(0, 1fr);
    gap: 5px;
  }

  .row__tags { grid-column: 1; }
}
</style>
