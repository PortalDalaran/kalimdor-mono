<script setup lang="ts">
import { useCopy } from '../i18n'

const { FOOTER, LOGO_SRC, CHROME } = useCopy()
</script>

<template>
  <footer class="foot">
    <div class="wrap">
      <p class="foot__brand">
        <img class="foot__mark" :src="LOGO_SRC" width="26" height="26" alt="" />
        <span class="foot__word">Kalimdor</span>
      </p>
      <p class="foot__contact">
        {{ CHROME.contact }}
        <a :href="`mailto:${FOOTER.contact}`">{{ FOOTER.contact }}</a>
        <span class="foot__wechat">
          {{ CHROME.wechat }}
          <span class="foot__id">{{ FOOTER.wechat }}</span>
        </span>
      </p>
    </div>
  </footer>
</template>

<style scoped>
.foot {
  position: relative;
  margin-top: 48px;
  padding: 32px 0 40px;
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
  justify-content: center;
  gap: 10px;
  width: 100%;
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
  max-width: none;
  font-size: 13px;
  line-height: 1.8;
}

.foot__contact {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  justify-content: center;
  gap: 8px;
  width: 100%;
  color: var(--km-text-3);
  font-size: 12.5px;
}

.foot__wechat {
  display: inline-flex;
  align-items: baseline;
  gap: 8px;
}

.foot__wechat::before {
  content: '·';
}

.foot__id {
  color: var(--km-code-fg);
  font-family: ui-monospace, 'SFMono-Regular', consolas, 'Menlo', monospace;
  letter-spacing: 0.02em;
}

.foot__contact a {
  color: var(--km-code-fg);
  font-family: ui-monospace, 'SFMono-Regular', consolas, 'Menlo', monospace;
  letter-spacing: 0.02em;
  text-decoration: none;
  border-bottom: 1px solid transparent;
}

.foot__contact a:hover {
  border-bottom-color: currentColor;
}

code {
  color: var(--km-code-fg);
}
</style>
