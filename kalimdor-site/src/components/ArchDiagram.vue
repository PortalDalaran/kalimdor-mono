<script setup lang="ts">
import { ref } from 'vue'
import { useCopy } from '../i18n'
import SectionHead from './SectionHead.vue'

const { ARCH, CHROME } = useCopy()

/** 悬停临时亮，点击/回车钉住，再点一次取消——层号与脚注号两边联动 */
const hover = ref<number | null>(null)
const pinned = ref<number | null>(null)

function isOn(n: number) {
  return pinned.value === n || hover.value === n
}

function toggle(n: number) {
  pinned.value = pinned.value === n ? null : n
}

function handlers(n: number) {
  return {
    mouseenter: () => (hover.value = n),
    mouseleave: () => (hover.value = null),
    focus: () => (hover.value = n),
    blur: () => (hover.value = null),
    click: () => toggle(n),
    keydown: (e: KeyboardEvent) => {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault()
        toggle(n)
      }
    }
  }
}
</script>

<template>
  <section id="arch" class="sec">
    <div class="wrap">
      <SectionHead :name="ARCH.name" :note="ARCH.note" />

      <p class="cap">{{ ARCH.caption }}</p>

      <div class="dx">
        <!-- L1 入口 -->
        <div class="row" :class="{ 'is-on': isOn(1) }" tabindex="0" v-on="handlers(1)">
          <div class="row__head">
            <p class="row__code">{{ ARCH.layers[0].code }}</p>
            <p class="row__name">{{ ARCH.layers[0].label }}</p>
          </div>
          <div class="row__body">
            <div class="ents">
              <span v-for="item in ARCH.entry" :key="item.path" class="ent">
                <b>{{ item.name }}</b>
                <i>{{ item.path }}</i>
              </span>
            </div>
          </div>
          <p class="row__sup">1</p>
        </div>

        <!-- L2 安全切面 -->
        <div class="row row--band" :class="{ 'is-on': isOn(2) }" tabindex="0" v-on="handlers(2)">
          <div class="row__head">
            <p class="row__code">{{ ARCH.layers[1].code }}</p>
            <p class="row__name">
              {{ ARCH.layers[1].label
              }}<small v-if="ARCH.layers[1].small">{{ ARCH.layers[1].small }}</small>
            </p>
          </div>
          <div class="row__body">
            <p class="band">{{ ARCH.bandText }}</p>
          </div>
          <p class="row__sup">2</p>
        </div>

        <!-- L3 业务模块 -->
        <div class="row" :class="{ 'is-on': isOn(3) }" tabindex="0" v-on="handlers(3)">
          <div class="row__head">
            <p class="row__code">{{ ARCH.layers[2].code }}</p>
            <p class="row__name">
              {{ ARCH.layers[2].label
              }}<small v-if="ARCH.layers[2].small">{{ ARCH.layers[2].small }}</small>
            </p>
          </div>
          <div class="row__body">
            <div class="mods">
              <div v-for="row in ARCH.modules" :key="row.name" class="mod">
                <span class="mod__no">{{ row.no }}</span>
                <span class="mod__name">{{ row.name }}</span>
                <span class="mod__text">{{ row.text }}</span>
                <span class="mod__count">{{ row.count }}</span>
              </div>
            </div>
          </div>
          <p class="row__sup">3</p>
        </div>

        <!-- L4 能力组件 -->
        <div class="row" :class="{ 'is-on': isOn(4) }" tabindex="0" v-on="handlers(4)">
          <div class="row__head">
            <p class="row__code">{{ ARCH.layers[3].code }}</p>
            <p class="row__name">
              {{ ARCH.layers[3].label
              }}<small v-if="ARCH.layers[3].small">{{ ARCH.layers[3].small }}</small>
            </p>
          </div>
          <div class="row__body">
            <div class="starters">
              <span v-for="(item, i) in ARCH.starters" :key="item" class="starter">
                <em>{{ String(i + 1).padStart(2, '0') }}</em
                >{{ item }}
              </span>
            </div>
          </div>
          <p class="row__sup">4</p>
        </div>

        <!-- L5 基础设施 -->
        <div class="row" :class="{ 'is-on': isOn(5) }" tabindex="0" v-on="handlers(5)">
          <div class="row__head">
            <p class="row__code">{{ ARCH.layers[4].code }}</p>
            <p class="row__name">
              {{ ARCH.layers[4].label
              }}<small v-if="ARCH.layers[4].small">{{ ARCH.layers[4].small }}</small>
            </p>
          </div>
          <div class="row__body">
            <p class="infra">{{ ARCH.infra }}</p>
          </div>
          <p class="row__sup">5</p>
        </div>
      </div>

      <ol class="fn">
        <li
          v-for="item in ARCH.callouts"
          :key="item.no"
          :class="{ 'is-on': isOn(Number(item.no)) }"
          tabindex="0"
          v-on="handlers(Number(item.no))"
        >
          <b>{{ item.no }}</b
          >{{ item.title }}{{ CHROME.calloutSep }}{{ item.sub }}
        </li>
      </ol>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 48px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

/* 表题：白皮书里表号在表上方，与表左缘对齐，不居中 */
.cap {
  margin: 0 0 14px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.1em;
}

.dx {
  margin: 0;
  border-bottom: 1px solid var(--f-rule);
}

.row {
  display: grid;
  grid-template-columns: 200px minmax(0, 1fr) 22px;
  column-gap: 20px;
  align-items: start;
  padding: 20px 0 22px;
  border-top: 1px solid var(--f-rule);
  transition: background-color 0.16s ease;
  cursor: pointer;
}

/* 悬停/点击：整行上浮一档，层号与脚注号转赭石，脚注那行同步亮起 */
.row:hover,
.row.is-on {
  background: color-mix(in srgb, var(--f-accent) 6%, var(--f-paper));
}

/* 钉住的那一行再加一条赭石压边，跟单纯划过区分开 */
.row.is-on {
  box-shadow: inset 2px 0 0 var(--f-accent);
}

.row:hover .row__code,
.row.is-on .row__code,
.row:hover .row__sup,
.row.is-on .row__sup {
  color: var(--f-accent);
}

.row:focus-visible {
  outline: 1px solid var(--f-rule-2);
  outline-offset: -1px;
}

.row__head {
  display: grid;
  grid-template-columns: 48px minmax(0, 1fr);
  column-gap: 12px;
  align-items: start;
}

.row__code {
  margin: 0;
  padding-top: 3px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.12em;
  transition: color 0.16s ease;
}

.row__name {
  margin: 0;
  color: var(--f-ink);
  font-family: var(--f-num);
  font-size: 17px;
  line-height: 1.4;
  letter-spacing: 0.02em;
}

.row__name small {
  display: block;
  margin-top: 3px;
  color: var(--f-ink-3);
  font-family: var(--km-font);
  font-size: 11.5px;
  letter-spacing: 0;
}

.row__body {
  min-width: 0;
  color: var(--f-ink-2);
  font-size: 13.5px;
  line-height: 1.8;
}

.row__sup {
  margin: 0;
  padding-top: 2px;
  color: var(--f-accent);
  font-family: var(--f-mono);
  font-size: 10px;
  text-align: right;
}

/* L1：三个入口并排，不画框，靠间距分隔，和下面各行的通栏表同一套语言 */
.ents {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 40px;
}

.ent {
  display: inline-flex;
  align-items: baseline;
  gap: 10px;
}

.ent b {
  color: var(--f-ink);
  font-size: 13.5px;
  font-weight: 600;
}

.ent i {
  color: var(--f-ink-2);
  font-family: var(--f-mono);
  font-size: 11px;
  font-style: normal;
  letter-spacing: 0.02em;
}

/* L2：切面只靠一条 3px 赭石压边和加粗名，不再铺米色底 */
.row--band {
  box-shadow: inset 3px 0 0 var(--f-accent);
}

/* 悬停与钉住时，整行给一点极淡的赭石，跟其他行同一套反馈 */
.row--band:hover,
.row--band.is-on {
  background: color-mix(in srgb, var(--f-accent) 6%, var(--f-paper));
}

.row--band.is-on {
  box-shadow: inset 3px 0 0 var(--f-accent);
}

.row--band .row__name {
  color: var(--f-accent);
}

.band {
  margin: 0;
  color: var(--f-ink);
  font-size: 13px;
}

/* L3：四行模块，右侧挂 controller 数 */
.mods {
  display: grid;
  gap: 8px;
}

.mod {
  display: grid;
  grid-template-columns: 2.4em 6.4em minmax(0, 1fr) auto;
  column-gap: 12px;
  align-items: baseline;
}

.mod__no {
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10px;
}

.mod__name {
  color: var(--f-ink);
  font-family: var(--f-mono);
  font-size: 12.5px;
}

.mod__text {
  color: var(--f-ink-2);
  font-size: 12.5px;
}

.mod__count {
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10px;
}

/* L4：12 个 starter 排四列 */
.starters {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 6px 24px;
}

.starter {
  color: var(--f-ink);
  font-family: var(--f-mono);
  font-size: 11.5px;
}

.starter em {
  margin-right: 8px;
  color: var(--f-ink-3);
  font-family: var(--f-num);
  font-size: 10px;
  font-style: normal;
}

.infra {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 12.5px;
  /* 基础设施这串用全角竖线分隔，避免把「对象存储」拆成两行 */
  word-break: keep-all;
}

/* 脚注：五条编号注记，与上方对应行联动 */
.fn {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 28px;
  margin: 0;
  padding: 14px 0 0;
  list-style: none;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.02em;
}

.fn li {
  cursor: pointer;
  transition: color 0.16s ease;
}

.fn b {
  margin-right: 5px;
  color: var(--f-accent);
  font-weight: 400;
}

.fn li:hover,
.fn li.is-on {
  color: var(--f-ink);
}

.fn li:hover b,
.fn li.is-on b {
  font-weight: 700;
}

.fn li:focus-visible {
  outline: 1px solid var(--f-rule-2);
  outline-offset: 2px;
}

@media (max-width: 980px) {
  .sec {
    padding-top: 64px;
  }

  .row {
    grid-template-columns: 200px minmax(0, 1fr) 18px;
    column-gap: 16px;
  }

  .starters {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 56px;
  }

  /* 窄屏三个入口各占一行，前缀和路径的起点竖着对齐 */
  .ents {
    display: grid;
    gap: 6px;
  }

  .ent {
    gap: 8px;
  }

  .row {
    grid-template-columns: minmax(0, 1fr) 18px;
    row-gap: 10px;
    padding: 16px 0 18px;
  }

  .row__head {
    grid-column: 1;
    display: flex;
    flex-wrap: wrap;
    align-items: baseline;
    gap: 4px 10px;
  }

  .row__code {
    padding-top: 0;
    font-size: 10px;
  }

  .row__name {
    font-size: 15px;
  }

  .row__name small {
    display: inline;
    margin-left: 8px;
  }

  .row__body {
    grid-column: 1 / -1;
    font-size: 13px;
  }

  .row__sup {
    grid-column: 2;
    grid-row: 1;
  }

  .starters {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 5px 18px;
  }

  .mod {
    grid-template-columns: 2em 5.6em minmax(0, 1fr);
  }

  .mod__count {
    display: none;
  }
}
</style>
