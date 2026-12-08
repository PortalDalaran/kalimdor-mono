<!-- 脚手架页章节头：上一条细线、赭石圆点、黑体章名、右侧注记。介绍屏不用这个头。 -->
<script setup lang="ts">
defineProps<{
  name: string
  note?: string
}>()
</script>

<template>
  <div class="mhead">
    <span class="mhead__mark" aria-hidden="true"></span>
    <h2 class="mhead__name">{{ name }}</h2>
    <span v-if="note" class="mhead__note">{{ note }}</span>
  </div>
</template>

<style scoped>
.mhead {
  display: flex;
  align-items: baseline;
  gap: 14px;
  padding-top: 14px;
  margin-bottom: 40px;
  border-top: 1px solid var(--m-line-2);
}

.mhead__mark {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--m-accent);
  align-self: center;
  flex: none;
  transform: translateY(-1px);
}

.mhead__name {
  margin: 0;
  color: var(--m-ink);
  font-family: var(--m-sans);
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: 0.01em;
}

.mhead__note {
  margin-left: auto;
  color: var(--m-ink-3);
  font-family: var(--m-mono);
  font-size: 10.5px;
  letter-spacing: 0.08em;
  text-align: right;
}

@media (max-width: 720px) {
  .mhead {
    margin-bottom: 28px;
  }

  .mhead__name {
    font-size: 19px;
  }

  .mhead__note {
    display: none;
  }
}
</style>
