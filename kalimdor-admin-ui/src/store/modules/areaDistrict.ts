import { defineStore } from 'pinia'
import { store } from '@/store'
import { CACHE_KEY, useCache } from '@/hooks/web/useCache'
import * as AreaDistrictApi from '@/api/infra/area/district'

const { wsCache } = useCache()
const SIMPLE_LIST_CACHE_EXP = 24 * 60 * 60

export interface AreaDistrictState {
  simpleList: AreaDistrictApi.AreaDistrictVO[]
  isSetSimpleList: boolean
}

export const useAreaDistrictStore = defineStore('area-district', {
  state: (): AreaDistrictState => ({
    simpleList: [],
    isSetSimpleList: false
  }),
  getters: {
    getSimpleList(): AreaDistrictApi.AreaDistrictVO[] {
      const simpleList = wsCache.get(CACHE_KEY.AREA_DISTRICT_SIMPLE_LIST)
      if (simpleList) {
        this.simpleList = simpleList
        this.isSetSimpleList = true
      }
      return this.simpleList
    },
    getIsSetSimpleList(): boolean {
      return this.isSetSimpleList
    }
  },
  actions: {
    async setSimpleList() {
      const cached = wsCache.get(CACHE_KEY.AREA_DISTRICT_SIMPLE_LIST)
      if (cached) {
        this.simpleList = cached
        this.isSetSimpleList = true
        return
      }

      const res = await AreaDistrictApi.simpleList({})
      if (!res) {
        return
      }
      this.simpleList = res
      this.isSetSimpleList = true
      wsCache.set(CACHE_KEY.AREA_DISTRICT_SIMPLE_LIST, res, { exp: SIMPLE_LIST_CACHE_EXP })
    },
    getOrSetSimpleList() {
      if (!this.isSetSimpleList) {
        this.setSimpleList().then()
      }
      return this.simpleList
    },
    clearSimpleList() {
      wsCache.delete(CACHE_KEY.AREA_DISTRICT_SIMPLE_LIST)
      this.simpleList = []
      this.isSetSimpleList = false
    }
  }
})

export const useAreaDistrictStoreWithOut = () => {
  return useAreaDistrictStore(store)
}
