<script setup lang="ts">
import { FRAMEWORK_INTRO, LOGO_SRC } from '../content'
import SectionHead from './SectionHead.vue'
</script>

<template>
  <section id="intro" class="sec">
    <div class="wrap">
      <SectionHead no="01" name="定位" note="REF. KALIMDOR · 总图" />

      <div class="hero">
        <div class="hero__text">
          <div class="hero__id">
            <img class="hero__logo" :src="LOGO_SRC" width="18" height="18" alt="" />
            <span class="hero__brand">{{ FRAMEWORK_INTRO.brand }}</span>
          </div>
          <p class="eyebrow">{{ FRAMEWORK_INTRO.eyebrow }}</p>
          <h1>
            <span>{{ FRAMEWORK_INTRO.tagLines[0] }}</span><br />
            <span class="hero__strong">{{ FRAMEWORK_INTRO.tagLines[1] }}</span>
          </h1>
          <p class="lead">
            {{ FRAMEWORK_INTRO.lead }}
            <strong>{{ FRAMEWORK_INTRO.leadStrong }}</strong>
          </p>
        </div>

        <div class="spec">
          <div class="spec__cap">
            <span>{{ FRAMEWORK_INTRO.spec.caption }}</span>
            <span>{{ FRAMEWORK_INTRO.spec.date }}</span>
          </div>
          <div v-for="row in FRAMEWORK_INTRO.spec.rows" :key="row.k" class="spec__row">
            <span class="spec__k">{{ row.k }}</span>
            <span class="spec__v">
              {{ row.v }}
              <small>{{ row.note }}</small>
            </span>
          </div>
          <div class="spec__tech">
            <span v-for="item in FRAMEWORK_INTRO.spec.tech" :key="item">{{ item }}</span>
          </div>
          <p class="spec__foot">{{ FRAMEWORK_INTRO.spec.foot }}</p>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 64px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.hero {
  display: grid;
  grid-template-columns: minmax(0, 7fr) minmax(0, 4fr);
  gap: 56px;
  align-items: start;
}

.hero__id {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 26px;
}

.hero__logo {
  width: 18px;
  height: 18px;
  border-radius: 0;
}

.hero__brand {
  color: var(--f-ink-2);
  font-family: var(--f-num);
  font-size: 13px;
  letter-spacing: 0.28em;
  text-transform: uppercase;
}

.eyebrow {
  margin: 0 0 20px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.18em;
}

h1 {
  margin: 0 0 28px;
  color: var(--f-ink);
  font-size: clamp(34px, 4.4vw, 58px);
  font-weight: 700;
  line-height: 1.18;
  letter-spacing: -0.02em;
}

.hero__strong {
  display: inline-block;
  padding-bottom: 6px;
  border-bottom: 2px solid var(--f-accent);
}

.lead {
  max-width: 24em;
  margin: 0;
  color: var(--f-ink-2);
  font-size: 16px;
  line-height: 1.95;
}

.lead strong {
  display: block;
  margin-top: 2px;
  color: var(--f-ink);
  font-weight: 700;
}

.spec {
  border-top: 1px solid var(--f-rule-2);
}

.spec__cap {
  display: flex;
  justify-content: space-between;
  padding: 8px 0 10px;
  border-bottom: 1px solid var(--f-rule);
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.16em;
}

.spec__row {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  gap: 20px;
  align-items: baseline;
  padding: 13px 0;
  border-bottom: 1px solid var(--f-rule);
}

.spec__k {
  color: var(--f-ink-2);
  font-size: 13px;
}

.spec__v {
  color: var(--f-ink);
  font-size: 13.5px;
  text-align: right;
  line-height: 1.65;
}

.spec__v small {
  display: block;
  margin-top: 2px;
  color: var(--f-ink-4);
  font-size: 11.5px;
}

.spec__tech {
  display: flex;
  flex-wrap: wrap;
  gap: 0 14px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--f-rule);
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11.5px;
  letter-spacing: 0.06em;
}

.spec__tech span {
  position: relative;
}

.spec__tech span + span::before {
  content: '·';
  position: absolute;
  left: -9px;
  color: var(--f-rule-2);
}

.spec__foot {
  margin: 10px 0 0;
  color: var(--f-ink-4);
  font-size: 12px;
  line-height: 1.7;
}

@media (max-width: 980px) {
  .hero {
    grid-template-columns: minmax(0, 1fr);
    gap: 40px;
  }

  .spec {
    max-width: 520px;
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 44px;
  }

  h1 {
    font-size: 28px;
    line-height: 1.32;
  }

  .hero__brand {
    font-size: 12px;
  }


  .spec__tech {
    gap: 0 14px;
  }

  .spec__tech span + span::before {
    content: none;
  }
}
</style>
