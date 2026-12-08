<template>
  <div :class="prefixCls" class="admin-login relative h-[100%] overflow-hidden">
    <div class="login-atmosphere" aria-hidden="true">
      <div class="login-atmosphere__grid"></div>
      <span class="orb orb-a"></span>
      <span class="orb orb-b"></span>
    </div>

    <div class="login-shell">
      <header class="login-top">
        <div class="login-top__brand">
          <div class="login-logo">
            <img alt="" class="login-logo__img" src="@/assets/imgs/logo.png" />
          </div>
          <span class="brand-name">{{ t('login.brandName') }}</span>
          <span class="brand-badge">{{ t('login.portalBadge') }}</span>
        </div>
        <div class="login-toolbar">
          <ThemeSwitch />
          <LocaleDropdown />
        </div>
      </header>

      <div class="login-stage">
        <section class="login-copy">
          <p class="login-tagline">{{ t('login.heroTagline') }}</p>
          <p class="login-hint">{{ t('login.heroHint') }}</p>
          <ol class="login-points">
            <li>{{ t('login.heroPoint1') }}</li>
            <li>{{ t('login.heroPoint2') }}</li>
            <li>{{ t('login.heroPoint3') }}</li>
          </ol>
        </section>

        <Transition appear enter-active-class="login-enter">
          <div class="login-card">
            <LoginForm v-if="getLoginState === LoginStateEnum.LOGIN" />
            <ForgetPasswordForm v-if="getLoginState === LoginStateEnum.RESET_PASSWORD" />
            <SSOLoginVue v-if="getLoginState === LoginStateEnum.SSO" />
          </div>
        </Transition>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { useDesign } from '@/hooks/web/useDesign'
import { ThemeSwitch } from '@/layout/components/ThemeSwitch'
import { LocaleDropdown } from '@/layout/components/LocaleDropdown'

import { LoginForm, SSOLoginVue, ForgetPasswordForm } from './components'
import { LoginStateEnum, useLoginState } from './components/useLogin'

/** 平台管理端登录：居中紧凑布局，配色对齐 layout */
defineOptions({ name: 'Login' })

const { t } = useI18n()
const { getPrefixCls } = useDesign()
const prefixCls = getPrefixCls('login')
const { getLoginState } = useLoginState()
</script>

<style lang="scss" scoped>
$prefix-cls: #{$namespace}-login;

@keyframes drift {
  0%,
  100% {
    transform: translate3d(0, 0, 0) scale(1);
  }

  50% {
    transform: translate3d(12px, -10px, 0) scale(1.04);
  }
}

@keyframes rise-in {
  from {
    opacity: 0;
    transform: translate3d(0, 14px, 0);
  }

  to {
    opacity: 1;
    transform: translate3d(0, 0, 0);
  }
}

@media (width <= 960px) {
  .login-shell {
    padding: 16px 20px 24px;
  }

  .login-stage {
    grid-template-columns: 1fr;
    gap: 20px;
    justify-items: center;
    align-content: center;
  }

  .login-copy {
    max-width: 420px;
    text-align: center;
  }

  .login-tagline {
    font-size: 22px;
  }

  .login-hint,
  .login-points {
    display: none;
  }

  .login-card {
    width: min(420px, 100%);
  }
}

@media (width <= 640px) {
  .brand-badge {
    display: none;
  }

  .login-tagline {
    font-size: 18px;
  }
}

.#{$prefix-cls} {
  --login-sidebar-bg: var(--left-menu-bg-color, #12172a);
  --login-content-bg: var(--app-content-bg-color, #f2f3f8);
  --login-accent: var(--el-color-primary);
  --login-card: var(--el-bg-color-overlay, #fff);
  --login-card-ink: var(--el-text-color-primary);
  --login-ink: var(--login-sidebar-bg);

  overflow: hidden;
  color: var(--login-card-ink);
  background: var(--login-content-bg);

  html.dark & {
    --login-content-bg: var(--el-bg-color);
    --login-card: rgb(20 28 38 / 92%);
    --login-card-ink: #e8eef5;
    --login-ink: #e8eef5;
  }
}

.login-atmosphere {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.login-atmosphere__grid {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(90deg, rgb(0 21 41 / 5%) 1px, transparent 1px),
    linear-gradient(rgb(0 21 41 / 4%) 1px, transparent 1px),
    radial-gradient(ellipse 70% 48% at 78% -8%, rgb(64 158 255 / 12%), transparent 58%),
    var(--login-content-bg);
  background-size:
    48px 48px,
    48px 48px,
    auto,
    auto;
}

html.dark .login-atmosphere__grid {
  background:
    linear-gradient(90deg, rgb(64 158 255 / 5%) 1px, transparent 1px),
    linear-gradient(rgb(64 158 255 / 3%) 1px, transparent 1px),
    radial-gradient(ellipse 70% 48% at 78% -8%, rgb(64 158 255 / 14%), transparent 58%),
    var(--login-content-bg);
  background-size:
    48px 48px,
    48px 48px,
    auto,
    auto;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(56px);
  animation: drift 24s ease-in-out infinite;
}

.orb-a {
  top: -60px;
  right: 8%;
  width: 260px;
  height: 260px;
  background: rgb(64 158 255 / 14%);
}

.orb-b {
  bottom: -40px;
  left: 12%;
  width: 200px;
  height: 200px;
  background: rgb(0 21 41 / 8%);
  animation-delay: -10s;
}

html.dark .orb-b {
  background: rgb(64 158 255 / 10%);
}

.login-shell {
  position: relative;
  z-index: 10;
  display: flex;
  width: 100%;
  height: 100%;
  padding: 24px 40px 32px;
  flex-direction: column;
}

.login-top {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: space-between;
  height: 48px;
}

.login-top__brand {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 12px;
}

.login-logo {
  display: flex;
  width: 40px;
  height: 40px;
  overflow: hidden;
  // logo 资源自带深色底；不用白底，避免切暗色主题时出现白块
  background: transparent;
  border: 1px solid rgb(0 21 41 / 10%);
  border-radius: 10px;
  box-shadow: 0 8px 20px rgb(0 21 41 / 10%);
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
}

html.dark .login-logo {
  border-color: rgb(232 238 245 / 12%);
  box-shadow: 0 8px 20px rgb(0 0 0 / 35%);
}

.login-logo__img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.brand-name {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.12em;
  color: var(--login-ink);
}

.brand-badge {
  padding: 3px 10px;
  font-size: 11px;
  letter-spacing: 0.1em;
  color: #fff;
  background: var(--login-accent);
  border-radius: 999px;
}

.login-toolbar {
  display: flex;
  height: 48px;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.login-stage {
  display: grid;
  width: 100%;
  max-width: 920px;
  margin: 0 auto;
  flex: 1;
  grid-template-columns: minmax(0, 1fr) minmax(340px, 400px);
  gap: 48px;
  align-items: center;
}

.login-copy {
  min-width: 0;
  animation: rise-in 0.7s cubic-bezier(0.22, 1, 0.36, 1);
}

.login-tagline {
  margin: 0;
  font-size: clamp(24px, 2.2vw, 32px);
  font-weight: 700;
  line-height: 1.4;
  letter-spacing: 0.04em;
  color: var(--login-ink);
}

.login-hint {
  max-width: 26em;
  margin: 16px 0 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--el-text-color-secondary);
}

.login-points {
  display: grid;
  padding: 0;
  margin: 28px 0 0;
  list-style: none;
  counter-reset: admin-login-point;
  gap: 12px;
}

.login-points li {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  letter-spacing: 0.04em;
  color: var(--el-text-color-regular);
  counter-increment: admin-login-point;
}

.login-points li::before {
  width: 28px;
  font-size: 13px;
  font-weight: 600;
  color: var(--login-accent);
  content: counter(admin-login-point, decimal-leading-zero);
}

.login-card {
  position: relative;
  width: 100%;
  padding: 32px 36px;
  overflow: hidden;
  color: var(--login-card-ink);
  background: var(--login-card);
  border: 1px solid var(--el-border-color-light);
  border-radius: 20px;
  box-shadow:
    0 16px 48px rgb(0 21 41 / 8%),
    0 0 0 1px rgb(64 158 255 / 6%) inset;
}

html.dark .login-card {
  border-color: rgb(64 158 255 / 18%);
  box-shadow:
    0 16px 48px rgb(0 0 0 / 28%),
    0 0 0 1px rgb(64 158 255 / 10%) inset;
}

.login-enter {
  animation: rise-in 0.55s cubic-bezier(0.22, 1, 0.36, 1);
}
</style>

<style lang="scss">
.admin-login {
  .login-toolbar {
    color: var(--el-text-color-secondary);
  }

  .login-card {
    .el-input__wrapper {
      min-height: 48px;
      padding: 4px 14px;
      border-radius: 12px;
      box-shadow: 0 0 0 1px var(--el-border-color) inset;
    }

    .el-input__wrapper.is-focus {
      box-shadow:
        0 0 0 1px var(--el-color-primary) inset,
        0 0 0 3px var(--el-color-primary-light-8);
    }

    .el-button--primary {
      height: 48px;
      font-size: 16px;
      font-weight: 600;
      letter-spacing: 0.08em;
      border-radius: 12px;
    }

    .login-tabs {
      min-height: auto;
      padding: 0;
    }

    .login-tabs .el-tabs__item.is-active {
      color: var(--el-color-primary);
    }

    .login-tabs .el-tabs__active-bar {
      background-color: var(--el-color-primary);
    }

    .el-input__suffix {
      height: auto;
      align-items: center;
    }
  }
}
</style>
