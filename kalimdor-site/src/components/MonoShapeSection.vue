<!-- 脚手架页第 4 屏：仓库目录树 + 入口/验收/规范侧栏 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import MonoHead from './MonoHead.vue'

const { SHAPE, CHROME } = useCopy()
</script>

<template>
  <section id="shape" class="sec">
    <div class="wrap">
      <MonoHead :name="CHROME.shapeName" :note="CHROME.shapeNote" />

      <div class="shape">
        <div class="tree">
          <p class="tree__root">
            <span class="tree__glyph" aria-hidden="true">└─</span>{{ SHAPE.root }}/
          </p>
          <div v-for="dir in SHAPE.dirs" :key="dir.name" class="tree__row">
            <span class="tree__glyph" aria-hidden="true">├─</span>
            <span class="tree__name">{{ dir.name }}</span>
            <span class="tree__body">{{ dir.body }}</span>
          </div>
        </div>

        <aside class="exit">
          <div v-for="row in SHAPE.exit" :key="row.k" class="exit__row">
            <span class="exit__k">{{ row.k }}</span>
            <span class="exit__v">{{ row.v }}</span>
          </div>
        </aside>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 128px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.shape {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 280px);
  gap: 48px;
  padding: 8px 0 0;
}

.tree {
  border: 1px solid var(--m-line-2);
  background: var(--m-surface);
  padding: 20px 24px;
  font-family: var(--m-mono);
  font-size: 13px;
  line-height: 2.1;
}

.tree__root {
  margin: 0 0 4px;
  color: var(--m-ink);
  font-weight: 700;
}

.tree__row {
  display: grid;
  grid-template-columns: 28px minmax(0, 180px) minmax(0, 1fr);
  gap: 4px;
  min-width: 0;
}

.tree__glyph {
  color: var(--m-ink-3);
}

.tree__name {
  color: var(--m-ink);
  white-space: nowrap;
}

.tree__body {
  color: var(--m-ink-3);
  font-family: var(--m-sans);
  font-size: 12px;
  line-height: 2.1;
}

.exit {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding-top: 6px;
}

.exit__row {
  display: grid;
  grid-template-columns: 64px minmax(0, 1fr);
  gap: 12px;
  padding-top: 14px;
  border-top: 1px solid var(--m-line);
}

.exit__k {
  color: var(--m-ink-3);
  font-family: var(--m-mono);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.exit__v {
  color: var(--m-ink-2);
  font-family: var(--m-mono);
  font-size: 12.5px;
  line-height: 1.8;
  white-space: pre-line;
}

@media (max-width: 1020px) {
  .shape {
    grid-template-columns: minmax(0, 1fr);
    gap: 28px;
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 84px;
  }

  .tree {
    padding: 16px 18px;
    font-size: 12px;
  }

  .tree__row {
    grid-template-columns: 24px minmax(0, 1fr);
  }

  .tree__body {
    grid-column: 2;
    line-height: 1.7;
    padding-bottom: 6px;
  }
}
</style>
