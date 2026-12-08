import request from '@/config/axios'
export const entity = {
  name: '参数配置',
  code: 'InfraConfigParameter',
  module: 'infra',
  modelVar: 'configParameter',
  routePath: 'config-parameter'
}
export interface ConfigParameterVO {
  id?: number
  category?: string
  type?: number
  name?: string
  configKey?: string
  value?: string
  visible?: boolean
  remark?: string
}

export interface ConfigParameterPageReqVO {
  pageNo?: number
  pageSize?: number
  category?: string
  type?: number
  name?: string
  configKey?: string
  value?: string
  visible?: boolean
  remark?: string
  createTime?: string
  createTimeBet?: string[]
}

// 分页参数配置
export const page = async (params) => {
  return await request.get({ url: `/infra/config-parameter/page`, params })
}

// 查询参数配置列表
export const list = async (params): Promise<ConfigParameterVO[]> => {
  return await request.get({ url: `/infra/config-parameter/list`, params })
}

// 查询参数配置列表
export const simpleList = async (params): Promise<ConfigParameterVO[]> => {
  return await request.get({ url: `/infra/config-parameter/simple-list`, params })
}

// 查询参数配置详情
export const detail = async (id: number): Promise<ConfigParameterVO> => {
  return await request.get({ url: `/infra/config-parameter/get?id=` + id })
}

export const getConfigByKey = async (key: string): Promise<string> => {
  return await request.get({ url: `/infra/config-parameter/get-config-by-key?key=` + key })
}
// 新增参数配置
export const create = async (data: ConfigParameterVO) => {
  return await request.post({ url: `/infra/config-parameter/create`, data })
}

// 修改参数配置
export const update = async (data: ConfigParameterVO) => {
  return await request.put({ url: `/infra/config-parameter/update`, data })
}

// 删除参数配置
export const remove = async (id: number) => {
  return await request.delete({ url: `/infra/config-parameter/delete?id=` + id })
}

// 删除参数配置
export const removeBatch = async (params) => {
  return await request.delete({ url: `/infra/config-parameter/deleteBatch`, params })
}

// 导出参数配置 Excel
export const exportExcel = async (params) => {
  return await request.download({ url: `/infra/config-parameter/export-excel`, params })
}

// 导入模版下载参数配置 Excel
export const importExcelTemplate = async () => {
  return await request.download({ url: `/infra/config-parameter/import-excel-template` })
}

// 导入参数配置 Excel
export const importExcel = async (data) => {
  return await request.upload({ url: `/infra/config-parameter/import-excel`, data: data })
}
