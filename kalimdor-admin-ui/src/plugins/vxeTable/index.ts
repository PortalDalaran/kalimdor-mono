import type { App } from 'vue'
import { watch } from 'vue'
import 'xe-utils'
import XEUtils from 'xe-utils'
import {
  VxeUI,
  VxeAlert,
  VxeAnchor,
  VxeAnchorLink,
  VxeAvatar,
  VxeBadge,
  VxeBreadcrumb,
  VxeBreadcrumbItem,
  VxeButton,
  VxeButtonGroup,
  VxeCalendar,
  VxeCard,
  VxeCarousel,
  VxeCarouselItem,
  VxeCheckbox,
  VxeCheckboxButton,
  VxeCheckboxGroup,
  VxeCol,
  VxeCollapse,
  VxeCollapsePane,
  VxeColorPicker,
  VxeCountdown,
  VxeDatePanel,
  VxeDatePicker,
  VxeDateRangePicker,
  VxeDrawer,
  VxeEmpty,
  VxeForm,
  VxeFormGroup,
  VxeFormItem,
  VxeIcon,
  VxeIconPicker,
  VxeImage,
  VxeImageGroup,
  VxeImagePreview,
  VxeInput,
  VxeLayoutAside,
  VxeLayoutBody,
  VxeLayoutContainer,
  VxeLayoutFooter,
  VxeLayoutHeader,
  VxeLink,
  VxeList,
  VxeLoading,
  VxeMenu,
  VxeModal,
  VxeNoticeBar,
  VxeNumberInput,
  VxeOptgroup,
  VxeOption,
  VxePager,
  VxePasswordInput,
  VxePrintPageBreak,
  VxePrint,
  VxePulldown,
  VxeRadio,
  VxeRadioButton,
  VxeRadioGroup,
  VxeRate,
  VxeResult,
  VxeRow,
  VxeSelect,
  VxeSlider,
  VxeSteps,
  VxeSwitch,
  VxeTabPane,
  VxeTableSelect,
  VxeTabs,
  VxeTag,
  VxeTextEllipsis,
  VxeText,
  VxeTextarea,
  VxeTip,
  VxeTooltip,
  VxeTree,
  VxeTreeSelect,
  VxeUpload,
  VxeWatermark
} from 'vxe-pc-ui'

import { VxeTable, VxeColumn, VxeColgroup, VxeGrid, VxeToolbar } from 'vxe-table'
// 按需加载改写成子路径后，不会执行 vxe-table 聚合入口；tableVersion 只在 vxe-ui 入口写入
import 'vxe-table/es/vxe-ui/index.js'
import VxeUIPluginExportXLSX from '@vxe-ui/plugin-export-xlsx'
import ExcelJS from 'exceljs'
// 导入主题变量，也可以重写主题变量
import 'vxe-pc-ui/styles/cssvar.scss'
import 'vxe-table/styles/cssvar.scss'

// 导入默认的语言
import zhCN from 'vxe-pc-ui/lib/language/zh-CN'

import { useAppStore } from '@/store/modules/app'
import { CustomValidatorRule } from '@/components/VxeTable'

export const setupVxeTable = (app: App<Element>) => {
  // vxe-pc-ui 的全局 i18n 需要通过 setI18n / setLanguage 注册语言包与当前语言
  // （不要在 app.use(VxeUI, { i18n }) 里传语言对象，否则会触发 i18n 不是函数）
  VxeUI.setI18n('zh-CN', zhCN)
  VxeUI.setLanguage('zh-CN')
  VxeUI.use(VxeUIPluginExportXLSX, {
    ExcelJS
  })
  const appStore = useAppStore()

  // 同步暗黑模式：vxe 有自己的 theme，需要显式切换
  watch(
    () => appStore.getIsDark,
    (isDark) => {
      VxeUI.setTheme(isDark ? 'dark' : 'light')
    },
    { immediate: true }
  )

  // 同步主题色：vxe-table 的主色主要使用 --vxe-ui-font-primary-color
  watch(
    () => appStore.getTheme.elColorPrimary,
    (primary) => {
      if (primary) {
        document.documentElement.style.setProperty('--vxe-ui-font-primary-color', primary)
      }
    },
    { immediate: true }
  )

  app.use(lazyVxeUI)
  app.use(lazyVxeTable)
  loadVxeTableFormatter()
  loadVxeTableValidator()
  initConfig()
}

function lazyVxeUI(app) {
  app.use(VxeAlert)
  app.use(VxeAnchor)
  app.use(VxeAnchorLink)
  app.use(VxeAvatar)
  app.use(VxeBadge)
  app.use(VxeBreadcrumb)
  app.use(VxeBreadcrumbItem)
  app.use(VxeButton)
  app.use(VxeButtonGroup)
  app.use(VxeCalendar)
  app.use(VxeCard)
  app.use(VxeCarousel)
  app.use(VxeCarouselItem)
  app.use(VxeCheckbox)
  app.use(VxeCheckboxButton)
  app.use(VxeCheckboxGroup)
  app.use(VxeCol)
  app.use(VxeCollapse)
  app.use(VxeCollapsePane)
  app.use(VxeColorPicker)
  app.use(VxeCountdown)
  app.use(VxeDatePanel)
  app.use(VxeDatePicker)
  app.use(VxeDateRangePicker)
  app.use(VxeDrawer)
  app.use(VxeEmpty)
  app.use(VxeForm)
  app.use(VxeFormGroup)
  app.use(VxeFormItem)
  app.use(VxeIcon)
  app.use(VxeIconPicker)
  app.use(VxeImage)
  app.use(VxeImageGroup)
  app.use(VxeImagePreview)
  app.use(VxeInput)
  app.use(VxeLayoutAside)
  app.use(VxeLayoutBody)
  app.use(VxeLayoutContainer)
  app.use(VxeLayoutFooter)
  app.use(VxeLayoutHeader)
  app.use(VxeLink)
  app.use(VxeList)
  app.use(VxeLoading)
  app.use(VxeMenu)
  app.use(VxeModal)
  app.use(VxeNoticeBar)
  app.use(VxeNumberInput)
  app.use(VxeOptgroup)
  app.use(VxeOption)
  app.use(VxePager)
  app.use(VxePasswordInput)
  app.use(VxePrintPageBreak)
  app.use(VxePrint)
  app.use(VxePulldown)
  app.use(VxeRadio)
  app.use(VxeRadioButton)
  app.use(VxeRadioGroup)
  app.use(VxeRate)
  app.use(VxeResult)
  app.use(VxeRow)
  app.use(VxeSelect)
  app.use(VxeSlider)
  app.use(VxeSteps)
  app.use(VxeSwitch)
  app.use(VxeTabPane)
  app.use(VxeTableSelect)
  app.use(VxeTabs)
  app.use(VxeTag)
  app.use(VxeTextEllipsis)
  app.use(VxeText)
  app.use(VxeTextarea)
  app.use(VxeTip)
  app.use(VxeTooltip)
  app.use(VxeTree)
  app.use(VxeTreeSelect)
  app.use(VxeUpload)
  app.use(VxeWatermark)
}

function lazyVxeTable(app) {
  app.use(VxeTable)
  app.use(VxeColumn)
  app.use(VxeColgroup)
  app.use(VxeGrid)
  app.use(VxeToolbar)
}

function loadVxeTableValidator() {
  VxeUI.validators.add('validateDecimal', {
    tableCellValidatorMethod({ cellValue, rule }) {
      const customRule = rule as CustomValidatorRule<any>
      return new Promise((resolve, reject) => {
        if (!customRule.precision || !customRule.scale) {
          return reject(new Error('整数和小数位数不能为空'))
        }
        if (cellValue === undefined || cellValue === null || cellValue === '') {
          return resolve('')
        } else {
          const reg = new RegExp(
            `^[1-9]\\d{0,${customRule.precision! - customRule.scale! - 1}}(\\.\\d{1,${customRule.scale}})?$|^0(\\.\\d{1,${customRule.scale}})?$`
          )
          if (reg.test(cellValue)) {
            resolve(cellValue)
          } else {
            reject(new Error(customRule.content!))
          }
        }
      })
    }
  })
  VxeUI.validators.add('validateInteger', {
    tableCellValidatorMethod({ cellValue, rule }) {
      return new Promise((resolve, reject) => {
        if (cellValue === undefined || cellValue === null || cellValue === '') {
          return resolve('')
        } else {
          const reg = /^(0|[1-9]\d*)$/
          if (reg.test(cellValue)) {
            resolve(cellValue)
          } else {
            reject(new Error(rule.content!))
          }
        }
      })
    }
  })
}
function loadVxeTableFormatter() {
  // 式化日期，默认 yyyy-MM-dd HH:mm:ss
  VxeUI.formats.add('formatDate', {
    tableCellFormatMethod({ cellValue }, format?: string) {
      return XEUtils.toDateString(cellValue, format || 'yyyy-MM-dd HH:mm:ss')
    }
  })

  // 四舍五入金额，每隔3位逗号分隔，默认2位数
  VxeUI.formats.add('formatAmount', {
    tableCellFormatMethod({ cellValue }, digits = 2) {
      if ((cellValue ?? '') === '') {
        return ''
      }
      return XEUtils.commafy(XEUtils.toNumber(cellValue), { digits })
    },
    tableFooterCellFormatMethod({ itemValue }, digits = 2) {
      if ((itemValue ?? '') === '') {
        return ''
      }
      return XEUtils.commafy(XEUtils.toNumber(itemValue), { digits })
    }
  })

  // 格式化银行卡，默认每4位空格隔开
  VxeUI.formats.add('formatBankcard', {
    tableCellFormatMethod({ cellValue }) {
      return XEUtils.commafy(XEUtils.toValueString(cellValue), { spaceNumber: 4, separator: ' ' })
    }
  })

  // 向下舍入,默认两位数
  VxeUI.formats.add('formatCutNumber', {
    tableCellFormatMethod({ cellValue }, digits = 2) {
      return XEUtils.toFixed(XEUtils.floor(cellValue, digits), digits)
    },
    tableFooterCellFormatMethod({ itemValue }, digits = 2) {
      return XEUtils.toFixed(XEUtils.floor(itemValue, digits), digits)
    }
  })

  // 四舍五入,默认两位数
  VxeUI.formats.add('formatFixedNumber', {
    tableCellFormatMethod({ cellValue }, digits = 2) {
      return XEUtils.toFixed(XEUtils.round(cellValue, digits), digits)
    },
    tableFooterCellFormatMethod({ itemValue }, digits = 2) {
      return XEUtils.toFixed(XEUtils.round(itemValue, digits), digits)
    }
  })

  // 格式化性别
  VxeUI.formats.add('formatSex', {
    tableCellFormatMethod({ cellValue }) {
      if (typeof cellValue === 'boolean') {
        return cellValue ? '男' : '女'
      } else {
        return cellValue ? (cellValue + '' === '1' ? '男' : '女') : ''
      }
    }
  })
  // 格式化布尔值
  VxeUI.formats.add('formatBoolean', {
    tableCellFormatMethod({ cellValue }) {
      return cellValue ? (cellValue === true ? '是' : '否') : ''
    }
  })

  // 格式化布尔值
  VxeUI.formats.add('formatEntity', {
    tableCellFormatMethod({ cellValue }, attrName) {
      return cellValue && cellValue[attrName] ? cellValue[attrName] : ''
    }
  })
}

function initConfig() {
  VxeUI.setConfig({
    // size: null, // 全局尺寸
    // zIndex: 999, // 全局 zIndex 起始值，如果项目的的 z-index 样式值过大时就需要跟随设置更大，避免被遮挡；新版本可以使用 dom-zindex 共享配置
    // version: 1, // 版本号，对于某些带数据缓存的功能有用到，上升版本号可以用于重置数据

    emptyCell: '　',

    grid: {
      //是否带有边框:default（默认）, full（完整边框）, outer（外边框）, inner（内边框）, none（无边框）
      border: 'full',
      stripe: true,
      showOverflow: true,
      height: 560,
      autoResize: true,
      // 启用原始数据追踪，用于 revertData / 判断行修改状态
      keepSource: true,
      align: 'left',
      headerAlign: 'center',
      footerAlign: 'left',
      mouseConfig: {
        // selected: true
      },
      rowConfig: {
        //当鼠标移到行时，是否要高亮当前行
        isCurrent: true,
        //当鼠标点击行时，是否要高亮当前行
        isHover: true,
        keyField: 'id'
      },
      currentRowConfig: {
        isFollowSelected: true
      },
      columnConfig: {
        //	每一列是否启用列宽调整
        resizable: true,
        isCurrent: true,
        isHover: true
      },
      currentColumnConfig: {
        trigger: 'cell',
        isFollowSelected: true
      },
      keyboardConfig: {
        isArrow: true,
        isEnter: true,
        isTab: true,
        isDel: true
      },
      formConfig: {
        enabled: true
      },
      //复选框配置项
      checkboxConfig: {
        //复选框显示的字段名，可以直接显示在复选框中
        labelField: '',
        //是否保留勾选状态，对于某些场景可能会用到，比如数据被刷新之后还保留之前选中的状态（需要有 row-id）
        reserve: true,
        //高亮勾选行
        highlight: true
      },

      pagerConfig: {
        pageSize: 15,
        pageSizes: [10, 20, 50, 100],
        layouts: [
          'PrevJump',
          'PrevPage',
          'JumpNumber',
          'NextPage',
          'NextJump',
          'Sizes',
          'FullJump',
          'Total'
        ]
      },
      toolbarConfig: {
        enabled: true,
        // perfect: false
        slots: {
          buttons: 'toolbarButtons'
        },
        tools: [
          { code: 'search', icon: 'vxe-icon-search', title: '筛选', circle: true },
          { code: 'zoom', icon: 'vxe-icon-fullscreen', title: '全屏', circle: true },
          { code: 'refresh', icon: 'vxe-icon-refresh', title: '刷新', circle: true },
          { code: 'custom', icon: 'vxe-icon-custom-column', title: '列设置', circle: true }
        ]
      },
      editConfig: {
        //是否开始编辑功能  inTable模式要修改这里为true，其它为false
        enabled: false,
        trigger: 'dblclick',
        mode: 'row',
        showStatus: true,
        autoClear: false
      },
      sortConfig: {
        //触发方式（注：当多种功能重叠时，会同时触发） default（点击按钮触发）cell（点击表头触发）
        trigger: 'cell',
        multiple: true,
        //所有列是否使用服务端排序，如果设置为 true 则不会对数据进行处理
        remote: true,
        // 需要开启才能渲染 sort 插槽（自定义排序按钮）
        showIcon: true,
        chronological: true //只对 multiple 有效，是否按照先后触发顺序进行排序
      },
      filterConfig: {
        //所有列是否使用服务端筛选，如果设置为 true 则不会对数据进行处理
        remote: true
      },
      exportConfig: {
        filename: 'exportName',
        sheetName: 'Sheet1',
        //是否需要表尾
        isFooter: false,

        //是否服务端导出
        remote: true,
        //可选文件类型列表
        types: ['csv', 'xlsx'],
        modes: ['current', 'selected', 'all']
      },
      proxyConfig: {
        enabled: true,
        autoLoad: true,
        showLoading: true,
        showResponseMsg: true,
        showActionMsg: true,
        response: {
          list: null,
          result: 'list',
          total: 'total',
          message: 'message'
        }
      }
    }
  })
}
