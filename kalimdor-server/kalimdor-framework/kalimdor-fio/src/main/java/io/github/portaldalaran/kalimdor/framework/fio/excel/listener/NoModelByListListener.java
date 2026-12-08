package io.github.portaldalaran.kalimdor.framework.fio.excel.listener;

import cn.idev.excel.context.AnalysisContext;
import cn.idev.excel.event.AnalysisEventListener;
import cn.idev.excel.exception.ExcelDataConvertException;
import cn.idev.excel.metadata.CellExtra;
import cn.idev.excel.metadata.data.ReadCellData;
import cn.idev.excel.util.ConverterUtils;
import io.github.portaldalaran.kalimdor.framework.commons.json.JsonUtils;
import io.github.portaldalaran.kalimdor.framework.fio.constant.ErrorCodeFioConstants;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

import static io.github.portaldalaran.kalimdor.framework.core.utils.ServiceExceptionUtils.exception;


/**
 * @author shinyatime
 */
@Slf4j
public class NoModelByListListener extends AnalysisEventListener<Map<Integer, String>> {

    /**
     * 每隔5条存储数据库，实际使用中可以3000条，然后清理list ，方便内存回收
     */
    List<Map<Integer, String>> bodyList;
    Map<Integer, String> headMap;

    public NoModelByListListener(List<Map<Integer, String>> bodyList) {
        this.bodyList = bodyList;
    }

    public NoModelByListListener(Map<Integer, String> headMap, List<Map<Integer, String>> bodyList) {
        this.bodyList = bodyList;
        this.headMap = headMap;
    }

    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        log.info("解析到一条头数据:{}", JsonUtils.toJsonString(headMap));
        // 如果想转成成 Map<Integer,String>
        // 方案1： 不要implements ReadListener 而是 extends AnalysisEventListener
        // 方案2： 调用 ConverterUtils.convertToStringMap(headMap, context) 自动会转换
        this.headMap.putAll(ConverterUtils.convertToStringMap(headMap, context));

    }

    /**
     * 这个每一条数据解析都会来调用
     *
     * @param data    one row value. Is is same as {@link AnalysisContext#readRowHolder()}
     * @param context
     */
    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        log.debug("解析到一条数据:{}", JsonUtils.toJsonString(data));
        bodyList.add(data);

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
     * @param e
     * @param context
     * @throws Exception
     */
    @Override
    public void onException(Exception e, AnalysisContext context) {
        log.error("解析失败:{}", e.getMessage());

        // 如果是某一个单元格的转换异常 能获取到具体行号
        // 如果要获取头的信息 配合invokeHeadMap使用
        if (e instanceof ExcelDataConvertException excelDataConvertException) {
            log.error("第{}行，第{}列解析异常，数据为:{}", excelDataConvertException.getRowIndex(),
                    excelDataConvertException.getColumnIndex(), excelDataConvertException.getCellData());
            throw exception(ErrorCodeFioConstants.EXCEL_CONVERT_FAILED, excelDataConvertException.getRowIndex(),
                    excelDataConvertException.getColumnIndex(),
                    excelDataConvertException.getCellData());
        }
    }
}
