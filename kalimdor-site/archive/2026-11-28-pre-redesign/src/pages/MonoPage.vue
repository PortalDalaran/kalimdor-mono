<script setup lang="ts">
import HeroSection from '../components/HeroSection.vue'
import IdeaSection from '../components/IdeaSection.vue'
import SceneSection from '../components/SceneSection.vue'
import ShapeSection from '../components/ShapeSection.vue'
import SiteFooter from '../components/SiteFooter.vue'
import SiteHeader from '../components/SiteHeader.vue'
import StartSection from '../components/StartSection.vue'
import WorkflowSection from '../components/WorkflowSection.vue'
import { MONO_HERO, MONO_NAV } from '../content'
</script>

<template>
  <div class="page">
    <SiteHeader :nav="MONO_NAV" page="mono" />
    <main>
      <HeroSection
        :kicker="MONO_HERO.kicker"
        :brand="MONO_HERO.brand"
        :tag="MONO_HERO.tag"
        :lead="MONO_HERO.lead"
        :points="MONO_HERO.points"
        :snippet="MONO_HERO.snippet"
        :actions="MONO_HERO.actions"
      />
      <SceneSection />
      <WorkflowSection />
      <ShapeSection />
      <IdeaSection />
      <StartSection />
    </main>
    <SiteFooter />
  </div>
</template>
