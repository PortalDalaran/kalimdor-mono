<script setup lang="ts">
import MonoFlowSection from '../components/MonoFlowSection.vue'
import MonoHero from '../components/MonoHero.vue'
import MonoSceneSection from '../components/MonoSceneSection.vue'
import MonoScddSection from '../components/MonoScddSection.vue'
import MonoShapeSection from '../components/MonoShapeSection.vue'
import SiteFooter from '../components/SiteFooter.vue'
import SiteHeader from '../components/SiteHeader.vue'
import { provideCopy, type Locale } from '../i18n'

const props = withDefaults(defineProps<{ locale?: Locale }>(), { locale: 'zh' })
const copy = provideCopy(props.locale)
</script>

<template>
  <div class="page page--mono">
    <SiteHeader :nav="copy.MONO_NAV" page="mono" />
    <main>
      <MonoHero />
      <MonoSceneSection />
      <MonoFlowSection />
      <MonoShapeSection />
      <MonoScddSection />
    </main>
    <SiteFooter />
  </div>
</template>
