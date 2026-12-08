import { afterAll, beforeAll, describe, expect, it, vi } from 'vitest'
import {
  listToTree,
  treeToList,
  findNode,
  findNodeAll,
  findPath,
  findPathAll,
  filter,
  forEach,
  treeMap,
  handleTree,
  checkSelectedNode,
  treeToString
} from '@/utils/tree'

// 业务代码对非数组/空树入参会 console.warn('tree must be an array')，
// 边界用例预期会触发它；文件级静音以保持 CI 日志干净（不改业务代码）。
beforeAll(() => vi.spyOn(console, 'warn').mockImplementation(() => {}))
afterAll(() => vi.restoreAllMocks())

const threeLevelList = () => [
  { id: 1, pid: 0, name: 'root' },
  { id: 2, pid: 1, name: 'child-a' },
  { id: 3, pid: 1, name: 'child-b' }
]

describe('listToTree', () => {
  it('should_build_two_level_tree_from_flat_list', () => {
    const tree: any[] = listToTree(threeLevelList())
    expect(tree).toHaveLength(1)
    expect(tree[0].children).toHaveLength(2)
    expect(tree[0].children.map((n: any) => n.name)).toEqual(['child-a', 'child-b'])
  })

  it('should_return_empty_when_input_empty', () => {
    expect(listToTree([])).toEqual([])
  })

  it('should_keep_orphan_node_as_root', () => {
    expect(listToTree([{ id: 9, pid: 999 }])).toHaveLength(1)
  })

  // 修复后：挂载子节点使用 config.children，自定义字段名不再 TypeError
  it('should_honor_custom_children_key_when_building_tree', () => {
    const tree = listToTree<any>(
      [
        { k: 'a', p: '' },
        { k: 'b', p: 'a' }
      ],
      { id: 'k', pid: 'p', children: 'subs' }
    )
    expect(tree).toHaveLength(1)
    expect(tree[0].subs).toHaveLength(1)
    expect(tree[0].subs[0].k).toBe('b')
  })
})

describe('treeToList / findNode / findNodeAll', () => {
  const chain = () =>
    listToTree<any>([
      { id: 1, pid: 0 },
      { id: 2, pid: 1 },
      { id: 3, pid: 2 }
    ])

  it('should_flatten_a_three_level_tree', () => {
    expect(treeToList(chain())).toHaveLength(3)
  })

  it('should_find_first_matching_node_or_null', () => {
    expect(findNode<any>(chain(), (n: any) => n.id === 3)?.id).toBe(3)
    expect(findNode(chain(), (n: any) => n.id === 99)).toBeNull()
  })

  it('should_find_all_matching_nodes', () => {
    const found = findNodeAll<any>(listToTree(threeLevelList()), (n: any) => n.pid === 1)
    expect(found.map((n: any) => n.id)).toEqual([2, 3])
  })
})

describe('findPath / findPathAll', () => {
  const chain = () =>
    listToTree<any>([
      { id: 1, pid: 0 },
      { id: 2, pid: 1 },
      { id: 3, pid: 2 }
    ])

  it('should_return_the_ancestor_path_in_order', () => {
    const path = findPath<any>(chain(), (n: any) => n.id === 3) as any[]
    expect(path.map((n) => n.id)).toEqual([1, 2, 3])
  })

  it('should_return_null_when_no_node_matches', () => {
    expect(findPath(chain(), (n: any) => n.id === 99)).toBeNull()
  })

  it('should_collect_all_matching_paths', () => {
    const paths = findPathAll(listToTree(threeLevelList()), (n: any) => n.pid === 1)
    expect(paths).toHaveLength(2)
    expect(paths[0].map((n: any) => n.id)).toEqual([1, 2])
  })
})

describe('filter / forEach / treeMap', () => {
  const chain = () =>
    listToTree<any>([
      { id: 1, pid: 0, name: 'root' },
      { id: 2, pid: 1, name: 'child-a' },
      { id: 3, pid: 2, name: 'grandson' }
    ])

  it('should_keep_matching_nodes_with_their_descendants', () => {
    const result: any[] = filter(chain(), (n: any) => n.id === 2)
    expect(result).toHaveLength(1)
    expect(result[0].id).toBe(1)
    expect(result[0].children[0].id).toBe(2)
  })

  it('should_stop_early_when_callback_returns_true', () => {
    const visited: number[] = []
    forEach(chain(), (n: any) => {
      visited.push(n.id)
      return n.id === 2
    })
    expect(visited).toEqual([1, 2])
  })

  it('should_map_every_node_keeping_children_structure', () => {
    const mapped: any[] = treeMap(chain(), {
      conversion: (n: any) => ({ label: n.name, key: n.id })
    })
    expect(mapped[0]).toEqual({
      label: 'root',
      key: 1,
      children: [{ label: 'child-a', key: 2, children: [{ label: 'grandson', key: 3 }] }]
    })
  })
})

describe('handleTree', () => {
  it('should_build_tree_with_custom_id_keys', () => {
    const tree: any[] = handleTree(
      [
        { k: 'a', p: '' },
        { k: 'b', p: 'a' }
      ],
      'k',
      'p'
    )
    expect(tree).toHaveLength(1)
    expect(tree[0].children[0].k).toBe('b')
  })

  it('should_return_empty_array_for_non_array_input', () => {
    expect(handleTree(undefined as any)).toEqual([])
  })
})

describe('checkSelectedNode / treeToString', () => {
  const named = () => [
    {
      id: 1,
      name: 'root',
      children: [{ id: 2, name: 'child', children: [] }]
    }
  ]

  it('should_return_false_for_root_node_or_empty_tree', () => {
    expect(checkSelectedNode(named(), 1)).toBe(false)
    expect(checkSelectedNode([], 2)).toBe(false)
  })

  it('should_return_true_for_second_level_node_when_level_is_two', () => {
    expect(checkSelectedNode(named(), 2)).toBe(true)
  })

  it('should_return_false_for_missing_node', () => {
    expect(checkSelectedNode(named(), 99)).toBe(false)
  })

  it('should_render_root_name_and_full_path', () => {
    expect(treeToString(named(), 1)).toBe('root')
    expect(treeToString(named(), 2)).toBe('root / child')
    expect(treeToString([], 1)).toBe('')
  })
})
