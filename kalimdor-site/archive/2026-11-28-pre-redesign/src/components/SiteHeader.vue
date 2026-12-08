<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { LOGO_SRC, PAGE_LINKS, SLOGAN } from '../content'
import ThemeToggle from './ThemeToggle.vue'

const props = defineProps<{
  page: 'framework' | 'mono'
  nav: readonly { href: string; label: string }[]
}>()

const open = ref(false)
const activeId = ref(props.nav[0].href.slice(1))

/** 滚动时点亮顶栏当前锚点 */
function syncActive() {
  const offset = 56 + 16
  let current = props.nav[0].href.slice(1)
  for (const item of props.nav) {
    const id = item.href.slice(1)
    const el = document.getElementById(id)
    if (!el) continue
    if (el.getBoundingClientRect().top - offset <= 0) current = id
  }
  activeId.value = current
}

function closeMenu() {
  open.value = false
}

onMounted(() => {
  syncActive()
  window.addEventListener('scroll', syncActive, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', syncActive)
})
</script>

<template>
  <header class="nav">
    <div class="wrap nav__bar">
      <a class="nav__brand" href="./index.html">
        <img class="nav__logo" :src="LOGO_SRC" width="36" height="36" alt="" />
        <span class="nav__word">Kalimdor</span>
        <span class="nav__slogan">{{ SLOGAN }}</span>
      </a>
      <nav class="nav__switch" aria-label="页面切换">
        <a
          v-for="link in PAGE_LINKS"
          :key="link.key"
          :href="link.href"
          :class="{ 'is-on': page === link.key }"
        >
          {{ link.label }}
        </a>
      </nav>
      <nav id="site-nav" class="nav__links" :class="{ 'is-open': open }" aria-label="页面区块">
        <a
          v-for="item in props.nav"
          :key="item.href"
          :href="item.href"
          :class="{ 'is-on': activeId === item.href.slice(1) }"
          @click="closeMenu"
        >
          {{ item.label }}
        </a>
      </nav>
      <div class="nav__tools">
        <ThemeToggle />
        <button
          class="nav__toggle"
          type="button"
          :aria-expanded="open"
          aria-controls="site-nav"
          @click="open = !open"
        >
          {{ open ? '关闭' : '菜单' }}
        </button>
      </div>
    </div>
  </header>
</template>

<style scoped>
.nav {
  position: sticky;
  top: 0;
  z-index: 20;
  height: var(--header-h);
  background: var(--km-header-bg);
  border-bottom: 1px solid var(--km-header-line);
}

.nav__bar {
  display: flex;
  align-items: center;
  gap: 16px;
  height: var(--header-h);
}

.nav__brand {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--km-header-fg);
}

.nav__logo {
  width: 36px;
  height: 36px;
  border-radius: var(--km-radius);
}

.nav__word {
  font-family: var(--km-display);
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.nav__slogan {
  color: var(--km-header-muted);
  font-size: 12px;
  letter-spacing: 0.02em;
  white-space: nowrap;
}

.nav__switch {
  display: flex;
  align-items: center;
  gap: 2px;
  padding: 2px;
  border: 1px solid var(--km-header-line);
  border-radius: 999px;
}

.nav__switch a {
  padding: 2px 10px;
  border-radius: 999px;
  color: var(--km-header-muted);
  font-size: 12px;
  line-height: 1.6;
}

.nav__switch a.is-on {
  background: var(--km-primary);
  color: var(--km-on-primary);
}

.nav__tools {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 8px;
}

.nav__toggle {
  display: none;
  min-height: 32px;
  padding: 0 12px;
  border: 1px solid var(--km-header-line);
  border-radius: var(--km-radius);
  color: var(--km-header-fg);
  font-size: 13px;
  background: var(--km-header-bg);
}

.nav__links {
  display: flex;
  gap: 4px;
  margin-left: auto;
}

.nav__links a {
  padding: 6px 8px;
  color: var(--km-header-muted);
  font-size: 13px;
}

@media (max-width: 1180px) {
  .nav__slogan {
    display: none;
  }
}

.nav__links a:hover {
  color: var(--km-header-fg);
}

.nav__links a.is-on {
  color: var(--km-header-active);
  box-shadow: inset 0 -2px 0 var(--km-accent);
}

@media (max-width: 720px) {
  .nav {
    height: auto;
    min-height: var(--header-h);
  }

  .nav__bar {
    flex-wrap: wrap;
    height: auto;
    min-height: var(--header-h);
    padding-block: 8px;
  }

  .nav__brand {
    order: 1;
  }

  .nav__switch {
    order: 2;
    margin-left: auto;
  }

  .nav__tools {
    order: 3;
    margin-left: 0;
  }

  .nav__slogan {
    display: none;
  }

  .nav__toggle {
    display: inline-flex;
    align-items: center;
  }

  .nav__links {
    display: none;
    order: 4;
    width: 100%;
    flex-direction: column;
    margin: 0 0 8px;
    padding-top: 4px;
    border-top: 1px solid var(--km-header-line);
  }

  .nav__links.is-open {
    display: flex;
  }
}
</style>
