<script setup lang="ts">
import ArchDiagram from '../components/ArchDiagram.vue'
import FeatureGrid from '../components/FeatureGrid.vue'
import IntroSection from '../components/IntroSection.vue'
import LimitsSection from '../components/LimitsSection.vue'
import PillarSection from '../components/PillarSection.vue'
import SiteFooter from '../components/SiteFooter.vue'
import SiteHeader from '../components/SiteHeader.vue'
import { FRAMEWORK_NAV, LIMITS } from '../content'
</script>

<template>
  <div class="page page--frame">
    <SiteHeader :nav="FRAMEWORK_NAV" page="framework" />
    <main>
      <IntroSection />
      <ArchDiagram />
      <PillarSection />
      <FeatureGrid />
      <LimitsSection
        title="边界 · 来源 · 下一步"
        :limits="LIMITS.limits"
        :next="LIMITS.next"
        :license="LIMITS.license"
      />
    </main>
    <SiteFooter />
  </div>
</template>
