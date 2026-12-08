/**
 * 示例内容 API（金样例，新功能请照此抄）
 */
const { request } = require('../utils/request');

export interface SampleItemVO {
  id: number;
  title: string;
  summary?: string;
  content?: string;
  coverUrl?: string;
}

/** 已发布列表 */
export function getSampleItemList(limit: number = 20): Promise<SampleItemVO[]> {
  return request({ url: '/sample/item/list?limit=' + limit, method: 'GET' });
}

/** 详情 */
export function getSampleItemDetail(id: number): Promise<SampleItemVO> {
  return request({ url: '/sample/item/get?id=' + id, method: 'GET' });
}

module.exports = { getSampleItemList, getSampleItemDetail };
