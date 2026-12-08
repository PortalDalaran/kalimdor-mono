<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { useCopy } from '../i18n'
import ThemeToggle from './ThemeToggle.vue'

type PageKey = 'framework' | 'mono' | 'coop'

const props = defineProps<{
  page: PageKey
  nav: readonly { href: string; label: string }[]
}>()

const { LOGO_SRC, PAGE_LINKS, SLOGAN, LANG, CHROME } = useCopy()

const headerEl = ref<HTMLElement | null>(null)
const activeId = ref(props.nav[0].href.slice(1))

/** 品牌回到本页入口。中英文目录里都是相对的 index / framework / cooperation。 */
const homeHref = PAGE_LINKS.find((link) => link.key === props.page)?.href ?? './index.html'
const langHref = LANG.hrefs[props.page]

/** 切语言时带上当前锚点，落到另一语言的同一屏。 */
function followLang(event: MouseEvent) {
  const hash = window.location.hash
  if (!hash) return
  event.preventDefault()
  window.location.assign(`${langHref}${hash}`)
}

/** 滚动时点亮顶栏当前锚点。偏移用顶栏实际高度，两行叠起来之后不再写死 56。 */
function syncActive() {
  const offset = (headerEl.value?.offsetHeight ?? 92) + 12
  let current = props.nav[0].href.slice(1)
  for (const item of props.nav) {
    const id = item.href.slice(1)
    const el = document.getElementById(id)
    if (!el) continue
    if (el.getBoundingClientRect().top - offset <= 0) current = id
  }
  activeId.value = current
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
  <header ref="headerEl" class="nav">
    <div class="nav__mast">
      <div class="wrap nav__bar">
        <a class="nav__brand" :href="homeHref">
          <img class="nav__logo" :src="LOGO_SRC" width="36" height="36" alt="" />
          <span class="nav__word">Kalimdor</span>
          <span v-if="page === 'mono'" class="nav__tag">MONO</span>
          <span class="nav__slogan">{{ SLOGAN }}</span>
        </a>
        <div class="nav__end">
          <nav class="nav__switch" :aria-label="CHROME.pageSwitch">
            <a
              v-for="link in PAGE_LINKS"
              :key="link.key"
              :href="link.href"
              :class="{ 'is-on': page === link.key }"
            >
              {{ link.label }}
            </a>
          </nav>
          <div class="nav__tools">
            <a
              class="nav__lang"
              :href="langHref"
              :hreflang="LANG.hreflang"
              :aria-label="LANG.aria"
              @click="followLang"
            >
              {{ LANG.label }}
            </a>
            <ThemeToggle />
          </div>
        </div>
      </div>
    </div>
    <div class="nav__index">
      <nav id="site-nav" class="wrap nav__links" :aria-label="CHROME.pageSections">
        <a
          v-for="item in props.nav"
          :key="item.href"
          :href="item.href"
          :class="{ 'is-on': activeId === item.href.slice(1) }"
        >
          {{ item.label }}
        </a>
      </nav>
    </div>
  </header>
</template>

<style scoped>
.nav {
  position: sticky;
  top: 0;
  z-index: 20;
  background: var(--km-header-bg);
}

/* 第一栏通栏收住。第二栏是本页目录，不再画通栏线。 */
.nav__mast {
  border-bottom: 1px solid var(--km-header-line);
}

.nav__bar {
  display: flex;
  align-items: center;
  gap: 16px;
  height: 48px;
}

.nav__end {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

.nav__links {
  display: flex;
  align-items: center;
  height: 56px;
  overflow-x: auto;
  scrollbar-width: none;
}

.nav__links::-webkit-scrollbar {
  display: none;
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

/* 脚手架页在品牌名后挂一个等宽小签，与框架页的纯品牌行区分 */
.nav__tag {
  color: var(--km-header-muted);
  font-family: var(--km-mono);
  font-size: 10px;
  letter-spacing: 0.16em;
}

.nav__switch {
  display: flex;
  align-items: center;
}

.nav__switch a,
.nav__links a {
  flex: none;
  display: flex;
  align-items: center;
  padding: 0 12px;
  color: var(--km-header-muted);
  font-size: 13px;
  line-height: 1;
  white-space: nowrap;
}

.nav__switch a:hover,
.nav__links a:hover {
  color: var(--km-header-fg);
}

.nav__switch a:first-child,
.nav__links a:first-child {
  padding-left: 0;
}

.nav__links a {
  padding: 8px 14px;
  font-size: 15px;
}

.nav__switch a.is-on {
  color: var(--km-header-active);
  font-weight: 600;
}

.nav__links a.is-on {
  color: var(--km-header-active);
  font-weight: 600;
  box-shadow: inset 0 -1px 0 var(--km-accent);
}

.nav__tools {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-left: 12px;
  border-left: 1px solid var(--km-header-line);
}

.nav__lang {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  width: 52px;
  height: 36px;
  padding: 0;
  border: 1px solid var(--km-header-line);
  color: var(--km-header-muted);
  font-size: 13px;
  letter-spacing: 0.04em;
  line-height: 1;
}

.nav__lang:hover {
  color: var(--km-header-fg);
}

@media (max-width: 980px) {
  .nav__slogan {
    display: none;
  }
}

@media (max-width: 720px) {
  .nav__bar {
    flex-wrap: wrap;
    height: auto;
    min-height: 48px;
  }

  .nav__end {
    flex: 1 0 100%;
    margin-left: 0;
    justify-content: space-between;
  }
}
</style>
