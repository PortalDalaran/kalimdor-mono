package io.github.portaldalaran.kalimdor.framework.fio.excel.utils;


import cn.idev.excel.metadata.Head;
import cn.idev.excel.write.handler.CellWriteHandler;
import cn.idev.excel.write.metadata.holder.WriteSheetHolder;
import cn.idev.excel.write.metadata.holder.WriteTableHolder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.util.PropertyPlaceholderHelper;

import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * 替换标题工具类
 *
 * @author shinyatime
 */
public class TitleCellWriteHandler implements CellWriteHandler {
    private final Map<String, String> titleMap;
    private final PropertyPlaceholderHelper propertyPlaceholderHelper = new PropertyPlaceholderHelper("${", "}");

    public TitleCellWriteHandler(Map<String, String> titleMap) {
        this.titleMap = titleMap;
    }

    @Override
    public void beforeCellCreate(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder,
                                 Row row, Head head, Integer integer, Integer integer1, Boolean aBoolean) {
        if (head != null) {
            List<String> titleNameList = head.getHeadNameList();
            if (CollectionUtils.isNotEmpty(titleNameList)) {
                titleMap.forEach((k, v) -> {
                    Properties properties = new Properties();
                    properties.setProperty(k, v);
                    titleNameList.replaceAll(value -> propertyPlaceholderHelper.replacePlaceholders(value, properties));
                });
            }
        }
    }

}