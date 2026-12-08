import { VxeUI } from 'vxe-table'
import AreaDistrictCell from './AreaDistrictCell.vue'

// 创建行政区划单元格渲染器，将编码格式化为区划简称/名称。
VxeUI.renderer.add('AreaDistrict', {
  // 默认显示模板
  renderTableDefault(renderOpts, renderParams) {
    return <AreaDistrictCell render-opts={renderOpts} render-params={renderParams} />
  }
})
