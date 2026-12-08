package io.github.portaldalaran.kalimdor.framework.fio.excel.dto;

import lombok.Data;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 导入Excel表头 DTO
 *
 * @author aohee@163.com
 */
@Data
public class ImportExcelHeadCellDTO {
    /**
     * 列序号
     */
    private Integer cellIndex;
    /**
     * 合并values的key
     */
    private String key;
    /**
     * 行头的value列表，多行头对应row的index
     */
    private List<String> values;

    private Field field;

    public void addCellValue(String value) {
        if (values == null) {
            values = new ArrayList<>();
        }
        values.add(value);
    }

}
