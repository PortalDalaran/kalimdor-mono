<script setup lang="ts">
import { LOGO_SRC } from '../content'
import CodeBlock from './CodeBlock.vue'
import HeroCapabilities from './HeroCapabilities.vue'

defineProps<{
  kicker: string
  brand: string
  tag: string
  lead: string
  points?: readonly { title: string; body: string }[]
  groups?: readonly {
    title: string
    items: readonly { name: string; desc: string }[]
  }[]
  snippet?: { title: string; lines: readonly string[]; note: string }
  visual?: { src: string; alt: string }
  actions?: readonly { href: string; label: string; ghost: boolean }[]
}>()
</script>

<template>
  <section id="orient" class="hero">
    <div v-if="!visual" class="hero__sky" aria-hidden="true">
      <svg class="hero__field" viewBox="0 0 640 520" preserveAspectRatio="xMaxYMin meet">
        <circle cx="470" cy="78" r="72" fill="var(--km-star-glow)" />
        <circle cx="560" cy="210" r="36" fill="var(--km-star-glow)" />
        <path
          d="M392 96 L468 64 L548 118 L610 86 L588 168"
          fill="none"
          stroke="var(--km-accent)"
          stroke-width="0.8"
          opacity="0.55"
        />
        <circle cx="392" cy="96" r="2.2" fill="var(--km-star)" />
        <circle cx="468" cy="64" r="3.2" fill="var(--km-accent)" />
        <circle cx="548" cy="118" r="2.4" fill="var(--km-star)" />
        <circle cx="610" cy="86" r="1.6" fill="var(--km-star-dim)" />
        <circle cx="588" cy="168" r="2.8" fill="var(--km-accent)" />
        <path d="M430 186 L498 214 L546 176" fill="none" stroke="var(--km-star-dim)" stroke-width="0.7" />
        <circle cx="430" cy="186" r="1.8" fill="var(--km-star-dim)" />
        <circle cx="498" cy="214" r="2.6" fill="var(--km-star)" />
        <circle cx="546" cy="176" r="1.5" fill="var(--km-accent)" />
        <g fill="var(--km-star)" transform="translate(520 40)">
          <path d="M0-7 L1.1-1.1 L7 0 L1.1 1.1 L0 7 L-1.1 1.1 L-7 0 L-1.1-1.1 Z" />
        </g>
        <g fill="var(--km-accent)" transform="translate(600 250)">
          <path d="M0-5.5 L0.9-0.9 L5.5 0 L0.9 0.9 L0 5.5 L-0.9 0.9 L-5.5 0 L-0.9-0.9 Z" />
        </g>
        <circle cx="360" cy="40" r="1.2" fill="var(--km-star-dim)" />
        <circle cx="410" cy="150" r="1.1" fill="var(--km-star-dim)" />
        <circle cx="620" cy="40" r="1.3" fill="var(--km-star)" />
        <circle cx="330" cy="240" r="1.2" fill="var(--km-star-dim)" />
        <circle cx="580" cy="300" r="1.4" fill="var(--km-star-dim)" />
        <circle cx="450" cy="280" r="1" fill="var(--km-accent)" />
        <circle cx="640" cy="150" r="1.2" fill="var(--km-star)" />
      </svg>
    </div>
    <div class="wrap hero__inner">
      <div class="hero__text">
        <div class="hero__id">
          <img class="hero__logo" :src="LOGO_SRC" width="30" height="30" alt="" />
          <span class="hero__brand">{{ brand }}</span>
        </div>
        <p v-if="kicker" class="kicker">{{ kicker }}</p>
        <h1>
          <span class="hero__tag">{{ tag }}</span>
        </h1>
        <p class="hero__lead">{{ lead }}</p>
        <ul v-if="points" class="hero__points">
          <li v-for="point in points" :key="point.title">
            <p class="hero__point-title">{{ point.title }}</p>
            <p class="hero__point-body">{{ point.body }}</p>
          </li>
        </ul>
        <div v-if="actions && actions.length" class="hero__cta">
          <a
            v-for="action in actions"
            :key="action.href"
            class="btn"
            :class="action.ghost ? 'btn--ghost' : 'btn--solid'"
            :href="action.href"
          >
            {{ action.label }}
          </a>
        </div>
      </div>
      <div class="hero__code">
        <CodeBlock v-if="snippet" :title="snippet.title" :lines="snippet.lines" :note="snippet.note" />
        <figure v-else-if="visual" class="hero__visual">
          <img :src="visual.src" :alt="visual.alt" />
        </figure>
      </div>
      <HeroCapabilities v-if="groups" class="hero__caps" :groups="groups" />
    </div>
  </section>
</template>

<style scoped>
.hero {
  position: relative;
  overflow: hidden;
  padding: 24px 0 36px;
  background: var(--km-hero-bg);
  color: var(--km-hero-fg);
  scroll-margin-top: var(--header-h);
}

.hero::after {
  content: '';
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 1;
  height: 1px;
  pointer-events: none;
  background: linear-gradient(90deg, transparent 0%, var(--km-accent) 50%, transparent 100%);
}

.hero__sky {
  position: absolute;
  top: 12px;
  right: 0;
  width: min(420px, 36%);
  height: calc(100% - 24px);
  pointer-events: none;
  opacity: 0.9;
}

.hero__field {
  width: 100%;
  height: 100%;
}

.hero__inner {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 460px);
  column-gap: 48px;
  row-gap: 32px;
  align-items: center;
}

.hero__id {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.hero__logo {
  width: 30px;
  height: 30px;
  border-radius: var(--km-radius);
}

.kicker {
  color: var(--km-hero-muted);
}

h1 {
  margin: 0 0 12px;
}

.hero__brand {
  font-family: var(--km-display);
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.16em;
  color: var(--km-hero-fg);
}

.hero__tag {
  display: block;
  font-family: var(--km-display);
  font-size: 31px;
  font-weight: 700;
  line-height: 1.3;
  letter-spacing: 0.02em;
}

.hero__lead {
  max-width: 34em;
  margin: 0;
  color: var(--km-hero-muted);
  font-size: 16px;
  line-height: 1.7;
  white-space: pre-line;
}

.hero__points {
  display: grid;
  gap: 10px;
  padding: 0;
  margin: 0 0 28px;
  list-style: none;
}

.hero__points li {
  display: grid;
  grid-template-columns: 8.5em minmax(0, 1fr);
  gap: 12px;
  align-items: baseline;
  padding-top: 10px;
  border-top: 1px solid var(--km-hero-line);
}

.hero__point-title {
  margin: 0;
  color: var(--km-hero-fg);
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 0.02em;
}

.hero__point-body {
  margin: 0;
  color: var(--km-hero-muted);
  font-size: 13px;
  line-height: 1.7;
}

.hero__cta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.hero__caps {
  grid-column: 1 / -1;
}

.btn--ghost {
  background: transparent;
  border-color: var(--km-hero-line);
  color: var(--km-hero-fg);
}

.hero__code {
  position: relative;
}

.hero__visual {
  position: relative;
  margin: 0;
}

.hero__visual::before {
  content: '';
  position: absolute;
  inset: -8% -4% -12%;
  background: radial-gradient(60% 55% at 55% 62%, var(--km-star-glow) 0%, transparent 72%);
  pointer-events: none;
}

.hero__visual img {
  position: relative;
  display: block;
  width: 100%;
  height: auto;
  opacity: 0.92;
}

@media (max-width: 1120px) {
  .hero__inner {
    grid-template-columns: minmax(0, 1fr) minmax(0, 360px);
  }

  .hero__tag {
    font-size: 27px;
  }
}

@media (max-width: 620px) {
  .hero__tag {
    font-size: 21px;
  }
}

@media (max-width: 980px) {
  .hero__inner {
    grid-template-columns: minmax(0, 1fr);
    gap: 28px;
  }

  .hero__sky {
    width: 44%;
    opacity: 0.6;
  }
}

@media (max-width: 720px) {
  .hero {
    padding: 44px 0 52px;
  }

  .hero__points li {
    grid-template-columns: minmax(0, 1fr);
    gap: 2px;
  }
}
</style>

