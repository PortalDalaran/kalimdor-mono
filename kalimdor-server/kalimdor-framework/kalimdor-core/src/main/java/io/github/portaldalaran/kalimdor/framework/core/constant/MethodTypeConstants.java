package io.github.portaldalaran.kalimdor.framework.core.constant;


import io.github.portaldalaran.kalimdor.framework.core.annotation.AccessLog;

/**
 * 操作日志的操作类型名称
 * 鉴于操作类型必填，所以默认为操作类型名称
 * @author shinyatime
 */
public interface MethodTypeConstants {

    /**
     * 查询
     * 绝大多数情况下，不会记录查询动作，因为过于大量显得没有意义。
     * 在有需要的时候，通过声明 {@link AccessLog} 注解来记录
     */
    String GET = "查询";

    /**
     * 分页查询
     */
    String PAGE = "分页查询";

    /**
     * 列表查询
     */
    String LIST = "列表查询";

    /**
     * 精简列表查询
     */
    String LIST_SIMPLE = "精简列表查询";

    /**
     * 匿名列表查询
     */
    String LIST_ANON = "匿名列表查询";

    /**
     * 新增
     */
    String CREATE = "新增";

    /**
     * 批量新增
     */
    String CREATE_BATCH = "批量新增";

    /**
     * 审批
     */
    String AUDIT = "审批";

    /**
     * 修改
     */
    String UPDATE = "修改";

    /**
     * 批量修改
     */
    String UPDATE_BATCH = "批量修改";

    /**
     * 删除
     */
    String DELETE = "删除";

    /**
     * 批量删除
     */
    String DELETE_BATCH = "批量删除";

    /**
     * 导出Excel
     */
    String EXPORT_EXCEL = "导出Excel";

    /**
     * 导出Word
     */
    String EXPORT_WORD = "导出Word";

    /**
     * 导出PDF
     */
    String EXPORT_PDF = "导出PDF";

    /**
     * 导入Excel
     */
    String IMPORT_EXCEL = "导入";

    /**
     * 上传
     */
    String UPLOAD = "上传";


}
