<script setup lang="ts">
import { computed } from 'vue'
import { useTheme } from '../composables/useTheme'
import { useCopy } from '../i18n'

/** 顶栏主题开关：日 / 月，交互同管理端 ThemeSwitch */
const { theme, toggleTheme } = useTheme()
const { CHROME } = useCopy()
const isDark = computed(() => theme.value === 'dark')
</script>

<template>
  <button
    class="theme-switch"
    type="button"
    role="switch"
    :aria-checked="isDark"
    :aria-label="isDark ? CHROME.themeToLight : CHROME.themeToDark"
    @click="toggleTheme"
  >
    <span class="theme-switch__track" :class="{ 'is-on': isDark }">
      <svg class="theme-switch__icon theme-switch__sun" viewBox="0 0 24 24" aria-hidden="true">
        <circle cx="12" cy="12" r="4" fill="currentColor" />
        <path
          d="M12 3v2M12 19v2M5.2 5.2l1.4 1.4M17.4 17.4l1.4 1.4M3 12h2M19 12h2M5.2 18.8l1.4-1.4M17.4 6.6l1.4-1.4"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          stroke-linecap="round"
        />
      </svg>
      <svg class="theme-switch__icon theme-switch__moon" viewBox="0 0 24 24" aria-hidden="true">
        <path fill="currentColor" d="M12.4 2.1a9.8 9.8 0 1 0 9.5 13.3 7.6 7.6 0 0 1-9.5-13.3Z" />
      </svg>
      <span class="theme-switch__thumb" />
    </span>
  </button>
</template>

<style scoped>
.theme-switch {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 32px;
  padding: 0;
  border: 0;
  background: transparent;
}

.theme-switch__track {
  position: relative;
  width: 40px;
  height: 20px;
  border-radius: 10px;
  background: var(--km-switch-track);
  box-shadow: inset 0 0 0 1px var(--km-header-line);
}

.theme-switch__icon {
  position: absolute;
  top: 4px;
  width: 12px;
  height: 12px;
  color: var(--km-accent);
  pointer-events: none;
  transition: opacity 0.2s ease;
}

.theme-switch__sun {
  left: 4px;
  opacity: 0;
}

.theme-switch__moon {
  right: 4px;
  opacity: 1;
}

.theme-switch__thumb {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: var(--km-on-primary);
  transition: transform 0.2s ease;
}

.theme-switch__track.is-on .theme-switch__sun {
  opacity: 1;
}

.theme-switch__track.is-on .theme-switch__moon {
  opacity: 0;
}

.theme-switch__track.is-on .theme-switch__thumb {
  transform: translateX(20px);
}
</style>
