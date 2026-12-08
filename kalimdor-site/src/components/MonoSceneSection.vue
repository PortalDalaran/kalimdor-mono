<!-- 脚手架页第 2 屏：三类使用场景 —— 起项目、代码可控、接 AI，三张卡一行 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import MonoHead from './MonoHead.vue'

type SceneItem = {
  title: string
  pain: string
  fix: string
  gain?: string
  tags: readonly string[]
}

const { SCENES, CHROME } = useCopy()
const items = SCENES.items as readonly SceneItem[]
const pad = (n: number) => String(n).padStart(2, '0')
</script>

<template>
  <section id="scene" class="sec">
    <div class="wrap">
      <MonoHead :name="CHROME.sceneName" :note="CHROME.sceneNote" />

      <p class="lead">{{ SCENES.lead }}</p>

      <div class="cards">
        <article v-for="(item, i) in items" :key="item.title" class="card">
          <div class="card__top">
            <span class="card__no">{{ pad(i + 1) }}</span>
            <span class="card__tags">
              <span v-for="tag in item.tags" :key="tag">{{ tag }}</span>
            </span>
          </div>

          <h3 class="card__title">{{ item.title }}</h3>

          <p class="card__pain">
            <span class="card__mark">{{ CHROME.scenePain }}</span
            >{{ item.pain }}
          </p>
          <p class="card__fix">
            <span class="card__mark card__mark--fix">{{ CHROME.sceneFix }}</span
            >{{ item.fix }}
          </p>
          <p v-if="item.gain" class="card__gain">
            <span class="card__mark card__mark--gain">{{ CHROME.sceneGain }}</span
            >{{ item.gain }}
          </p>
        </article>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 128px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

/* 引导句通栏：不限宽，按容器宽度自然换行 */
.lead {
  max-width: none;
  margin: -16px 0 40px;
  color: var(--m-ink-2);
  font-size: 14.5px;
  line-height: 1.85;
}

.cards {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

/* 卡片：白面细框，顶部 2px 墨线表示「一类处境」；悬停时换成赭石 */
.card {
  display: flex;
  flex-direction: column;
  min-width: 0;
  padding: 20px 22px 18px;
  background: var(--m-surface);
  border: 1px solid var(--m-line-2);
  border-top: 2px solid var(--m-ink);
  transition: border-color 0.18s ease;
}

.card:hover {
  border-top-color: var(--m-accent);
}

.card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.card__no {
  color: var(--m-accent);
  font-family: var(--m-mono);
  font-size: 10.5px;
  letter-spacing: 0.12em;
}

.card__tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 2px 8px;
  color: var(--m-ink-3);
  font-family: var(--m-mono);
  font-size: 9.5px;
  letter-spacing: 0.02em;
}

.card__tags span::before {
  content: '/';
  margin-right: 1px;
  color: var(--m-line-2);
}

.card__title {
  margin: 12px 0 14px;
  color: var(--m-ink);
  font-size: 17px;
  font-weight: 700;
  line-height: 1.45;
  letter-spacing: 0.005em;
}

.card__pain,
.card__fix,
.card__gain {
  margin: 0 0 10px;
  font-size: 13px;
  line-height: 1.75;
}

.card__pain {
  color: var(--m-ink-3);
}

.card__fix {
  color: var(--m-ink-2);
}

.card__gain {
  margin-bottom: 0;
  color: var(--m-ink-2);
}

/* 行内引导词：等宽小字，解法与收益用赭石点一下 */
.card__mark {
  display: inline-block;
  min-width: 2.4em;
  margin-right: 8px;
  color: var(--m-ink-3);
  font-family: var(--m-mono);
  font-size: 9.5px;
  letter-spacing: 0.08em;
  vertical-align: 1px;
}

.card__mark--fix {
  color: var(--m-accent);
}

.card__mark--gain {
  color: var(--m-accent);
}

@media (max-width: 1020px) {
  .cards {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 84px;
  }

  .lead {
    margin: -8px 0 26px;
    font-size: 14px;
  }

  .cards {
    grid-template-columns: minmax(0, 1fr);
    gap: 12px;
  }

  .card {
    padding: 18px 18px 16px;
  }
}
</style>
