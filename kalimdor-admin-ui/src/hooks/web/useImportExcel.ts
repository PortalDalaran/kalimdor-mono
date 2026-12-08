import { computed, type ComputedRef, type Ref, unref } from 'vue'

import {
  defaultHandleImportSubmit,
  type ImportExcelApi,
  type ImportExcelDataType,
  type ImportExcelOptions
} from '@/components/ImportExcel/'

import download from '@/utils/download'

/** 含模板下载的模块 API（与参数配置等业务模块一致） */
export interface ImportExcelModuleApi extends ImportExcelApi {
  /** 一般为 `request.download` 返回的文件数据，运行时多为 Blob */
  importExcelTemplate: () => Promise<unknown>
}

export interface UseImportExcelOptions {
  /** 导入成功并关闭弹窗后调用（如刷新列表） */
  afterImport?: () => void
  /** 下载模板时的文件名 */
  templateFileName?: string
}

/** ImportExcel 组件暴露的方法（与 defineExpose 一致） */
export type ImportExcelInstance = {
  show: () => void
  close: () => void
  hideLoading: () => void
}

/**
 * 封装 ImportExcel 弹窗：打开、提交（含 hideLoading）、下载模板。
 *
 * @param importExcelRef 与模板中 `ref="xxx"` 同名的组件实例引用，建议使用 `useTemplateRef<ImportExcelInstance>('xxx')`
 * @param modelApi 含 importExcel、importExcelTemplate 的模块 API
 * @param excelOptions 传给组件的 options（可为 Ref / ComputedRef，便于标题等随实体变化）
 * @param hookOptions 成功回调与模板文件名
 */
export function useImportExcel(
  importExcelRef: Ref<ImportExcelInstance | null | undefined>,
  modelApi: ImportExcelModuleApi,
  excelOptions:
    | Partial<ImportExcelOptions>
    | Ref<Partial<ImportExcelOptions>>
    | ComputedRef<Partial<ImportExcelOptions>>,
  hookOptions?: UseImportExcelOptions
) {
  const importOptions = computed<Partial<ImportExcelOptions>>(() => ({
    ...unref(excelOptions)
  }))

  const showImport = () => {
    importExcelRef.value?.show()
  }

  const handleImportSubmit = async (fileData: ImportExcelDataType) => {
    try {
      await defaultHandleImportSubmit(fileData, modelApi, () => {
        importExcelRef.value?.close()
        hookOptions?.afterImport?.()
      })
    } finally {
      importExcelRef.value?.hideLoading()
    }
  }

  const handleImportTemplate = async () => {
    const data = await modelApi.importExcelTemplate()
    const fileName = hookOptions?.templateFileName ?? 'import-template.xlsx'
    download.excel(data as Blob, fileName)
  }

  return {
    importOptions,
    showImport,
    handleImportSubmit,
    handleImportTemplate
  }
}
