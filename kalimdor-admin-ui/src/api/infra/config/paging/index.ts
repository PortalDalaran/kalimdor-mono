import { KalimdorEntityData } from '@/common/types'
import request from '@/config/axios'
import { VxeColumnPropTypes, VxeTableDefines } from 'vxe-table'

export const entity: KalimdorEntityData = {
  name: '分页查询配置',
  code: 'InfraConfigPaging',
  module: 'infra',
  modelVar: 'configPaging',
  routePath: 'config-paging'
}

/** 分页查询配置类型：1=系统模板，2=用户自定义 */
export enum ConfigPagingType {
  Template = 1,
  Custom = 2
}

export interface ConfigPagingVO {
  id?: number
  userId?: number
  userNickname?: string
  modelName?: string
  modelCode?: string
  type?: number
  configData?: string
}
export interface ConfigPagingPageReqVO {
  pageNo?: number
  pageSize?: number
  id?: number
  userId?: number
  userNickname?: string
  modelName?: string
  modelCode?: string
  type?: number
}

/** list 接口入参 */
export interface ConfigPagingListReqVO {
  type: ConfigPagingType
  modelCode?: string
  userId?: number
}

export interface ConfigPagingData {
  /** 是否展开搜索表单 */
  showQueryForm?: boolean
  /** 分页大小 */
  pageSize?: number
  /** usePageContext.bottomOffset */
  bottomOffset?: number
  /** usePageContext.minHeight */
  minHeight?: number
  /** 用户保留的可见列（按显示顺序） */
  storeData?: VxeTableDefines.CustomStoreData
  lockedFields?: string[]
}

export interface ConfigPagingColumn {
  column: string
  locked?: boolean
  width: number
  sortNumber: number
  visible: VxeColumnPropTypes.Visible
  fixed: VxeColumnPropTypes.Fixed
}
export interface UseConfigPagingOptions {
  /** 默认值合并到 state（覆盖内置默认） */
  defaults?: Partial<ConfigPagingData>
  /** 防抖时间，毫秒 */
  debounce?: number
}
// 分页查询配置查询
export const page = async (params: Record<string, any>) => {
  return await request.get({ url: `/infra/config-paging/page`, params })
}

// 分页查询配置列表
export const list = async (params: ConfigPagingListReqVO): Promise<ConfigPagingVO[]> => {
  return await request.get({ url: `/infra/config-paging/list`, params })
}

// 分页查询配置列表
export const simpleList = async (params): Promise<ConfigPagingVO[]> => {
  return await request.get({ url: `/infra/config-paging/simple-list`, params })
}

// 分页查询配置详情
export const detail = async (id: number): Promise<ConfigPagingVO> => {
  return await request.get({ url: `/infra/config-paging/get?id=` + id })
}

// 新增分页查询配置查询
export const create = async (data: ConfigPagingVO) => {
  return await request.post({ url: `/infra/config-paging/create`, data })
}

// 修改分页查询配置查询
export const update = async (data: ConfigPagingVO) => {
  return await request.put({ url: `/infra/config-paging/update`, data })
}

// 删除分页查询配置查询
export const remove = async (id: number) => {
  return await request.delete({ url: `/infra/config-paging/delete?id=` + id })
}

// 删除分页查询配置查询
export const removeBatch = async (params) => {
  return await request.delete({ url: `/infra/config-paging/deleteBatch`, params })
}

// 新增分页查询配置查询
export const saveCustom = async (data: ConfigPagingVO) => {
  return await request.put({ url: `/infra/config-paging/save-custom`, data })
}
