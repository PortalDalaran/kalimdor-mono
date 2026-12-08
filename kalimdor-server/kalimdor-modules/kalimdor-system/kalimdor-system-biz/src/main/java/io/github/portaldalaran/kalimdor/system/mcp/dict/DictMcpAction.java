package io.github.portaldalaran.kalimdor.system.mcp.dict;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpMapping;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpModule;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.McpParam;
import io.github.portaldalaran.kalimdor.framework.mcp.core.annotation.RiskLevel;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.data.DictDataSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypeSaveReqVO;
import io.github.portaldalaran.kalimdor.system.controller.admin.dict.vo.type.DictTypeSimpleRespVO;
import io.github.portaldalaran.kalimdor.system.controller.miniapp.dict.vo.MiniappDictDataRespVO;
import io.github.portaldalaran.kalimdor.system.convert.dict.DictDataConvert;
import io.github.portaldalaran.kalimdor.system.convert.dict.DictTypeConvert;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictDataDO;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictTypeDO;
import io.github.portaldalaran.kalimdor.system.service.dict.DictDataService;
import io.github.portaldalaran.kalimdor.system.service.dict.DictTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 系统模块对外暴露的 MCP 工具集（字典子集）。
 * <p>
 * 提供字典类型 + 字典数据的查询和 upsert 能力，对接管理后台的
 * {@code DictTypeController}、{@code DictDataController}。
 * <p>
 * 本类对外暴露的工具：
 * <ul>
 *   <li>{@code system_dict_type_find}：按字典类型编码或字典名称查询字典类型</li>
 *   <li>{@code system_dict_data_list}：按字典类型编码查询启用状态的字典数据列表</li>
 *   <li>{@code system_dict_save}：按约定规则批量 upsert 字典类型及其下属字典数据</li>
 * </ul>
 *
 * @author kalimdor
 */
@Slf4j
@McpModule("system")
@RequiredArgsConstructor
public class DictMcpAction {

    /**
     * Upsert 动作标识：created（新建）/ updated（更新）。
     */
    private static final String ACTION_CREATED = "created";
    private static final String ACTION_UPDATED = "updated";

    private final DictTypeService dictTypeService;
    private final DictDataService dictDataService;

    // ------------------------------------------------------------------
    // 响应 DTO（嵌套 record，紧耦合于本工具的对外契约）
    // ------------------------------------------------------------------

    /**
     * 字典类型 upsert 摘要。
     *
     * @param id     字典类型 id
     * @param type   字典类型编码
     * @param action 本次执行的动作：{@code created} 或 {@code updated}
     */
    public record DictTypeUpsertResult(Long id, String type, String action) {
    }

    /**
     * 单条字典数据 upsert 摘要。
     *
     * @param value  字典键值（在同 type 下唯一）
     * @param id     字典数据 id
     * @param action 本次执行的动作：{@code created} 或 {@code updated}
     */
    public record DictDataUpsertResult(String value, Long id, String action) {
    }

    /**
     * 字典 upsert 总响应。
     *
     * @param dictType     字典类型 upsert 结果
     * @param dictDataList 各条字典数据 upsert 结果（按入参顺序）
     */
    public record DictUpsertResult(DictTypeUpsertResult dictType, List<DictDataUpsertResult> dictDataList) {
    }

    // ------------------------------------------------------------------
    // MCP 工具
    // ------------------------------------------------------------------

    /**
     * 根据字典类型编码（type）或字典名称（name）查询字典类型列表。
     *
     * @param name 查询关键字：可传字典类型编码（type）或字典名称（name）
     * @return 命中返回列表；未命中返回空列表
     */
    @McpMapping(name = "system_dict_type_find", description = "根据字典类型编码（type）或字典名称（name）查询字典类型列表。", risk = RiskLevel.SAFE)
    @PreAuthorize("@ss.hasAnyPermissions('system:dict:query','common:query')")
    public List<DictTypeSimpleRespVO> getDictType(@McpParam(description = "查询关键字：字典类型编码（type）或字典名称（name）", required = false) String name) {
        List<DictTypeDO> list = dictTypeService.getDictTypeByNameOrType(name);
        return DictTypeConvert.INSTANCE.convertListSimpleResp(list);
    }

    /**
     * 按字典类型返回启用状态下的字典选项列表（label/value/colorType）。
     */
    @McpMapping(name = "system_dict_data_list", description = "根据字典类型返回启用状态下的字典选项列表（label/value/colorType）。", risk = RiskLevel.SAFE)
    @PreAuthorize("@ss.hasAnyPermissions('system:dict:query','common:query')")
    public List<MiniappDictDataRespVO> getDictDataListByType(@McpParam(description = "字典类型，例如 common_status、infra_boolean_string") String dictType) {
        if (dictType == null || dictType.isEmpty()) {
            return Collections.emptyList();
        }
        List<DictDataDO> list = dictDataService.getDictDataList(CommonStatusEnum.ENABLE.getCode(), dictType);
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return DictDataConvert.INSTANCE.convertMiniappListResp(list);
    }

    /**
     * 一次性保存（upsert）一个字典类型及其下属的字典数据列表。
     * <ul>
     *   <li>字典类型：以 {@code dictType.type} 为匹配键，已存在则按其 id 更新，否则新建。</li>
     *   <li>字典数据：每一项的 {@code dictType} 字段会被强制对齐到上面的 type；
     *       以 {@code (dictType, value)} 二元组为匹配键，存在则更新，否则新建。</li>
     * </ul>
     * 整个操作放在一个事务里，部分失败会整体回滚。
     *
     * @return 结构化结果 {@link DictUpsertResult}，含字典类型与每条字典数据的 id + 动作（created / updated）
     */
    @McpMapping(name = "system_dict_save", description = "Upsert 一个字典类型及其下属字典数据。字典类型按 type 字段判定 upsert；" + "字典数据按 (dictType, value) 二元组判定 upsert，数据项的 dictType 会自动对齐外层 type。" + "整批在同一事务中，任何一步失败整体回滚。", risk = RiskLevel.PRIVILEGED)
    @PreAuthorize("@ss.hasAnyPermissions('system:dict:create', 'system:dict:update')")
    @Transactional(rollbackFor = Exception.class)
    public DictUpsertResult saveDictTypeWithData(@McpParam(description = "字典类型对象（DictTypeSaveReqVO）：字段含 name(字典名称,必填)、" + "type(字典类型编码,必填,作为匹配键)、status(状态:0启用 1禁用,必填)、remark(备注,可选)。") DictTypeSaveReqVO dictType, @McpParam(description = "字典数据数组（DictDataSaveReqVO[]）：每项字段含 label(标签,必填)、" + "value(键值,必填,在同类型下唯一,作为匹配键)、sort(排序,必填)、" + "status(状态:0启用 1禁用,必填)、colorType(颜色,可选:default/primary/success/info/warning/danger)、" + "cssClass(css样式,可选)、remark(备注,可选)。" + "其中 dictType 字段无需调用方传入，服务端会强制对齐到外层 type。", required = false) DictDataSaveReqVO[] dictDataList) {
        DictTypeUpsertResult typeResult = upsertDictType(dictType);
        List<DictDataUpsertResult> dataResults = upsertDictDataList(dictType.getType(), dictDataList);
        return new DictUpsertResult(typeResult, dataResults);
    }

    // ------------------------------------------------------------------
    // 内部 upsert 实现
    // ------------------------------------------------------------------

    /**
     * 按 {@code type} 判定字典类型 upsert。
     */
    private DictTypeUpsertResult upsertDictType(DictTypeSaveReqVO reqVO) {
        DictTypeDO existing = dictTypeService.getDictType(reqVO.getType());
        if (existing == null) {
            reqVO.setId(null);
            Long id = dictTypeService.createDictType(reqVO);
            return new DictTypeUpsertResult(id, reqVO.getType(), ACTION_CREATED);
        }
        reqVO.setId(existing.getId());
        dictTypeService.updateDictType(reqVO);
        return new DictTypeUpsertResult(existing.getId(), reqVO.getType(), ACTION_UPDATED);
    }

    /**
     * 按 {@code (dictType, value)} 判定每条字典数据 upsert。
     */
    private List<DictDataUpsertResult> upsertDictDataList(String typeCode, DictDataSaveReqVO[] list) {
        if (list == null || list.length == 0) {
            return Collections.emptyList();
        }
        List<DictDataUpsertResult> ret = new ArrayList<>(list.length);
        for (DictDataSaveReqVO item : list) {
            if (item == null) {
                continue;
            }
            // 强制对齐字典类型编码，避免调用方传错或缺省
            item.setDictType(typeCode);

            DictDataDO existing = dictDataService.getDictData(typeCode, item.getValue());
            if (existing == null) {
                item.setId(null);
                Long id = dictDataService.createDictData(item);
                ret.add(new DictDataUpsertResult(item.getValue(), id, ACTION_CREATED));
            } else {
                item.setId(existing.getId());
                dictDataService.updateDictData(item);
                ret.add(new DictDataUpsertResult(item.getValue(), existing.getId(), ACTION_UPDATED));
            }
        }
        return ret;
    }
}
