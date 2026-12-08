import {
  computed,
  onMounted,
  onUnmounted,
  onActivated,
  reactive,
  ref,
  unref,
  watch,
  nextTick
} from 'vue'
import type { MaybeRef } from 'vue'
import { useElementSize, useWindowSize } from '@vueuse/core'

export type UsePageConfigMode = 'rectTop' | 'headerAndAnchorHeight'

export interface UsePageConfigOptions {
  // —— 自动高度（原 useAutoHeight）——
  mode?: UsePageConfigMode
  baseOffset?: MaybeRef<number>
  bottomOffset?: MaybeRef<number>
  extraOffset?: MaybeRef<number>
  minHeight?: MaybeRef<number>
  useEl?: boolean
  // —— 分页配置（原 usePageConfig）——
  pageSize?: number
  // —— UI 状态（原 usePageUI）——
  showQueryForm?: boolean
}

export const usePageConfig = (anchorRef: any, options: UsePageConfigOptions = {}) => {
  const {
    mode = 'rectTop',
    baseOffset = 88 + 40,
    bottomOffset = 60,
    extraOffset = 0,
    minHeight = 200,
    useEl = true,
    pageSize = 15,
    showQueryForm = false
  } = options

  // pageConfig.bottomOffset / minHeight 作为自动高度的唯一来源，避免双写
  const pageConfig = reactive({
    pageSize,
    bottomOffset: unref(bottomOffset),
    minHeight: unref(minHeight),
    pageConfigLoading: false,
    removeBatchBtnDisabled: true,
    showQueryForm
  })

  const toggleQueryForm = () => {
    pageConfig.showQueryForm = !pageConfig.showQueryForm
  }

  const { height: windowHeight } = useWindowSize()
  const anchorEl = computed(() => {
    const refVal = unref(anchorRef)
    if (!refVal) {
      return undefined
    }
    return useEl ? refVal.$el : refVal
  })
  const { height: anchorHeight, width: anchorWidth } = useElementSize(anchorEl)

  const anchorTop = ref<number>(0)

  const calcHeight = () => {
    const el = anchorEl.value as HTMLElement | undefined
    if (!el) {
      return
    }
    anchorTop.value = el.getBoundingClientRect().top
  }

  // 当元素尺寸发生变化时（如侧边栏折叠导致宽度变化），也需要重新计算高度
  watch([anchorHeight, anchorWidth], () => {
    calcHeight()
  })

  onMounted(() => {
    calcHeight()
    setTimeout(calcHeight, 300)
    window.addEventListener('resize', calcHeight)
    window.addEventListener('scroll', calcHeight, true)
  })

  onUnmounted(() => {
    window.removeEventListener('resize', calcHeight)
    window.removeEventListener('scroll', calcHeight, true)
  })

  onActivated(() => {
    // 延迟计算以等待可能的过渡动画或DOM更新完成
    nextTick(() => {
      calcHeight()
      setTimeout(calcHeight, 300)
    })
  })

  watch(
    () => pageConfig.showQueryForm,
    () => {
      nextTick(() => {
        calcHeight()
        setTimeout(calcHeight, 300)
      })
    }
  )

  watch(anchorEl, () => calcHeight(), { flush: 'post' })

  const heightNumber = computed(() => {
    const _baseOffset = unref(baseOffset)
    const _extraOffset = unref(extraOffset)
    // 改读 pageConfig，使其响应 setPageSize 等场景下的动态调整
    const _bottomOffset = pageConfig.bottomOffset
    const _minHeight = pageConfig.minHeight
    if (mode === 'headerAndAnchorHeight') {
      const h = windowHeight.value - _baseOffset - (anchorHeight.value || 0) - _extraOffset
      return Math.max(h, _minHeight)
    }
    const h = windowHeight.value - anchorTop.value - _bottomOffset - _extraOffset
    return Math.max(h, _minHeight)
  })

  const height = computed(() => `${heightNumber.value}px`)

  return {
    height,
    heightNumber,
    calcHeight,
    pageConfig,
    toggleQueryForm
  }
}
