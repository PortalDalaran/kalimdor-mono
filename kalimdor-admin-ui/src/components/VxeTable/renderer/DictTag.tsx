import { VxeUI } from 'vxe-table'
import DictTagCell from './DictTagCell.vue'

VxeUI.renderer.add('DictTag', {
  renderTableDefault(renderOpts, renderParams) {
    return <DictTagCell render-opts={renderOpts} render-params={renderParams} />
  },
  renderTableCell(renderOpts, renderParams) {
    return <DictTagCell render-opts={renderOpts} render-params={renderParams} />
  }
})
