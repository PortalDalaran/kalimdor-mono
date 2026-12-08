<script setup lang="ts">
import CoopFaq from '../components/CoopFaq.vue'
import CoopGains from '../components/CoopGains.vue'
import CoopHero from '../components/CoopHero.vue'
import CoopScope from '../components/CoopScope.vue'
import CoopSteps from '../components/CoopSteps.vue'
import SiteFooter from '../components/SiteFooter.vue'
import SiteHeader from '../components/SiteHeader.vue'
import { provideCopy, type Locale } from '../i18n'

const props = withDefaults(defineProps<{ locale?: Locale }>(), { locale: 'zh' })
const copy = provideCopy(props.locale)
</script>

<template>
  <!-- 纸面皮肤与框架页同一套，page--coop 只占一个类名位，留给这一页单独调排布 -->
  <div class="page page--frame page--coop">
    <SiteHeader :nav="copy.COOP_NAV" page="coop" />
    <main>
      <CoopHero />
      <CoopGains />
      <CoopSteps />
      <CoopScope />
      <CoopFaq />
    </main>
    <SiteFooter />
  </div>
</template>
