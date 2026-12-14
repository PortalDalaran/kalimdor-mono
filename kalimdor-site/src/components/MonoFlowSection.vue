<!-- 脚手架页第 3 屏：从拉代码到第一个业务，五步轨道 + GitHub / Gitee 地址与起手命令 -->
<script setup lang="ts">
import { useCopy } from '../i18n'
import MonoHead from './MonoHead.vue'

const { FLOW, CHROME } = useCopy()
</script>

<template>
  <section id="flow" class="sec">
    <div class="wrap">
      <MonoHead :name="CHROME.flowName" :note="CHROME.flowNote" />

      <p class="lead">{{ FLOW.lead }}</p>

      <div class="rail">
        <article v-for="step in FLOW.steps" :key="step.n" class="step">
          <span class="step__node">{{ step.n }}</span>
          <h3 class="step__title">{{ step.title }}</h3>
          <p class="step__body">{{ step.body }}</p>
          <p class="step__result"><span aria-hidden="true">→</span>{{ step.result }}</p>
        </article>
      </div>

      <div class="cmd">
        <p v-for="repo in FLOW.repos" :key="repo.name" class="cmd__line">
          <span class="cmd__prompt" aria-hidden="true">$</span>
          <span class="cmd__bin">
            git clone
            <a class="cmd__link" :href="repo.href" target="_blank" rel="noopener noreferrer">{{
              repo.href
            }}</a>
          </span>
          <span class="cmd__comment"># {{ repo.name }}</span>
        </p>
        <p v-for="line in FLOW.command.lines" :key="line.bin" class="cmd__line">
          <span class="cmd__prompt" aria-hidden="true">$</span>
          <span class="cmd__bin">{{ line.bin }}</span>
          <span class="cmd__comment">{{ line.comment }}</span>
        </p>
      </div>

      <p class="cmd__note">{{ FLOW.note }}</p>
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

/* 轨道：一条横线串五个节点，节点压在线上 */
.rail {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 26px;
  border-top: 1px solid var(--m-line-2);
}

.step {
  position: relative;
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 196px;
  padding-top: 30px;
}

.step__node {
  position: absolute;
  top: -14px;
  left: 0;
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  background: var(--m-surface);
  border: 1px solid var(--m-line-2);
  color: var(--m-accent);
  font-family: var(--m-mono);
  font-size: 11px;
}

.step__title {
  margin: 0 0 10px;
  color: var(--m-ink);
  font-size: 18px;
  font-weight: 700;
  line-height: 1.35;
}

.step__body {
  margin: 0;
  color: var(--m-ink-2);
  font-size: 13.5px;
  line-height: 1.8;
}

/* 结果一行压在格底，等宽小字，箭头用赭石 */
.step__result {
  margin: auto 0 0;
  padding-top: 18px;
  color: var(--m-ink-3);
  font-family: var(--m-mono);
  font-size: 11px;
  line-height: 1.7;
}

.step__result span {
  margin-right: 7px;
  color: var(--m-accent);
}

/* 命令条：纸面上的浅色代码条，三行起手命令 */
.cmd {
  display: grid;
  gap: 2px;
  margin-top: 40px;
  padding: 14px 18px;
  background: var(--m-console);
  border: 1px solid var(--m-console-edge);
  color: var(--m-console-ink);
  font-family: var(--m-mono);
  font-size: 12px;
  line-height: 1.9;
}

.cmd__line {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 4px 14px;
  margin: 0;
}

.cmd__prompt {
  color: var(--m-console-accent);
}

.cmd__bin {
  color: var(--m-console-ink);
  overflow-wrap: anywhere;
}

.cmd__link {
  color: inherit;
  text-decoration: none;
  border-bottom: 1px solid transparent;
}

.cmd__link:hover {
  border-bottom-color: currentColor;
}

.cmd__comment {
  color: var(--m-console-muted);
}

.cmd__note {
  margin: 12px 0 0;
  color: var(--m-ink-3);
  font-size: 12px;
  line-height: 1.8;
}

@media (max-width: 1180px) {
  .rail {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 34px 26px;
    border-top: 0;
  }

  .step {
    min-height: 0;
    padding-top: 18px;
    border-top: 1px solid var(--m-line);
  }

  /* 多行时节点回到行内，不再压线 */
  .step__node {
    position: static;
    margin-bottom: 12px;
  }

  .step__result {
    padding-top: 12px;
  }
}

@media (max-width: 720px) {
  .sec {
    padding-top: 84px;
  }

  /* 窄屏改成左侧竖轨：一条细线串五个节点，内容缩进 */
  .rail {
    position: relative;
    display: grid;
    grid-template-columns: minmax(0, 1fr);
    gap: 22px;
    border-top: 0;
  }

  .rail::before {
    content: '';
    position: absolute;
    top: 10px;
    bottom: 10px;
    left: 13px;
    width: 1px;
    background: var(--m-line-2);
  }

  .step {
    display: grid;
    grid-template-columns: 28px minmax(0, 1fr);
    column-gap: 16px;
    row-gap: 0;
    padding: 0;
    border-top: 0;
  }

  .step__node {
    grid-row: 1 / span 3;
    align-self: start;
    margin: 0;
    background: var(--m-surface);
  }

  .step__title {
    grid-column: 2;
    margin-bottom: 8px;
    font-size: 16.5px;
  }

  .step__body {
    grid-column: 2;
  }

  .step__result {
    grid-column: 2;
    padding-top: 10px;
  }

  .cmd {
    margin-top: 28px;
    padding: 12px 14px;
  }
}
</style>
