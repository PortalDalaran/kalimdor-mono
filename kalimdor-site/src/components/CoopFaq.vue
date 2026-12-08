<!-- 商务合作页第 5 屏：五条问答 + 联系块。收尾给三样准备材料，不摆表单 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import SectionHead from './SectionHead.vue'

const { COOP_CONTACT, COOP_FAQ, FOOTER, CHROME } = useCopy()
</script>

<template>
  <section id="faq" class="sec">
    <div class="wrap">
      <SectionHead :name="COOP_FAQ.name" :note="COOP_FAQ.note" />

      <div class="list">
        <details v-for="(item, i) in COOP_FAQ.items" :key="item.q" class="item">
          <summary class="item__q">
            <span class="item__no">{{ String(i + 1).padStart(2, '0') }}</span>
            {{ item.q }}
          </summary>
          <p class="item__a">{{ item.a }}</p>
        </details>
      </div>

      <div class="cta">
        <div class="cta__main">
          <h3 class="cta__title">{{ COOP_CONTACT.title }}</h3>
          <p class="cta__lede">{{ COOP_CONTACT.lede }}</p>
          <a class="cta__mail" :href="`mailto:${FOOTER.contact}`"
            >{{ CHROME.writeTo }} {{ FOOTER.contact }}</a
          >
          <p class="cta__note">{{ COOP_CONTACT.note }}</p>
        </div>

        <ul class="prep">
          <li v-for="item in COOP_CONTACT.items" :key="item" class="prep__item">{{ item }}</li>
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

.list {
  border-top: 1px solid var(--f-rule);
}

.item {
  border-bottom: 1px solid var(--f-rule);
}

.item__q {
  display: flex;
  align-items: baseline;
  gap: 16px;
  padding: 14px 0;
  color: var(--f-ink);
  font-size: 15.5px;
  font-weight: 700;
  line-height: 1.6;
  cursor: pointer;
  list-style: none;
}

.item__q::-webkit-details-marker {
  display: none;
}

/* 用赭石三角代替默认箭头，展开状态靠旋转 */
.item__q::after {
  content: '';
  width: 6px;
  height: 6px;
  margin-left: auto;
  border-right: 1px solid var(--f-ink-4);
  border-bottom: 1px solid var(--f-ink-4);
  transform: rotate(45deg) translateY(-2px);
  transition: transform 0.18s ease;
  flex: none;
}

.item[open] .item__q::after {
  transform: rotate(-135deg) translateY(-2px);
}

.item__no {
  color: var(--f-accent);
  font-family: var(--f-mono);
  font-size: 10.5px;
  font-weight: 400;
  letter-spacing: 0.12em;
}

.item__a {
  max-width: 46em;
  margin: 0;
  padding: 0 0 16px 30px;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.9;
}

/* 联系块：上沿两道线收口，左边写话，右边列三样准备材料 */
.cta {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 22em);
  gap: 28px 56px;
  margin-top: 48px;
  padding: 26px 28px 28px;
  border: 1px solid var(--f-rule-2);
  border-top: 2px solid var(--f-ink);
}

.cta__title {
  margin: 0 0 10px;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: 24px;
  font-weight: 500;
  line-height: 1.45;
  letter-spacing: 0.04em;
}

.cta__lede {
  max-width: 34em;
  margin: 0 0 16px;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.9;
}

.cta__mail {
  display: inline-block;
  padding: 7px 16px;
  border: 1px solid var(--f-ink);
  color: var(--f-ink);
  font-family: var(--f-mono);
  font-size: 12px;
  letter-spacing: 0.04em;
  transition:
    background-color 0.18s ease,
    color 0.18s ease;
}

.cta__mail:hover {
  background: var(--f-ink);
  color: var(--f-paper);
}

.cta__note {
  margin: 12px 0 0;
  color: var(--f-ink-3);
  font-size: 12px;
  line-height: 1.8;
}

/* 三样准备材料：等宽序号打头，右侧一列，与左边的话错开节奏 */
.prep {
  padding: 0;
  margin: 0;
  list-style: none;
  border-top: 1px solid var(--f-rule);
}

.prep__item {
  padding: 11px 0 12px;
  border-bottom: 1px solid var(--f-rule);
  color: var(--f-ink-2);
  font-size: 12.5px;
  line-height: 1.8;
}

@media (max-width: 900px) {
  .cta {
    grid-template-columns: minmax(0, 1fr);
    gap: 22px;
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 64px;
  }

  .item__q {
    gap: 10px;
    font-size: 15px;
  }

  .item__a {
    padding-left: 22px;
  }

  .cta {
    padding: 20px 18px 22px;
  }

  .cta__title {
    font-size: 21px;
  }
}
</style>
