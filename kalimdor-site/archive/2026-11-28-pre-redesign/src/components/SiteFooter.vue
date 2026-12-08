<script setup lang="ts">
import { FOOTER, LOGO_SRC } from '../content'
</script>

<template>
  <footer class="foot">
    <div class="wrap">
      <p class="foot__brand">
        <img class="foot__mark" :src="LOGO_SRC" width="26" height="26" alt="" />
        <span class="foot__word">Kalimdor</span>
      </p>
      <p class="foot__line">{{ FOOTER.line }}</p>
      <p class="foot__slogan">{{ FOOTER.slogan }}</p>
      <p>{{ FOOTER.note }}</p>
    </div>
  </footer>
</template>

<style scoped>
.foot {
  position: relative;
  margin-top: 48px;
  padding: 36px 0 48px;
  background: var(--km-footer-bg);
  /* 页脚永远是夜幕，所以在浅色主题下也必须用夜幕前景色，不能用 --km-hero-* */
  color: var(--km-night-text);
}

.foot::before {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  left: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent 0%, var(--km-accent) 50%, transparent 100%);
}

.foot__brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 0 8px;
}

.foot__word {
  color: var(--km-code-fg);
  font-family: var(--km-display);
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.foot__mark {
  width: 26px;
  height: 26px;
  border-radius: 0;
  flex: none;
}

p {
  margin: 0;
  max-width: 40em;
  font-size: 13px;
  line-height: 1.8;
}

.foot__line {
  color: var(--km-code-fg);
}

.foot__slogan {
  margin-bottom: 8px;
}

code {
  color: var(--km-code-fg);
}
</style>
