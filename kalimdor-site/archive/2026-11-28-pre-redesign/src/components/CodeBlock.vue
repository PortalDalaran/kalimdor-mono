<!-- 深色代码块：全站唯一属于「夜幕」的正文元素，与页脚同色系 -->
<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  title?: string
  lines: readonly string[]
  note?: string
}>()

/** 按行内的 # 切开，命令与注释分色；没有 # 就整行当命令 */
const rows = computed(() =>
  props.lines.map((line) => {
    const at = line.indexOf('#')
    if (at < 0) return { cmd: line, comment: '' }
    return { cmd: line.slice(0, at), comment: line.slice(at) }
  })
)
</script>

<template>
  <figure class="code">
    <p v-if="title" class="code__title mono">{{ title }}</p>
    <pre class="code__body"><code><span v-for="(row, i) in rows" :key="i" class="code__line"><span class="code__cmd">{{ row.cmd }}</span><span v-if="row.comment" class="code__comment">{{ row.comment }}</span>{{ '\n' }}</span></code></pre>
    <p v-if="note" class="code__note">{{ note }}</p>
  </figure>
</template>

<style scoped>
.code {
  margin: 0;
  overflow: hidden;
  border: 1px solid var(--km-code-line);
  border-radius: var(--km-radius);
  background: var(--km-code-bg);
  box-shadow: 0 18px 40px -28px rgb(18 23 42 / 55%);
}

.code__title {
  margin: 0;
  padding: 10px 16px;
  border-bottom: 1px solid rgb(232 235 245 / 12%);
  color: var(--km-accent);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.1em;
}

.code__body {
  margin: 0;
  padding: 16px;
  overflow-x: auto;
  color: var(--km-code-fg);
  font-size: 13px;
  line-height: 1.85;
}

.code__line {
  white-space: pre;
}

.code__cmd {
  color: var(--km-code-fg);
}

.code__comment {
  color: rgb(196 176 122 / 82%);
}

.code__note {
  margin: 0;
  padding: 0 16px 14px;
  color: var(--km-night-text);
  font-size: 12px;
  line-height: 1.7;
}

@media (max-width: 720px) {
  .code__body {
    font-size: 12px;
  }
}
</style>
