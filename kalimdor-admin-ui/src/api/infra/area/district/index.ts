import request from '@/config/axios'
/** 前端实体元数据 */
export const entity = {
  name: '行政区划',
  code: 'InfraAreaDistrict',
  module: 'infra',
  modelVar: 'areaDistrict',
  routePath: 'area-district'
}
export interface AreaDistrictVO {
  id?: number
  parentId?: number
  abbr?: string
  name?: string
  code?: string
  zoneCode?: string
  statsCode?: string
  townCode?: string
  postcode?: string
  spell?: string
  initial?: string
  logogram?: string
  englishName?: string
  latitude?: number
  longitude?: number
  hasChild?: boolean
  deep?: number
}

export interface AreaDistrictPageReqVO {
  pageNo?: number
  pageSize?: number
  parentId?: number
  abbr?: string
  name?: string
  code?: string
  zoneCode?: string
  statsCode?: string
  townCode?: string
  postcode?: string
  spell?: string
  initial?: string
  logogram?: string
  englishName?: string
  latitude?: number
  longitude?: number
  hasChild?: boolean
  deep?: number
  createTime?: string[]
}

// 分页行政区划
export const page = async (params) => {
  return await request.get({ url: `/infra/area-district/page`, params })
}

// 查询行政区划列表
export const list = async (params): Promise<AreaDistrictVO[]> => {
  return await request.get({ url: `/infra/area-district/list`, params })
}

// 查询行政区划列表
export const simpleList = async (params): Promise<AreaDistrictVO[]> => {
  return await request.get({ url: `/infra/area-district/simple-list`, params })
}

// 查询行政区划详情
export const detail = async (id: number): Promise<AreaDistrictVO> => {
  return await request.get({ url: `/infra/area-district/get?id=` + id })
}

// 新增行政区划
export const create = async (data: AreaDistrictVO) => {
  return await request.post({ url: `/infra/area-district/create`, data })
}

// 修改行政区划
export const update = async (data: AreaDistrictVO) => {
  return await request.put({ url: `/infra/area-district/update`, data })
}

// 删除行政区划
export const remove = async (id: number) => {
  return await request.delete({ url: `/infra/area-district/delete?id=` + id })
}

// 删除行政区划
export const removeBatch = async (params) => {
  return await request.delete({ url: `/infra/area-district/deleteBatch`, params })
}
