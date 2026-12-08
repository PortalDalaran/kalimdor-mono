import { shallowRef } from 'vue'
import type { VxeGridInstance } from 'vxe-table'

const message = useMessage() // 消息弹窗

export interface UseInlineEditOptions<T extends { id?: number }> {
  /** 保存前的行数据校验，返回错误 map 或 null */
  validate?: (row: T) => Promise<Record<string, any> | null>
  /** 新增行默认数据 */
  defaultRecord?: Partial<T>
  /** 保存成功后回调 */
  onSaved?: (row: T, isNew: boolean) => void | Promise<void>
  /** 取消成功后回调 */
  onCanceled?: (row: T) => void
}

/**
 * vxe-grid 行内编辑 Hook
 *
 * @example
 * const { editingRow, addRowEvent, editRowEvent, saveRowEvent, cancelRowEvent } = useInlineEdit(gridRef)
 *
 * // 新增行（可传入自定义初始值）
 * const result = await addRowEvent({ visible: true })
 * if (!result.canceled) {
 *   await nextTick()
 *   await gridRef.value?.setEditRow(result.row, true)
 * }
 *
 * // 保存行
 * const success = await saveRowEvent(
 *   row,
 *   (data) => Api.create(data),
 *   (data) => Api.update(data)
 * )
 */
export function useInlineEdit<T extends { id?: number }>(
  gridRef: ReturnType<typeof shallowRef<VxeGridInstance | undefined>>,
  options: UseInlineEditOptions<T> = {}
) {
  const { validate, defaultRecord = {}, onSaved, onCanceled } = options

  /** 当前正在编辑的行 */
  const editingRow = shallowRef<T | null>(null)

  /** 已插入但尚未保存的行集合（用于区分 create / update 场景） */
  const newInsertRows = shallowRef<Set<T>>(new Set())

  const handleAddRow = () => {
    addRowEvent()
  }
  /** 「新增」：在底部插入一行并进入编辑态 */
  const addRowEvent = async (customRecord?: Partial<T>) => {
    if (!gridRef.value) {
      return
    }
    if (editingRow.value) {
      message.warning('请先完成当前行的编辑')
      return
    }
    const record = { ...defaultRecord, ...customRecord } as Partial<T>
    const { row: newRow } = await gridRef.value.insertAt(record, -1)
    const insertedSet = new Set(newInsertRows.value)
    insertedSet.add(newRow as T)
    newInsertRows.value = insertedSet
    editingRow.value = newRow as T
    await nextTick()
    await gridRef.value?.setEditRow(newRow as T, true)
  }

  /** 「编辑」：激活指定行为编辑态 */
  const handleEditRow = async (row: T) => {
    if (!gridRef.value) return
    if (editingRow.value && editingRow.value !== row) {
      message.warning('请先完成当前行的编辑')
      return
    }
    editingRow.value = row
    await nextTick()
    await gridRef.value?.setEditRow(row)
  }

  /**
   * 「保存」：校验后调用新增/修改接口
   *
   * @param row - 要保存的行
   * @param createApi - 新增接口
   * @param updateApi - 更新接口
   * @returns 是否保存成功
   */
  const saveRowEvent = async (
    row: T,
    createApi: (data: T) => Promise<unknown>,
    updateApi: (data: T) => Promise<unknown>
  ): Promise<boolean> => {
    if (!gridRef.value) return false

    // 1. 行级校验（内置校验）
    if (validate) {
      const errMap = await validate(row)
      if (errMap) return false
    }

    // 2. vxe-grid 行校验（如果 grid 自身有 editRules）
    const gridErrMap = await gridRef.value.validate(row)
    if (gridErrMap) return false

    const isNew = newInsertRows.value.has(row)

    try {
      if (isNew) {
        await createApi(row)
      } else {
        await updateApi(row)
      }
      await gridRef.value.clearEdit()
      if (isNew) {
        const insertedSet = new Set(newInsertRows.value)
        insertedSet.delete(row)
        newInsertRows.value = insertedSet
      }
      editingRow.value = null
      onSaved?.(row, isNew)
      return true
    } catch {
      // 接口异常保持编辑态，便于修正
      return false
    }
  }

  /** 「取消」：新增行直接移除，已存在行还原数据 */
  const handleCancelRow = async (row: T) => {
    if (!gridRef.value) return
    await gridRef.value.clearEdit()
    if (newInsertRows.value.has(row)) {
      await gridRef.value.remove(row)
      const insertedSet = new Set(newInsertRows.value)
      insertedSet.delete(row)
      newInsertRows.value = insertedSet
    } else {
      await gridRef.value.revertData(row)
    }
    editingRow.value = null
    onCanceled?.(row)
  }

  /** 是否有行处于编辑态 */
  const isEditing = () => editingRow.value !== null

  /** 是否有新插入但未保存的行 */
  const hasNewRows = () => newInsertRows.value.size > 0

  return {
    editingRow,
    newInsertRows,
    addRowEvent,
    handleEditRow,
    saveRowEvent,
    handleCancelRow,
    isEditing,
    hasNewRows,
    handleAddRow
  }
}
