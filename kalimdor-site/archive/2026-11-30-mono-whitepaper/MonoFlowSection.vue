<!-- 脚手架页第 3 屏：四步走完一个新实体，表下附验收命令 -->
<script setup lang="ts">
import { FLOW } from '../content'
import SectionHead from './SectionHead.vue'
</script>

<template>
  <section id="flow" class="sec">
    <div class="wrap">
      <SectionHead no="03" name="四步" note="一条样板走一遍" />

      <p class="cap">表 3-1　拿 sample_item 当样板，四步走完一个新实体</p>

      <div class="dx">
        <div v-for="step in FLOW.steps" :key="step.n" class="row">
          <p class="row__n">{{ step.n }}</p>
          <p class="row__k">{{ step.title }}</p>
          <p class="row__v">{{ step.body }}</p>
          <p class="row__done">{{ step.result }}</p>
        </div>
      </div>

      <div class="tail">
        <p class="tail__cmd">
          <span class="tail__bin">{{ FLOW.command.bin }}</span>
          <span class="tail__comment">{{ FLOW.command.comment }}</span>
        </p>
        <p class="tail__note">{{ FLOW.note }}</p>
      </div>
    </div>
  </section>
</template>

<style scoped>
.sec {
  padding: 88px 0 0;
  scroll-margin-top: calc(var(--header-h) + 12px);
}

.cap {
  margin: 0 0 26px;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 10.5px;
  letter-spacing: 0.06em;
}

.dx {
  border-top: 1px solid var(--f-rule);
}

.row {
  display: grid;
  grid-template-columns: 1.6em 8em minmax(0, 1fr) 16.5em;
  gap: 22px;
  align-items: baseline;
  padding: 14px 0;
  border-bottom: 1px solid var(--f-rule);
}

.row:last-child {
  border-bottom: 0;
}

.row__n {
  margin: 0;
  color: var(--f-accent);
  font-family: var(--f-mono);
  font-size: 11px;
  letter-spacing: 0.08em;
}

.row__k {
  margin: 0;
  color: var(--f-ink);
  font-size: 15px;
  font-weight: 700;
}

.row__v {
  margin: 0;
  color: var(--f-ink-2);
  font-size: 14px;
  line-height: 1.75;
}

.row__done {
  margin: 0;
  color: var(--f-ink-3);
  font-family: var(--f-mono);
  font-size: 11.5px;
  line-height: 1.8;
}

.tail {
  margin-top: 26px;
  padding-top: 16px;
  border-top: 1px solid var(--f-rule-2);
}

.tail__cmd {
  margin: 0 0 8px;
  font-family: var(--f-mono);
  font-size: 11.5px;
  line-height: 1.8;
}

.tail__bin {
  color: var(--f-ink);
}

.tail__comment {
  margin-left: 1.4em;
  color: var(--f-ink-4);
}

.tail__note {
  margin: 0;
  color: var(--f-ink-3);
  font-size: 12.5px;
  line-height: 1.9;
}

@media (max-width: 1020px) {
  .row {
    grid-template-columns: 1.6em 8em minmax(0, 1fr);
    gap: 6px 20px;
  }

  .row__v { grid-column: 3; }

  .row__done {
    grid-column: 2 / 4;
    font-size: 11px;
  }
}

@media (max-width: 720px) {
  .sec { padding-top: 64px; }

  .row {
    grid-template-columns: 1.6em minmax(0, 1fr);
    gap: 5px 14px;
  }

  .row__v { grid-column: 2; }

  .row__done { grid-column: 2; }

  .tail__cmd {
    font-size: 11px;
  }

  .tail__comment {
    display: block;
    margin-left: 0;
    word-break: normal;
    overflow-wrap: break-word;
  }
}
</style>
