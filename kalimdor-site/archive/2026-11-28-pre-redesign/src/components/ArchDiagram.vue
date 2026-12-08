<script setup lang="ts">
import { computed, ref } from 'vue'
import { ARCH } from '../content'
import SectionHead from './SectionHead.vue'

const hot = ref('')

const calloutTops = [103, 191, 320, 472, 576]

const callouts = ARCH.callouts.map((item, i) => ({ ...item, y: calloutTops[i] ?? 0 }))

const hotLayer = computed(() => ARCH.layers.find((layer) => layer.id === hot.value))
</script>

<template>
  <section id="arch" class="sec">
    <div class="wrap">
      <SectionHead :no="ARCH.no" :name="ARCH.name" :note="ARCH.note" />

      <figure class="dx">
        <svg class="dx__svg" viewBox="0 0 1180 760" role="img" aria-label="Kalimdor 分层剖面图">
          <defs>
            <pattern id="dx-hatch" width="6" height="6" patternTransform="rotate(45)" patternUnits="userSpaceOnUse">
              <line class="dx-hatch" x1="0" y1="0" x2="0" y2="6" />
            </pattern>
          </defs>

          <!-- 左侧尺寸线 -->
          <g class="dx-dim" stroke-width="1">
            <line x1="42" y1="40" x2="42" y2="616" />
            <line x1="34" y1="40" x2="50" y2="40" />
            <line x1="34" y1="150" x2="50" y2="150" />
            <line x1="34" y1="232" x2="50" y2="232" />
            <line x1="34" y1="408" x2="50" y2="408" />
            <line x1="34" y1="536" x2="50" y2="536" />
            <line x1="34" y1="616" x2="50" y2="616" />
          </g>

          <!-- L1 入口 -->
          <g
            class="layer"
            :class="{ 'is-hot': hot === 'entry' }"
            tabindex="0"
            @mouseenter="hot = 'entry'"
            @mouseleave="hot = ''"
            @focus="hot = 'entry'"
            @blur="hot = ''"
          >
            <rect class="dx-band" x="70" y="40" width="830" height="110" fill="transparent" />
            <text class="dx-label" x="82" y="62">L1 / 入口</text>
            <g class="dx-entry">
              <rect
                v-for="(item, i) in ARCH.entry"
                :key="item.path"
                class="dx-box"
                :x="96 + i * 246"
                y="80"
                width="230"
                height="46"
              />
              <text
                v-for="(item, i) in ARCH.entry"
                :key="item.path + '-n'"
                class="dx-entryname"
                :x="112 + i * 246"
                y="109"
              >
                {{ item.name }}
              </text>
              <text
                v-for="(item, i) in ARCH.entry"
                :key="item.path + '-p'"
                class="dx-entrypath"
                :x="312 + i * 246"
                y="109"
                text-anchor="end"
              >
                {{ item.path }}
              </text>
            </g>
          </g>

          <!-- L2 安全横切 -->
          <g
            class="layer"
            :class="{ 'is-hot': hot === 'band' }"
            tabindex="0"
            @mouseenter="hot = 'band'"
            @mouseleave="hot = ''"
            @focus="hot = 'band'"
            @blur="hot = ''"
          >
            <rect class="dx-band" x="70" y="150" width="830" height="82" fill="transparent" />
            <rect class="dx-hatchbox" x="70" y="150" width="830" height="82" />
            <rect class="dx-band-hot" x="70" y="150" width="830" height="82" />
            <text class="dx-acclabel" x="82" y="172">L2 / 安全横切 · 贯穿全部层</text>
            <text class="dx-bandtext" x="96" y="204">{{ ARCH.bandText }}</text>
          </g>

          <!-- L3 业务模块 -->
          <g
            class="layer"
            :class="{ 'is-hot': hot === 'modules' }"
            tabindex="0"
            @mouseenter="hot = 'modules'"
            @mouseleave="hot = ''"
            @focus="hot = 'modules'"
            @blur="hot = ''"
          >
            <rect class="dx-band" x="70" y="232" width="830" height="176" fill="transparent" />
            <text class="dx-label" x="82" y="254">L3 / 业务模块 · 只写这一层</text>
            <g v-for="(row, i) in ARCH.modules" :key="row.name">
              <text class="dx-num" x="82" :y="296 + i * 28">{{ row.no }}</text>
              <text class="dx-modname" x="110" :y="296 + i * 28">{{ row.name }}</text>
              <text class="dx-modtext" x="200" :y="296 + i * 28">{{ row.text }}</text>
              <text class="dx-count" x="884" :y="296 + i * 28">{{ row.count }}</text>
            </g>
          </g>

          <!-- L4 能力组件 -->
          <g
            class="layer"
            :class="{ 'is-hot': hot === 'starters' }"
            tabindex="0"
            @mouseenter="hot = 'starters'"
            @mouseleave="hot = ''"
            @focus="hot = 'starters'"
            @blur="hot = ''"
          >
            <rect class="dx-band" x="70" y="408" width="830" height="128" fill="transparent" />
            <text class="dx-label" x="82" y="430">L4 / 能力组件 · 12 个 starter，按需引入</text>
            <g v-for="(item, i) in ARCH.starters" :key="item">
              <text class="dx-chipno" :x="88 + (i % 4) * 202" :y="464 + Math.floor(i / 4) * 30">
                {{ String(i + 1).padStart(2, '0') }}
              </text>
              <text class="dx-chip" :x="112 + (i % 4) * 202" :y="464 + Math.floor(i / 4) * 30">
                {{ item }}
              </text>
            </g>
          </g>

          <!-- L5 基础设施 -->
          <g
            class="layer"
            :class="{ 'is-hot': hot === 'infra' }"
            tabindex="0"
            @mouseenter="hot = 'infra'"
            @mouseleave="hot = ''"
            @focus="hot = 'infra'"
            @blur="hot = ''"
          >
            <rect class="dx-band" x="70" y="536" width="830" height="80" fill="transparent" />
            <text class="dx-label" x="82" y="558">L5 / 基础设施 · 可替换</text>
            <text class="dx-infratext" x="96" y="590">{{ ARCH.infra }}</text>
          </g>

          <!-- 引线 -->
          <g class="dx-leader">
            <line x1="900" y1="103" x2="980" y2="103" />
            <line x1="900" y1="191" x2="980" y2="191" />
            <line x1="900" y1="320" x2="980" y2="320" />
            <line x1="900" y1="472" x2="980" y2="472" />
            <line x1="900" y1="576" x2="980" y2="576" />
          </g>
          <g class="dx-callouts">
            <g v-for="item in callouts" :key="item.no">
              <circle :cx="994" :cy="item.y" r="10" />
              <text class="dx-calloutnum" :x="994" :y="item.y + 3.5">{{ item.no }}</text>
              <text class="dx-callout" :x="1014" :y="item.y - 4">{{ item.title }}</text>
              <text class="dx-calloutsub" :x="1014" :y="item.y + 9">{{ item.sub }}</text>
            </g>
          </g>

          <!-- 图签 -->
          <g class="dx-titleblock">
            <rect x="70" y="632" width="830" height="76" />
            <line x1="70" y1="670" x2="900" y2="670" />
            <line x1="470" y1="632" x2="470" y2="708" />
            <line x1="700" y1="632" x2="700" y2="708" />
            <g class="dx-tlabel">
              <text x="82" y="646">图名</text>
              <text x="482" y="646">比例</text>
              <text x="712" y="646">版本</text>
              <text x="82" y="684">单位</text>
              <text x="482" y="684">制图</text>
              <text x="712" y="684">日期</text>
            </g>
            <g class="dx-tvalue">
              <text x="82" y="662">{{ ARCH.titleBlock.name }}</text>
              <text x="482" y="662">{{ ARCH.titleBlock.scale }}</text>
              <text x="712" y="662">{{ ARCH.titleBlock.version }}</text>
              <text x="82" y="700">{{ ARCH.titleBlock.unit }}</text>
              <text x="482" y="700">{{ ARCH.titleBlock.author }}</text>
              <text x="712" y="700">{{ ARCH.titleBlock.date }}</text>
            </g>
          </g>
        </svg>

        <figcaption class="dx__cap">
          <span v-for="layer in ARCH.layers" :key="layer.id" class="dx__legend">
            <b>{{ layer.code.slice(1) }}</b> {{ layer.label }}
          </span>
          <span class="dx__hint">{{ hotLayer ? hotLayer.impl : ARCH.hint }}</span>
        </figcaption>

        <ul class="dx__stack">
          <li v-for="layer in ARCH.layers" :key="layer.id" class="dx__stackrow">
            <span class="dx__stackcode">{{ layer.code }}</span>
            <span class="dx__stackbody">
              <b>{{ layer.label }}</b>
              {{ layer.text }}
              <em>{{ layer.impl }}</em>
            </span>
          </li>
        </ul>
      </figure>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.dx {
  margin: 0;
}

.dx__svg {
  display: block;
  width: 100%;
  height: auto;
}

.dx-band {
  stroke: var(--f-rule-2);
  stroke-width: 1;
}

.layer {
  outline: none;
  cursor: default;
}

.layer.is-hot .dx-band,
.layer:focus-visible .dx-band {
  stroke: var(--f-accent);
}

.dx-label,
.dx-acclabel {
  fill: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10px;
  letter-spacing: 0.14em;
}

.dx-acclabel {
  fill: var(--f-accent);
}

.dx-box {
  fill: var(--f-paper);
  stroke: var(--f-rule-2);
  stroke-width: 1;
}

.dx-entryname {
  fill: var(--f-ink);
  font-size: 14px;
  font-weight: 700;
}

.dx-entrypath {
  fill: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
}

.dx-hatchbox {
  fill: url(#dx-hatch);
  stroke: var(--f-rule-2);
  stroke-width: 1;
}

.dx-hatch {
  stroke: var(--f-rule);
}

.dx-band-hot {
  fill: none;
  stroke: var(--f-accent);
  stroke-width: 1;
  opacity: 0.5;
}

.layer.is-hot .dx-band-hot {
  opacity: 1;
}

.dx-bandtext,
.dx-infratext {
  fill: var(--f-ink);
  font-size: 13px;
}

.dx-infratext {
  font-size: 12.5px;
  fill: var(--f-ink-2);
}

.dx-num {
  fill: var(--f-ink-3);
  font-family: var(--f-num);
  font-size: 10px;
}

.dx-modname {
  fill: var(--f-ink);
  font-family: var(--f-num);
  font-size: 13px;
}

.dx-modtext {
  fill: var(--f-ink-2);
  font-size: 12px;
}

.dx-count {
  fill: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10px;
  text-anchor: end;
}

.dx-chip {
  fill: var(--f-ink);
  font-family: var(--f-mono);
  font-size: 12px;
}

.dx-chipno {
  fill: var(--f-ink-3);
  font-family: var(--f-num);
  font-size: 10px;
}

.dx-dim {
  stroke: var(--f-rule-2);
}

.dx-callout,
.dx-calloutsub {
  fill: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 9.5px;
  letter-spacing: 0.04em;
}

.dx-leader {
  stroke: var(--f-rule-2);
  stroke-dasharray: 2 3;
}

.dx-callouts circle {
  fill: var(--f-paper);
  stroke: var(--f-ink);
  stroke-width: 1;
}

.dx-calloutnum {
  fill: var(--f-ink);
  font-family: var(--f-mono);
  font-size: 9px;
  text-anchor: middle;
}

.dx-titleblock rect,
.dx-titleblock line {
  fill: none;
  stroke: var(--f-rule-2);
  stroke-width: 1;
}

.dx-tlabel {
  fill: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 9px;
  letter-spacing: 0.12em;
}

.dx-tvalue {
  fill: var(--f-ink);
  font-size: 11px;
}

.dx__cap {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 26px;
  align-items: baseline;
  padding-top: 16px;
  border-top: 1px solid var(--f-rule);
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.04em;
}

.dx__legend b {
  color: var(--f-ink);
  font-weight: 400;
}

.dx__hint {
  margin-left: auto;
  color: var(--f-ink-2);
  font-family: var(--f-mono);
}

.dx__stack {
  display: none;
  gap: 0;
  padding: 0;
  margin: 0;
  list-style: none;
}

.dx__stackrow {
  display: grid;
  grid-template-columns: 3em minmax(0, 1fr);
  gap: 10px;
  padding: 14px 0;
  border-bottom: 1px solid var(--f-rule);
  font-size: 13px;
  line-height: 1.7;
}

.dx__stackcode {
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
}

.dx__stackbody b {
  display: block;
  color: var(--f-ink);
  font-size: 14px;
  font-weight: 700;
}

.dx__stackbody {
  color: var(--f-ink-2);
}

.dx__stackbody em {
  display: block;
  margin-top: 4px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11px;
  font-style: normal;
}

@media (max-width: 1080px) {
  .sec {
    padding-top: 64px;
  }

  .dx__svg,
  .dx__cap {
    display: none;
  }

  .dx__stack {
    display: grid;
  }
}
</style>
