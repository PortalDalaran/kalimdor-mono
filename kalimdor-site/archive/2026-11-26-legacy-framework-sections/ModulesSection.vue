<!-- 第 3 屏：12 块能力，按数据 / 通信 / 安全 / 接入四组，每块配真实实现类 -->
<script setup lang="ts">
defineProps<{
  title: string
  lead: string
  groups: readonly {
    name: string
    items: readonly { name: string; body: string; proof: string }[]
  }[]
}>()
</script>

<template>
  <section id="modules" class="band band--mist">
    <div class="wrap">
      <p class="kicker">MODULES</p>
      <h2 class="display">{{ title }}</h2>
      <p class="lede">{{ lead }}</p>
      <div v-for="group in groups" :key="group.name" class="grp">
        <p class="grp__name mono">{{ group.name }}</p>
        <ul class="grid-3 grp__items">
          <li v-for="item in group.items" :key="item.name" class="card cell">
            <h3 class="mono">{{ item.name }}</h3>
            <p>{{ item.body }}</p>
            <p class="grp__proof mono">{{ item.proof }}</p>
          </li>
        </ul>
      </div>
    </div>
  </section>
</template>

<style scoped>
.grp {
  margin-bottom: 26px;
}

.grp__name {
  margin: 0 0 10px;
  color: var(--km-accent-dk);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.grp__items {
  align-items: stretch;
}

.grp__items .cell {
  display: flex;
  flex-direction: column;
}

.grp__items h3 {
  color: var(--km-primary-dk);
  font-size: 15px;
}

.grp__proof {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px dashed var(--km-divider);
  color: var(--km-text-3);
  font-size: 11px;
  line-height: 1.6;
  word-break: break-word;
}

@media (max-width: 800px) {
  .grp__items {
    grid-template-columns: 1fr;
  }
}
</style>
