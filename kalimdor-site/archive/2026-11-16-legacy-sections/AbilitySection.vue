<script setup lang="ts">
import { ABILITIES } from '../content'
</script>

<template>
  <section id="ability" class="band">
    <div class="wrap">
      <h2 class="display">内置能力</h2>
      <p class="lede">登录、权限、文件、短信、任务这些能力，框架里已经有了。业务代码直接调用。</p>
      <ul class="grid-3">
        <li v-for="item in ABILITIES" :key="item.name" class="card cell">
          <code class="mod">{{ item.module }}</code>
          <h3>{{ item.name }}</h3>
          <p>{{ item.body }}</p>
        </li>
      </ul>
    </div>
  </section>
</template>

<style scoped>
.mod {
  display: block;
  margin-bottom: 8px;
  color: var(--km-primary-dk);
  font-size: 12px;
}
</style>
