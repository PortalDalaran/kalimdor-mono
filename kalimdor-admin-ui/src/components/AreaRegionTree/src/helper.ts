import type { AreaDistrictVO } from '@/api/infra/area/district'
import type { AreaStreetVO } from '@/api/infra/area/street'
import { handleTree } from '@/utils/tree'

export type AreaRegionTreeLevel = 3 | 4 | 5
export type AreaRegionTreeValue = Array<string | number>
export type AreaRegionLabelMode = 'name' | 'abbr'

export interface AreaRegionTreeNode {
  id?: number
  parentId?: number
  label: string
  value: string | number
  code?: string
  deep: number
  leaf: boolean
  loaded?: boolean
  disabled?: boolean
  children?: AreaRegionTreeNode[]
  raw?: AreaDistrictVO | AreaStreetVO
  /** 搜索建议里的命中节点，只挂在临时选项树上 */
  searchHit?: boolean
  /** 命中节点在当前可选层级下是否还有下级 */
  searchHasChild?: boolean
}

/** 级联建议文本的分隔符，需与组件 separator 一致 */
export const AREA_CASCADER_SEPARATOR = ' / '

const AREA_SEARCH_LIMIT = 20

export interface AreaRegionSearchHit {
  /** 从省到命中节点 */
  nodes: AreaRegionTreeNode[]
  /** 还有下级时点击建议项会展开，而不是直接选中 */
  hasChild: boolean
  /** 建议列表展示文本 */
  pathLabel: string
}

export interface AreaRegionValueObject {
  provinceCode?: string
  provinceName?: string
  provinceAbbr?: string
  cityCode?: string
  cityName?: string
  cityAbbr?: string
  districtCode?: string
  districtName?: string
  districtAbbr?: string
  streetCode?: string
  streetName?: string
  streetAbbr?: string
  communityCode?: string
  communityName?: string
  communityAbbr?: string
}

type AreaParentNode = Pick<
  AreaRegionTreeNode,
  'id' | 'code' | 'value' | 'deep' | 'children' | 'loaded'
>

const DISTRICT_MAX_DEEP = 3

export const normalizeAreaValue = (value?: AreaRegionTreeValue | null): AreaRegionTreeValue => {
  if (!Array.isArray(value)) {
    return []
  }
  return value.filter((item) => item !== undefined && item !== null && item !== '')
}

export const buildAreaValueObject = (value: AreaRegionTreeValue): AreaRegionValueObject => {
  const [provinceCode, cityCode, districtCode, streetCode, communityCode] =
    normalizeAreaValue(value)

  return {
    provinceCode: toOptionalString(provinceCode),
    cityCode: toOptionalString(cityCode),
    districtCode: toOptionalString(districtCode),
    streetCode: toOptionalString(streetCode),
    communityCode: toOptionalString(communityCode)
  }
}

export const buildAreaDetailObject = (
  tree: AreaRegionTreeNode[],
  value: AreaRegionTreeValue
): AreaRegionValueObject => {
  const base = buildAreaValueObject(value)
  const [provinceNode, cityNode, districtNode, streetNode, communityNode] = findNodesByPath(
    tree,
    value
  )

  return {
    ...base,
    provinceName: getNodeName(provinceNode),
    provinceAbbr: getNodeAbbr(provinceNode),
    cityName: getNodeName(cityNode),
    cityAbbr: getNodeAbbr(cityNode),
    districtName: getNodeName(districtNode),
    districtAbbr: getNodeAbbr(districtNode),
    streetName: getNodeName(streetNode),
    streetAbbr: getNodeAbbr(streetNode),
    communityName: getNodeName(communityNode),
    communityAbbr: getNodeAbbr(communityNode)
  }
}

/**
 * 将省市区平铺列表转换为树结构。
 * 这里仅处理 1-3 级区划，4/5 级街道社区通过组件懒加载补齐。
 */
export const buildDistrictTree = (
  districtList: AreaDistrictVO[],
  level: AreaRegionTreeLevel,
  labelMode: AreaRegionLabelMode = 'name'
): AreaRegionTreeNode[] => {
  const sourceList = [...districtList]
    .filter((item) => Number(item.deep || 0) <= DISTRICT_MAX_DEEP)
    .sort((left, right) => String(left.code || '').localeCompare(String(right.code || '')))
    .map((item) => mapDistrictNode(item, level, labelMode))

  /**
   * `handleTree` 默认使用 `id/parentId` 构建树：
   * - 将 `parentId` 作为分组键，把子节点挂到对应父节点的 `children`
   * - 当某条数据的 `parentId` 为 `null/undefined`，或其父节点在列表中不存在时，
   *   该节点会被视为根节点，进入树的第一层（例如“省”通常就是根节点）
   */
  return handleTree(sourceList) as AreaRegionTreeNode[]
}

/**
 * 根据当前节点深度，判断下一次懒加载应该请求哪一级数据。
 */
export const getNextStreetDeep = (
  nodeDeep: number,
  level: AreaRegionTreeLevel
): 4 | 5 | undefined => {
  if (nodeDeep === 3 && level >= 4) {
    return 4
  }
  if (nodeDeep === 4 && level === 5) {
    return 5
  }
  return undefined
}

/**
 * 仅对尚未加载的区节点/街道节点继续请求下一级数据。
 */
export const shouldLoadStreetChildren = (
  node: AreaParentNode,
  level: AreaRegionTreeLevel
): boolean => {
  const nextDeep = getNextStreetDeep(node.deep, level)
  return Boolean(nextDeep && !node.loaded)
}

/**
 * 将街道/社区接口数据映射为组件树节点。
 */
export const mapStreetChildren = (
  streetList: AreaStreetVO[],
  level: AreaRegionTreeLevel,
  targetDeep: 4 | 5,
  labelMode: AreaRegionLabelMode = 'name'
): AreaRegionTreeNode[] => {
  const sourceList = [...streetList]
    .filter((item) => Number(item.deep || 0) === targetDeep)
    .sort((left, right) => String(left.code || '').localeCompare(String(right.code || '')))
    .map((item) => mapStreetNode(item, level, labelMode))

  return dedupeNodes(sourceList)
}

/**
 * 按当前选中路径查找树中的最后一个节点，用于回显和懒加载补全。
 */
export const findNodeByPath = (
  tree: AreaRegionTreeNode[],
  value: AreaRegionTreeValue
): AreaRegionTreeNode | undefined => {
  return findNodesByPath(tree, value).at(-1)
}

export const findNodesByPath = (
  tree: AreaRegionTreeNode[],
  value: AreaRegionTreeValue
): AreaRegionTreeNode[] => {
  const path = normalizeAreaValue(value)
  let currentNodes = tree
  const matchedNodes: AreaRegionTreeNode[] = []

  for (const currentValue of path) {
    const currentNode = currentNodes.find((item) => isSameValue(item.value, currentValue))
    if (!currentNode) {
      return matchedNodes
    }
    matchedNodes.push(currentNode)
    currentNodes = currentNode.children || []
  }

  return matchedNodes
}

/**
 * 后端字段关系存在不确定性，因此按多种条件顺序尝试请求。
 */
export const getStreetRequestPlans = (
  parentNode: AreaParentNode,
  targetDeep: 4 | 5
): Record<string, string | number>[] => {
  const plans: Record<string, string | number>[] = []

  if (parentNode.id !== undefined) {
    plans.push({
      parentId: parentNode.id,
      deep: targetDeep
    })
  }

  if (parentNode.code) {
    plans.push({
      zoneCode: parentNode.code,
      deep: targetDeep
    })
  }

  plans.push({
    deep: targetDeep
  })

  return dedupePlans(plans)
}

/**
 * 兼容 `parentId` 与编码前缀两类父子关系判断，尽量从接口结果中筛出当前节点的直属子集。
 */
export const filterStreetChildren = (
  parentNode: AreaParentNode,
  streetList: AreaStreetVO[],
  targetDeep: 4 | 5
): AreaStreetVO[] => {
  const parentCode = String(parentNode.code || parentNode.value || '')

  return streetList.filter((item) => {
    if (Number(item.deep || 0) !== targetDeep) {
      return false
    }

    if (parentNode.id !== undefined && item.parentId === parentNode.id) {
      return true
    }

    if (!parentCode) {
      return false
    }

    const relationFields = [item.zoneCode, item.statsCode, item.townCode, item.code]
      .filter(Boolean)
      .map((field) => String(field))

    return relationFields.some((field) => field === parentCode || field.startsWith(parentCode))
  })
}

/**
 * 合并懒加载结果并更新节点状态，避免重复展开时产生重复子节点。
 */
export const mergeNodeChildren = (
  parentNode: AreaRegionTreeNode,
  children: AreaRegionTreeNode[]
): AreaRegionTreeNode[] => {
  parentNode.children = dedupeNodes([...(parentNode.children || []), ...children])
  parentNode.loaded = true
  parentNode.leaf = parentNode.children.length === 0
  return parentNode.children
}

const mapDistrictNode = (
  areaDistrict: AreaDistrictVO,
  level: AreaRegionTreeLevel,
  labelMode: AreaRegionLabelMode
): AreaRegionTreeNode => {
  const deep = Number(areaDistrict.deep || 0)
  const needLazyChildren = deep === DISTRICT_MAX_DEEP && level > DISTRICT_MAX_DEEP

  return {
    id: areaDistrict.id,
    parentId: areaDistrict.parentId,
    label: resolveLabel(areaDistrict.name, areaDistrict.abbr, areaDistrict.code, labelMode),
    value: areaDistrict.code || areaDistrict.id || '',
    code: areaDistrict.code,
    deep,
    leaf: deep < DISTRICT_MAX_DEEP ? false : !needLazyChildren,
    loaded: deep < DISTRICT_MAX_DEEP ? true : !needLazyChildren,
    children: [],
    raw: areaDistrict
  }
}

const mapStreetNode = (
  areaStreet: AreaStreetVO,
  level: AreaRegionTreeLevel,
  labelMode: AreaRegionLabelMode
): AreaRegionTreeNode => {
  const deep = Number(areaStreet.deep || 0)
  const isLeaf = deep >= level || !areaStreet.hasChild

  return {
    id: areaStreet.id,
    parentId: areaStreet.parentId,
    label: resolveLabel(areaStreet.name, areaStreet.abbr, areaStreet.code, labelMode),
    value: areaStreet.code || areaStreet.id || '',
    code: areaStreet.code,
    deep,
    leaf: isLeaf,
    loaded: isLeaf,
    children: [],
    raw: areaStreet
  }
}

// 懒加载与多策略请求可能带回重复节点，这里按层级+标识去重。
const dedupeNodes = (nodes: AreaRegionTreeNode[]): AreaRegionTreeNode[] => {
  const cache = new Map<string, AreaRegionTreeNode>()

  nodes.forEach((item) => {
    cache.set(createNodeKey(item), item)
  })

  return Array.from(cache.values())
}

// 多组请求参数可能重复，先做一次参数级去重，避免重复请求。
const dedupePlans = (
  plans: Record<string, string | number>[]
): Record<string, string | number>[] => {
  const cache = new Set<string>()

  return plans.filter((item) => {
    const key = JSON.stringify(item)
    if (cache.has(key)) {
      return false
    }
    cache.add(key)
    return true
  })
}

const createNodeKey = (node: AreaRegionTreeNode): string => {
  return [node.deep, node.id ?? '', node.code ?? '', node.value].join(':')
}

const toOptionalString = (value?: string | number): string | undefined => {
  if (value === undefined || value === null || value === '') {
    return undefined
  }
  return String(value)
}

const getNodeName = (node?: AreaRegionTreeNode): string | undefined => {
  return toOptionalString(node?.raw?.name)
}

const getNodeAbbr = (node?: AreaRegionTreeNode): string | undefined => {
  return toOptionalString(node?.raw?.abbr)
}

const isSameValue = (left: string | number, right: string | number): boolean => {
  return String(left) === String(right)
}

interface AreaSearchSource {
  name?: string
  abbr?: string
  code?: string
  spell?: string
  logogram?: string
  englishName?: string
}

const normalizeSearchKeyword = (keyword: string) => keyword.trim().toLowerCase()

const compactSearchText = (value?: string) => (value || '').replace(/\s+/g, '').toLowerCase()

/**
 * 按名称、简称、编码、全拼、简拼、英文名做包含匹配。
 * 全拼和英文名会去掉空格，输入 beijing / bei jing 都能命中。
 */
export const matchAreaKeyword = (source: AreaSearchSource | undefined, keyword: string) => {
  const normalized = normalizeSearchKeyword(keyword)
  if (!normalized || !source) {
    return false
  }
  const compactKeyword = compactSearchText(normalized)
  return [
    source.name,
    source.abbr,
    source.code,
    source.spell,
    source.logogram,
    source.englishName
  ].some((field) => {
    if (!field) {
      return false
    }
    if (field.toLowerCase().includes(normalized)) {
      return true
    }
    const compact = compactSearchText(field)
    return compactKeyword.length > 0 && compact.includes(compactKeyword)
  })
}

/** 名称完全相等优先，其次前缀、包含，其余字段命中靠后 */
const rankAreaKeyword = (source: AreaSearchSource, keyword: string) => {
  const name = (source.name || '').toLowerCase()
  if (name === keyword) {
    return 0
  }
  if (name.startsWith(keyword)) {
    return 1
  }
  if (name.includes(keyword)) {
    return 2
  }
  return 3
}

const indexDistricts = (districtList: AreaDistrictVO[]) => {
  const byId = new Map<number, AreaDistrictVO>()
  const childrenByParent = new Map<number, AreaDistrictVO[]>()
  districtList.forEach((item) => {
    if (item.id == null) {
      return
    }
    byId.set(item.id, item)
    if (item.parentId == null) {
      return
    }
    const bucket = childrenByParent.get(item.parentId)
    if (bucket) {
      bucket.push(item)
    } else {
      childrenByParent.set(item.parentId, [item])
    }
  })
  return { byId, childrenByParent }
}

/** 当前层级之下还有可选项时，搜索命中不能直接落成最终值 */
const districtHasDeeperLevel = (
  item: AreaDistrictVO,
  level: AreaRegionTreeLevel,
  childrenByParent: Map<number, AreaDistrictVO[]>
) => {
  const deep = Number(item.deep || 0)
  if (deep >= level) {
    return false
  }
  if (deep < DISTRICT_MAX_DEEP) {
    const children = item.id == null ? [] : childrenByParent.get(item.id) || []
    return children.some((child) => Number(child.deep || 0) <= level)
  }
  return level > DISTRICT_MAX_DEEP
}

const ancestryDistricts = (item: AreaDistrictVO, byId: Map<number, AreaDistrictVO>) => {
  const chain: AreaDistrictVO[] = []
  const guard = new Set<number>()
  let current: AreaDistrictVO | undefined = item
  while (current?.id != null && !guard.has(current.id)) {
    guard.add(current.id)
    chain.unshift(current)
    if (current.parentId == null) {
      break
    }
    current = byId.get(current.parentId)
  }
  return chain
}

const toSearchHit = (
  nodes: AreaRegionTreeNode[],
  hasChild: boolean,
  separator: string
): AreaRegionSearchHit => ({
  nodes,
  hasChild,
  pathLabel: nodes.map((node) => node.label).join(separator)
})

/**
 * 在已缓存的省市区里搜索。
 * 只返回命中节点本身（例如「鹤壁」得到「河南省/鹤壁市」），避免下级把结果占满。
 */
export const searchAreaDistricts = (
  districtList: AreaDistrictVO[],
  keyword: string,
  level: AreaRegionTreeLevel,
  labelMode: AreaRegionLabelMode,
  separator = AREA_CASCADER_SEPARATOR,
  limit = AREA_SEARCH_LIMIT
): AreaRegionSearchHit[] => {
  const normalized = normalizeSearchKeyword(keyword)
  if (!normalized) {
    return []
  }
  const maxDeep = Math.min(level, DISTRICT_MAX_DEEP)
  const { byId, childrenByParent } = indexDistricts(districtList)
  return districtList
    .filter((item) => {
      const deep = Number(item.deep || 0)
      return deep >= 1 && deep <= maxDeep && matchAreaKeyword(item, normalized)
    })
    .sort((left, right) => {
      const rank = rankAreaKeyword(left, normalized) - rankAreaKeyword(right, normalized)
      if (rank !== 0) {
        return rank
      }
      const length = String(left.name || '').length - String(right.name || '').length
      if (length !== 0) {
        return length
      }
      const deep = Number(left.deep || 0) - Number(right.deep || 0)
      if (deep !== 0) {
        return deep
      }
      return String(left.code || '').localeCompare(String(right.code || ''))
    })
    .slice(0, limit)
    .map((item) =>
      toSearchHit(
        ancestryDistricts(item, byId).map((district) =>
          mapDistrictNode(district, level, labelMode)
        ),
        districtHasDeeperLevel(item, level, childrenByParent),
        separator
      )
    )
}

/** 展开某个省 / 市的直接下级，供搜索命中中间级后继续点选 */
export const buildDistrictChildHits = (
  districtList: AreaDistrictVO[],
  parentNodes: AreaRegionTreeNode[],
  level: AreaRegionTreeLevel,
  labelMode: AreaRegionLabelMode,
  separator = AREA_CASCADER_SEPARATOR
): AreaRegionSearchHit[] => {
  const parent = parentNodes[parentNodes.length - 1]
  if (!parent || parent.id == null) {
    return []
  }
  const { childrenByParent } = indexDistricts(districtList)
  return (childrenByParent.get(parent.id) || [])
    .filter((item) => Number(item.deep || 0) <= Math.min(level, DISTRICT_MAX_DEEP))
    .sort((left, right) => String(left.code || '').localeCompare(String(right.code || '')))
    .map((item) =>
      toSearchHit(
        [...parentNodes, mapDistrictNode(item, level, labelMode)],
        districtHasDeeperLevel(item, level, childrenByParent),
        separator
      )
    )
}

/** 把懒加载到的街道 / 社区接成下一级搜索建议 */
export const buildStreetChildHits = (
  parentNodes: AreaRegionTreeNode[],
  streets: AreaRegionTreeNode[],
  level: AreaRegionTreeLevel,
  separator = AREA_CASCADER_SEPARATOR
): AreaRegionSearchHit[] => {
  return streets.map((street) =>
    toSearchHit([...parentNodes, street], street.deep < level && street.leaf === false, separator)
  )
}

/**
 * 每条命中单独成一条路径。
 * 上级和下级同时命中时如果共用节点，上级一旦被标成叶子，下级建议就出不来。
 */
export const buildSearchOptionTree = (hits: AreaRegionSearchHit[]): AreaRegionTreeNode[] => {
  const roots: AreaRegionTreeNode[] = []
  hits.forEach((hit) => {
    if (!hit.nodes.length) {
      return
    }
    let parent: AreaRegionTreeNode | undefined
    let root: AreaRegionTreeNode | undefined
    hit.nodes.forEach((source, index) => {
      const isLast = index === hit.nodes.length - 1
      const node: AreaRegionTreeNode = {
        ...source,
        children: [],
        leaf: isLast,
        searchHit: isLast,
        searchHasChild: isLast ? hit.hasChild : undefined
      }
      if (!root) {
        root = node
      }
      if (parent) {
        parent.children = [node]
      }
      parent = node
    })
    if (root) {
      roots.push(root)
    }
  })
  return roots
}

// 根据配置切换显示全称或简称，并保留降级兜底。
const resolveLabel = (
  name: string | undefined,
  abbr: string | undefined,
  code: string | undefined,
  labelMode: AreaRegionLabelMode
): string => {
  if (labelMode === 'abbr') {
    return abbr || name || String(code || '')
  }
  return name || abbr || String(code || '')
}
