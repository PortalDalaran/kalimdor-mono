package io.github.portaldalaran.kalimdor.framework.fio.excel.listener;


import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.context.AnalysisContext;
import cn.idev.excel.enums.CellDataTypeEnum;
import cn.idev.excel.event.AnalysisEventListener;
import cn.idev.excel.exception.ExcelDataConvertException;
import cn.idev.excel.metadata.CellExtra;
import cn.idev.excel.metadata.Head;
import cn.idev.excel.metadata.data.ReadCellData;
import cn.idev.excel.read.metadata.holder.ReadSheetHolder;
import cn.idev.excel.read.metadata.property.ExcelReadHeadProperty;
import io.github.portaldalaran.kalimdor.framework.commons.clazz.ReflectionUtils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.fio.constant.ErrorCodeFioConstants;
import io.github.portaldalaran.kalimdor.framework.fio.excel.dto.ImportExcelHeadCellDTO;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;


/**
 * excel多行头导入，公共listener
 *
 * @author aohee@163.com
 * @description 与注解@ExcelProperty(value = {"损益", "边际贡献率", "据实"})，同步使用，其中{"损益", "边际贡献率", "据实"}对应多行，如后续行为合并项，则为空或者忽略
 * @time 2021/3/27 16:17
 */
@Slf4j
public class ExcelMultiHeadImportByListListener<T> extends AnalysisEventListener<T> {
    /**
     * 每隔5条存储数据库，实际使用中可以3000条，然后清理list ，方便内存回收
     */
    List<T> list;
    /**
     * 暂存多表头配置
     */
    private final Map<Integer, ImportExcelHeadCellDTO> headKeyMap = new HashMap<>();

    /**
     * 暂存多表头的field
     */
    private final Map<String, Field> headKeyFieldMap = new HashMap<>();

    public ExcelMultiHeadImportByListListener(Class<?> clazz, List<T> list) {
        List<Field> fieldList = ReflectionUtils.getDeclaredFields(clazz);
        for (Field field : fieldList) {
            //根据注解找对应的field
            ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
            if (excelProperty != null) {
                String key = String.join("", excelProperty.value());
                headKeyFieldMap.put(key, field);
            }
        }
        this.list = list;
    }

    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        initHead(headMap);

        ReadSheetHolder readSheetHolder = context.readSheetHolder();
        //当多行头整完后，重新拼装HeadMap
        if (readSheetHolder.getRowIndex() == (readSheetHolder.getHeadRowNumber() - 1)) {
            ExcelReadHeadProperty excelHeadPropertyData = context.readSheetHolder().excelReadHeadProperty();
            Map<Integer, Head> map = new HashMap<>(headMap.size());
            for (Map.Entry<Integer, ImportExcelHeadCellDTO> entry : headKeyMap.entrySet()) {
                ImportExcelHeadCellDTO headCell = entry.getValue();
                if (headCell.getField() != null) {
                    Head head = new Head(entry.getKey(), headCell.getField(), headCell.getField().getName(), headCell.getValues(), true, true);
                    map.put(entry.getKey(), head);
                }
            }
            excelHeadPropertyData.setHeadMap(map);
        }

        log.info("解析到一条头数据:{}", JsonUtils.toJsonString(headMap));
    }

    /**
     * 初始化多行表头
     *
     * @param headMap
     */
    private void initHead(Map<Integer, ReadCellData<?>> headMap) {
        String tempHead = "";
        for (Map.Entry<Integer, ReadCellData<?>> entry : headMap.entrySet()) {
            ImportExcelHeadCellDTO headCell;
            if (headKeyMap.containsKey(entry.getKey())) {
                headCell = headKeyMap.get(entry.getKey());
            } else {
                headCell = new ImportExcelHeadCellDTO();
                headCell.setCellIndex(entry.getKey());
            }
            if (entry.getValue().getType() != CellDataTypeEnum.EMPTY) {
                tempHead = entry.getValue().getStringValue();
            }

            headCell.addCellValue(tempHead);
            headCell.setKey(String.join("", headCell.getValues()));

            if (headCell.getField() == null && headKeyFieldMap.containsKey(headCell.getKey())) {
                headCell.setField(headKeyFieldMap.get(headCell.getKey()));

            }
            headKeyMap.put(entry.getKey(), headCell);
        }


    }

    /**
     * 这个每一条数据解析都会来调用
     *
     * @param entity          one row value. Is is same as {@link AnalysisContext#readRowHolder()}
     * @param analysisContext
     */
    @Override
    public void invoke(T entity, AnalysisContext analysisContext) {
        log.debug("解析到一条数据:{}", JsonUtils.toJsonString(entity));
        list.add(entity);
    }

    @Override
    public void extra(CellExtra extra, AnalysisContext context) {
        log.debug("第{}行{}列数据{}", extra.getRowIndex(), extra.getColumnIndex(), extra.getText());
        super.extra(extra, context);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        log.info("所有数据解析完成！");
    }

    /**
     * 在转换异常 获取其他异常下会调用本接口。抛出异常则停止读取。如果这里不抛出异常则 继续读取下一行。
     *
     * @param e       Exception
     * @param context AnalysisContext
     */
    @Override
    public void onException(Exception e, AnalysisContext context) {
        log.error("解析失败:{}", e.getMessage());

        // 如果是某一个单元格的转换异常 能获取到具体行号
        // 如果要获取头的信息 配合invokeHeadMap使用
        if (e instanceof ExcelDataConvertException excelDataConvertException) {
            log.error("第{}行，第{}列解析异常，数据为:{}", excelDataConvertException.getRowIndex(), excelDataConvertException.getColumnIndex(), excelDataConvertException.getCellData());
            throw exception(ErrorCodeFioConstants.EXCEL_CONVERT_FAILED, excelDataConvertException.getRowIndex(), excelDataConvertException.getColumnIndex(), excelDataConvertException.getCellData());
        }
    }
}
