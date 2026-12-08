import request from '@/config/axios'

export interface SampleItemVO {
  id?: number
  title: string
  summary?: string
  content?: string
  coverUrl?: string
  sort?: number
  status: number
  createTime?: Date
}

// 实体名（codegen / useCrudSchemas 约定）
export const entity = 'SampleItem'

/** 分页查询示例内容 */
export const getSampleItemPage = (params: PageParam) => {
  return request.get({ url: '/sample/item/page', params })
}

/** 查询示例内容详情 */
export const getSampleItem = (id: number) => {
  return request.get({ url: '/sample/item/get?id=' + id })
}

/** 新增示例内容 */
export const createSampleItem = (data: SampleItemVO) => {
  return request.post({ url: '/sample/item/create', data })
}

/** 修改示例内容 */
export const updateSampleItem = (data: SampleItemVO) => {
  return request.put({ url: '/sample/item/update', data })
}

/** 删除示例内容 */
export const deleteSampleItem = (id: number) => {
  return request.delete({ url: '/sample/item/delete?id=' + id })
}
