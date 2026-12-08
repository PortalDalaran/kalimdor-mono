import type { ImportExcelDataType } from './types'

/** 导入 API 接口定义（与业务模块 `importExcel` 上传接口一致） */
export interface ImportExcelApi {
  importExcel: (data: FormData) => Promise<{
    data: {
      insertSuccess: Array<{ index: number; value: string }>
      updateSuccess: Array<{ index: number; value: string }>
      failures: Array<{ index: number; value: string }>
    }
  }>
}

/** 成功回调函数类型 */
type SuccessCallback = () => void

/**
 * 缺省导入提交处理函数
 *
 * 该函数自身不会抛出异常：失败时会弹出错误提示，调用方可通过 `await` + `finally`
 * 在请求结束后释放 ImportExcel 的 loading 状态。
 */
export const defaultHandleImportSubmit = async (
  fileData: ImportExcelDataType,
  modelApi: ImportExcelApi,
  successCallback: SuccessCallback
): Promise<void> => {
  const message = useMessage()
  const { t } = useI18n()

  if (!fileData.file?.raw) {
    message.error(t('importExcel.fileFormatError'))
    return
  }

  const formBody = new FormData()
  formBody.append('file', fileData.file.raw)
  formBody.append('mode', fileData.mode ?? 'auto')

  try {
    const { data } = await modelApi.importExcel(formBody)
    const { insertSuccess, updateSuccess, failures } = data

    const summaryParts: string[] = []
    if (insertSuccess.length > 0) {
      summaryParts.push(t('importExcel.insertSuccess', { count: insertSuccess.length }))
    }
    if (updateSuccess.length > 0) {
      summaryParts.push(t('importExcel.updateSuccess', { count: updateSuccess.length }))
    }
    if (failures.length > 0) {
      summaryParts.push(t('importExcel.failuresCount', { count: failures.length }))
    }

    if (failures.length > 0) {
      const detail = failures
        .map((fail) => {
          const line = t('importExcel.failureLine', {
            index: fail.index,
            value: escapeHtml(String(fail.value ?? ''))
          })
          return `<p>${line}</p>`
        })
        .join('')
      message.alertHtml(`<div>${summaryParts.join('')}</div>${detail}`)
    } else if (summaryParts.length > 0) {
      message.alert(summaryParts.join(''))
    }

    successCallback()
  } catch (err: unknown) {
    console.error('[ImportExcel] import failed:', err)
    message.error(t('importExcel.importFailed'))
  }
}

const escapeHtml = (input: string): string =>
  input
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
