import request from '@/config/axios'
/** 前端实体元数据 */
export const entity = {
  name: '街道社区',
  code: 'InfraAreaStreet',
  module: 'infra',
  modelVar: 'areaStreet',
  routePath: 'area-street'
}
export interface AreaStreetVO {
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

export interface AreaStreetPageReqVO {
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

// 分页街道社区
export const page = async (params) => {
  return await request.get({ url: `/infra/area-street/page`, params })
}

// 查询街道社区列表
export const list = async (params): Promise<AreaStreetVO[]> => {
  return await request.get({ url: `/infra/area-street/list`, params })
}

// 查询街道社区列表
export const simpleList = async (params): Promise<AreaStreetVO[]> => {
  return await request.get({ url: `/infra/area-street/simple-list`, params })
}

// 查询街道社区详情
export const detail = async (id: number): Promise<AreaStreetVO> => {
  return await request.get({ url: `/infra/area-street/get?id=` + id })
}

// 新增街道社区
export const create = async (data: AreaStreetVO) => {
  return await request.post({ url: `/infra/area-street/create`, data })
}

// 修改街道社区
export const update = async (data: AreaStreetVO) => {
  return await request.put({ url: `/infra/area-street/update`, data })
}

// 删除街道社区
export const remove = async (id: number) => {
  return await request.delete({ url: `/infra/area-street/delete?id=` + id })
}

// 删除街道社区
export const removeBatch = async (params) => {
  return await request.delete({ url: `/infra/area-street/deleteBatch`, params })
}
