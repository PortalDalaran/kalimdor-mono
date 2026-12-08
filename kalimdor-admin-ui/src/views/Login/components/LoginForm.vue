<template>
  <div class="login-form-container">
    <LoginFormTitle />
    <el-tabs v-model="activeTab" class="login-tabs">
      <el-tab-pane :label="t('login.tabAccountLogin')" name="account">
        <el-form
          ref="formLogin"
          :model="loginData.loginForm"
          :rules="LoginRules"
          class="login-form"
          label-position="top"
          label-width="120px"
          size="large"
        >
          <el-row class="mx-[-10px]">
            <el-col :span="24" class="px-10px">
              <el-form-item prop="username">
                <el-input
                  v-model="loginData.loginForm.username"
                  :placeholder="t('login.usernamePlaceholder')"
                  :prefix-icon="iconAvatar"
                />
              </el-form-item>
            </el-col>
            <el-col :span="24" class="px-10px">
              <el-form-item prop="password">
                <el-input
                  v-model="loginData.loginForm.password"
                  :placeholder="t('login.passwordPlaceholder')"
                  :prefix-icon="iconLock"
                  show-password
                  type="password"
                  @keyup.enter="getCode()"
                />
              </el-form-item>
            </el-col>
            <!-- 忘记密码 -->
            <el-col :span="24" class="px-10px mt-[-10px] mb-10px">
              <div class="flex justify-end">
                <el-link type="primary" @click="setLoginState(LoginStateEnum.RESET_PASSWORD)">
                  {{ t('login.forgetPassword') }}
                </el-link>
              </div>
            </el-col>

            <el-col :span="24" class="px-10px">
              <el-form-item>
                <XButton
                  :loading="loginLoading"
                  :title="t('login.login')"
                  class="w-full"
                  type="primary"
                  @click="getCode()"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-tab-pane>

      <el-tab-pane :label="t('login.tabMobileLogin')" name="mobile">
        <el-form
          ref="formSmsLogin"
          :model="loginData.loginForm"
          :rules="mobileRules"
          class="login-form"
          label-position="top"
          label-width="120px"
          size="large"
        >
          <el-row class="mx-[-10px]">
            <el-col :span="24" class="px-10px">
              <el-form-item prop="mobileNumber">
                <el-input
                  v-model="loginData.loginForm.mobileNumber"
                  :placeholder="t('login.mobileNumberPlaceholder')"
                  :prefix-icon="iconCellphone"
                />
              </el-form-item>
            </el-col>
            <el-col :span="24" class="px-10px">
              <el-form-item prop="code">
                <el-input
                  v-model="loginData.loginForm.code"
                  :placeholder="t('login.codePlaceholder')"
                  :prefix-icon="iconCircleCheck"
                >
                  <template #suffix>
                    <span v-if="mobileCodeTimer <= 0" class="login-sms-action" @click="getSmsCode">
                      {{ t('login.getSmsCode') }}
                    </span>
                    <span v-else class="login-sms-action is-disabled">
                      {{ t('login.smsCountdown', { time: mobileCodeTimer }) }}
                    </span>
                  </template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="24" class="px-10px">
              <el-form-item>
                <XButton
                  :loading="loginLoading"
                  :title="t('login.login')"
                  class="w-full"
                  type="primary"
                  @click="signInMobile()"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-tab-pane>
    </el-tabs>

    <Verify
      v-if="loginData.captchaEnable === 'true'"
      ref="verify"
      :captchaType="captchaType"
      :imgSize="{ width: '400px', height: '200px' }"
      mode="pop"
      @success="handleLogin"
    />
  </div>
</template>
<script lang="ts" setup>
import { ElLoading, ElTabs, ElTabPane } from 'element-plus'
import LoginFormTitle from './LoginFormTitle.vue'
import type { RouteLocationNormalizedLoaded } from 'vue-router'

import { useIcon } from '@/hooks/web/useIcon'

import * as authUtil from '@/utils/auth'
import { usePermissionStore } from '@/store/modules/permission'
import * as LoginApi from '@/api/login'
import { LoginStateEnum, useFormValid, useLoginState } from './useLogin'

defineOptions({ name: 'LoginForm' })

const { t } = useI18n()
const message = useMessage()
const iconAvatar = useIcon({ icon: 'ep:avatar' })
const iconLock = useIcon({ icon: 'ep:lock' })
const iconCellphone = useIcon({ icon: 'ep:cellphone' })
const iconCircleCheck = useIcon({ icon: 'ep:circle-check' })

const formLogin = ref()
const formSmsLogin = ref()
const { validForm: validAccountForm } = useFormValid(formLogin)
const { validForm: validMobileForm } = useFormValid(formSmsLogin)

const { setLoginState } = useLoginState()
const { currentRoute, push } = useRouter()
const permissionStore = usePermissionStore()
const redirect = ref<string>('')
const loginLoading = ref(false)
const verify = ref()
const captchaType = ref('blockPuzzle')
const activeTab = ref('account')
/** 登录页默认租户：环境变量或编号 1 */
const defaultLoginTenant =
  String(import.meta.env.VITE_APP_DEFAULT_LOGIN_TENANT || '1').trim() || '1'

const LoginRules = {
  tenantName: [required],
  username: [required],
  password: [required]
}

const mobileRules = {
  tenantName: [required],
  mobileNumber: [required],
  code: [required]
}

const loginData = reactive({
  isShowPassword: false,
  captchaEnable: import.meta.env.VITE_APP_CAPTCHA_ENABLE,
  tenantEnable: import.meta.env.VITE_APP_TENANT_ENABLE,
  loginForm: {
    tenantName: defaultLoginTenant,
    username: import.meta.env.VITE_APP_DEFAULT_LOGIN_USERNAME || '',
    password: import.meta.env.VITE_APP_DEFAULT_LOGIN_PASSWORD || '',
    captchaVerification: '',
    rememberMe: false, // Default false and removed from UI
    mobileNumber: '',
    code: ''
  }
})

const smsVO = reactive({
  smsCode: {
    mobile: '',
    scene: 21
  },
  loginSms: {
    mobile: '',
    code: ''
  }
})

const mobileCodeTimer = ref(0)

const getSmsCode = async () => {
  await getTenantId()
  smsVO.smsCode.mobile = loginData.loginForm.mobileNumber
  if (!smsVO.smsCode.mobile) {
    message.error(t('login.mobileNumberPlaceholder'))
    return
  }
  await LoginApi.sendSmsCode(smsVO.smsCode).then(async () => {
    message.success(t('login.SmsSendMsg'))
    mobileCodeTimer.value = 60
    let msgTimer = setInterval(() => {
      mobileCodeTimer.value = mobileCodeTimer.value - 1
      if (mobileCodeTimer.value <= 0) {
        clearInterval(msgTimer)
      }
    }, 1000)
  })
}

// 获取验证码 (Account Login)
const getCode = async () => {
  try {
    await getTenantId()
  } catch {
    return
  }
  if (loginData.captchaEnable === 'false') {
    await handleLogin({})
  } else {
    verify.value.show()
  }
}

// 获取租户 ID（支持租户名称，或纯数字租户编号）
const getTenantId = async () => {
  if (loginData.tenantEnable !== 'true') {
    return
  }
  const tenantName = String(loginData.loginForm.tenantName || '').trim()
  if (!tenantName) {
    message.error(t('login.tenantNamePlaceholder'))
    throw new Error('tenant name empty')
  }
  // 纯数字按租户编号直接写入，避免把 ID 误当名称查询
  if (/^\d+$/.test(tenantName)) {
    authUtil.setTenantId(Number(tenantName))
    return
  }
  const res = await LoginApi.getTenantIdByName(tenantName)
  if (res == null || res === undefined) {
    message.error(t('login.tenantNameInvalid'))
    throw new Error('tenant not found')
  }
  authUtil.setTenantId(res)
}

// 记住我 - logic kept but UI removed, so it might just use default false
const getLoginFormCache = () => {
  const loginForm = authUtil.getLoginForm()
  if (loginForm) {
    loginData.loginForm = {
      ...loginData.loginForm,
      username: loginForm.username ? loginForm.username : loginData.loginForm.username,
      // password: loginForm.password ? loginForm.password : loginData.loginForm.password, // Don't autofill password if remember me is removed conceptually
      rememberMe: false,
      tenantName: loginForm.tenantName ? loginForm.tenantName : loginData.loginForm.tenantName
    }
  }
}

// 根据域名，获得租户信息
const getTenantByWebsite = async () => {
  if (loginData.tenantEnable === 'true') {
    const website = location.host
    const res = await LoginApi.getTenantByWebsite(website)
    if (res) {
      loginData.loginForm.tenantName = res.name
      authUtil.setTenantId(res.id)
    }
  }
}

const loading = ref()

// 账号登录
const handleLogin = async (params: any) => {
  loginLoading.value = true
  try {
    await getTenantId()
    const data = await validAccountForm()
    if (!data) return

    const loginDataLoginForm = { ...loginData.loginForm }
    loginDataLoginForm.captchaVerification = params.captchaVerification
    const res = await LoginApi.login(loginDataLoginForm)
    if (!res) return

    handleLoginSuccess(res, loginDataLoginForm)
  } catch {
    // 租户解析失败等业务错误已提示，避免继续登录
  } finally {
    loginLoading.value = false
  }
}

// 手机登录
const signInMobile = async () => {
  try {
    await getTenantId()
  } catch {
    return
  }
  const data = await validMobileForm()
  if (!data) return

  loginLoading.value = true
  smsVO.loginSms.mobile = loginData.loginForm.mobileNumber
  smsVO.loginSms.code = loginData.loginForm.code

  try {
    const res = await LoginApi.smsLogin(smsVO.loginSms)
    handleLoginSuccess(res, { rememberMe: false })
  } catch {
    // error handled by request interceptor
  } finally {
    loginLoading.value = false
  }
}

const handleLoginSuccess = async (token: any, _loginForm: any) => {
  loading.value = ElLoading.service({
    lock: true,
    text: '正在进入平台管理端…',
    background: 'rgba(0, 21, 41, 0.42)'
  })

  // Remember Me logic - effectively disabled or always false now
  authUtil.removeLoginForm()

  authUtil.setToken(token)
  if (!redirect.value) {
    redirect.value = '/'
  }
  if (redirect.value.indexOf('sso') !== -1) {
    window.location.href = window.location.href.replace('/login?redirect=', '')
  } else {
    await push({ path: redirect.value || permissionStore.addRouters[0].path })
  }
  loading.value.close()
}

watch(
  () => currentRoute.value,
  (route: RouteLocationNormalizedLoaded) => {
    redirect.value = route?.query?.redirect as string
  },
  {
    immediate: true
  }
)

onMounted(() => {
  getLoginFormCache()
  // 无缓存租户时回落默认编号 1，并提前写入请求头用的 tenant-id
  if (!loginData.loginForm.tenantName) {
    loginData.loginForm.tenantName = defaultLoginTenant
  }
  if (loginData.tenantEnable === 'true' && /^\d+$/.test(String(loginData.loginForm.tenantName))) {
    authUtil.setTenantId(Number(loginData.loginForm.tenantName))
  }
  getTenantByWebsite()
})
</script>

<style lang="scss" scoped>
:deep(.anticon) {
  &:hover {
    color: var(--el-color-primary) !important;
  }
}

.login-tabs {
  :deep(.el-tabs__nav-wrap::after) {
    height: 0;
  }

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }

  :deep(.el-tabs__item) {
    height: 44px;
    font-size: 15px;
    font-weight: 500;
    line-height: 44px;
  }
}

.login-form {
  :deep(.el-form-item) {
    margin-bottom: 18px;
  }
}

.login-sms-action {
  padding-left: 8px;
  font-size: 14px;
  font-weight: 500;
  line-height: 1;
  color: var(--el-color-primary);
  white-space: nowrap;
  cursor: pointer;
  user-select: none;

  &.is-disabled {
    color: var(--el-text-color-secondary);
    cursor: default;
  }
}
</style>
