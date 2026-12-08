<!-- 脚手架页首屏：定位 AI 开发脚手架，一句主张，底下三个关键词条 -->
<script setup lang="ts">
import { useCopy } from '../i18n'

type Fact = { k: string; tag?: string; v: string }
const { MONO_INTRO } = useCopy()
const facts = MONO_INTRO.points as readonly Fact[]
</script>

<template>
  <section id="intro" class="hero">
    <div class="wrap">
      <div class="hero__main">
        <p v-if="MONO_INTRO.brand" class="hero__brand">
          <span>{{ MONO_INTRO.brand }}</span>
          <span v-if="MONO_INTRO.tag" class="hero__tag">{{ MONO_INTRO.tag }}</span>
        </p>

        <h1 class="hero__claim">
          <span v-for="line in MONO_INTRO.claim" :key="line">{{ line }}</span>
        </h1>
      </div>

      <p v-if="MONO_INTRO.lede" class="hero__lede">{{ MONO_INTRO.lede }}</p>

      <ul class="facts">
        <li v-for="(point, i) in facts" :key="point.k" class="facts__item">
          <span class="facts__no">0{{ i + 1 }}</span>
          <p class="facts__k">
            {{ point.k }}
            <span v-if="point.tag" class="facts__tag">{{ point.tag }}</span>
          </p>
          <p class="facts__v">{{ point.v }}</p>
        </li>
      </ul>
    </div>
  </section>
</template>

<style scoped>
.hero {
  padding: 72px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
  background-image: radial-gradient(var(--m-dot) 1px, transparent 1px);
  background-size: 24px 24px;
  background-position: 0 0;
}

.hero__main {
  max-width: 760px;
  min-width: 0;
  padding-top: 6px;
}

.hero__brand {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 12px;
  margin: 0 0 10px;
  color: var(--m-ink-2);
  font-family: var(--m-mono);
  font-size: 13px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.hero__tag {
  padding: 3px 10px;
  border: 1px solid var(--m-accent);
  color: var(--m-accent);
  font-family: var(--m-sans);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.04em;
  text-transform: none;
}

.hero__claim {
  margin: 0;
  color: var(--m-ink);
  font-family: var(--m-sans);
  font-size: clamp(38px, 4.6vw, 60px);
  font-weight: 800;
  line-height: 1.18;
  letter-spacing: -0.01em;
}

.hero__claim span {
  display: block;
}

.hero__lede {
  max-width: none;
  margin: 26px 0 0;
  color: var(--m-ink-3);
  font-size: 15px;
  line-height: 1.9;
}

/* 三个关键词：通栏一排，竖线分格，不排成第二张表 */
.facts {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  padding: 0;
  margin: 64px 0 0;
  list-style: none;
  border-top: 1px solid var(--m-line-2);
}

.facts__item {
  min-width: 0;
  padding: 20px 24px 22px;
  border-left: 1px solid var(--m-line);
  display: flex;
  flex-direction: column;
}

.facts__item:first-child {
  padding-left: 0;
  border-left: 0;
}

.facts__no {
  display: block;
  margin-bottom: 8px;
  color: var(--m-accent);
  font-family: var(--m-mono);
  font-size: 10px;
  letter-spacing: 0.14em;
}

.facts__k {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin: 0 0 6px;
  color: var(--m-ink);
  font-size: 15px;
  font-weight: 700;
}

.facts__tag {
  padding: 1px 7px;
  border: 1px solid var(--m-line-2);
  color: var(--m-ink-3);
  font-family: var(--m-mono);
  font-size: 9.5px;
  font-weight: 400;
  letter-spacing: 0.08em;
}

.facts__v {
  margin: 0;
  color: var(--m-ink-2);
  font-size: 12.5px;
  line-height: 1.75;
}

@media (max-width: 1020px) {
  .facts {
    grid-template-columns: minmax(0, 1fr);
    margin-top: 48px;
  }

  .facts__item {
    padding: 16px 0 18px;
    border-left: 0;
    border-top: 1px solid var(--m-line);
  }

  .facts__item:first-child {
    border-top: 0;
  }
}

@media (max-width: 720px) {
  .hero {
    padding-top: 40px;
    background-size: 20px 20px;
  }

  .hero__brand {
    gap: 8px;
  }

  .hero__claim {
    font-size: 32px;
    line-height: 1.22;
  }

  .hero__lede {
    margin-top: 20px;
    font-size: 14.5px;
    line-height: 1.85;
  }

  .facts {
    margin-top: 36px;
  }
}
</style>
