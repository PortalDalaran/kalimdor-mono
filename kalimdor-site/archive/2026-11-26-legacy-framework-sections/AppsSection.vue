<!-- 第 5 屏：后端之外，管理端与小程序 -->
<script setup lang="ts">
defineProps<{
  title: string
  lead: string
  admin: {
    name: string
    stack: string
    groups: readonly { name: string; pages: string }[]
    login: string
  }
  mini: { name: string; stack: string; body: string }
}>()
</script>

<template>
  <section id="apps" class="band band--mist">
    <div class="wrap">
      <p class="kicker">SURFACES</p>
      <h2 class="display">{{ title }}</h2>
      <p class="lede">{{ lead }}</p>
      <div class="apps">
        <article class="card apps__card">
          <header class="apps__head">
            <h3>{{ admin.name }}</h3>
            <span class="apps__stack mono">{{ admin.stack }}</span>
          </header>
          <div v-for="group in admin.groups" :key="group.name" class="apps__row">
            <span class="apps__name mono">{{ group.name }}</span>
            <span class="apps__pages">{{ group.pages }}</span>
          </div>
          <p class="apps__login">{{ admin.login }}</p>
        </article>
        <article class="card apps__card">
          <header class="apps__head">
            <h3>{{ mini.name }}</h3>
            <span class="apps__stack mono">{{ mini.stack }}</span>
          </header>
          <p class="apps__single">{{ mini.body }}</p>
        </article>
      </div>
    </div>
  </section>
</template>

<style scoped>
.apps {
  display: grid;
  grid-template-columns: minmax(0, 1.55fr) minmax(0, 1fr);
  gap: 14px;
  align-items: start;
}

.apps__card {
  padding: 20px 22px 22px;
}

.apps__head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--km-divider);
}

.apps__head h3 {
  margin: 0;
  color: var(--km-text);
  font-family: var(--km-display);
  font-size: 18px;
  font-weight: 700;
}

.apps__stack {
  color: var(--km-text-3);
  font-size: 11px;
}

.apps__row {
  display: grid;
  grid-template-columns: 4em minmax(0, 1fr);
  gap: 12px;
  padding: 9px 0;
  border-bottom: 1px dashed var(--km-divider);
}

.apps__name {
  color: var(--km-primary-dk);
  font-size: 12px;
  font-weight: 700;
}

.apps__pages {
  color: var(--km-text-2);
  font-size: 13px;
  line-height: 1.8;
}

.apps__login,
.apps__single {
  margin: 14px 0 0;
  color: var(--km-text-2);
  font-size: 13px;
  line-height: 1.8;
}

@media (max-width: 900px) {
  .apps {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 800px) {
  .apps__row {
    grid-template-columns: minmax(0, 1fr);
    gap: 2px;
  }
}
</style>
