<script setup lang="ts">
import ArchDiagram from '../components/ArchDiagram.vue'
import IntroSection from '../components/IntroSection.vue'
import LimitsSection from '../components/LimitsSection.vue'
import PillarSection from '../components/PillarSection.vue'
import QuickStartSection from '../components/QuickStartSection.vue'
import SiteFooter from '../components/SiteFooter.vue'
import SiteHeader from '../components/SiteHeader.vue'
import { provideCopy, type Locale } from '../i18n'

const props = withDefaults(defineProps<{ locale?: Locale }>(), { locale: 'zh' })
const copy = provideCopy(props.locale)
</script>

<template>
  <div class="page page--frame">
    <SiteHeader :nav="copy.FRAMEWORK_NAV" page="framework" />
    <main>
      <IntroSection
        :brand="copy.FRAMEWORK_INTRO.brand"
        :claim="copy.FRAMEWORK_INTRO.tagLines[0]"
        :lede="copy.FRAMEWORK_INTRO.leadStrong.join('')"
        :spec="copy.FRAMEWORK_INTRO.spec.rows"
      />
      <ArchDiagram />
      <PillarSection />
      <QuickStartSection />
      <LimitsSection
        :name="copy.CHROME.limitsName"
        :title="copy.CHROME.frameworkLimitsNote"
        :limits="copy.LIMITS.limits"
        :license="copy.LIMITS.license"
      />
    </main>
    <SiteFooter />
  </div>
</template>
