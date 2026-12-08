package io.github.portaldalaran.kalimdor.framework.fio.excel.utils;



import cn.idev.excel.annotation.ExcelProperty;
import io.github.portaldalaran.kalimdor.framework.core.helper.DictHelper;
import io.github.portaldalaran.kalimdor.framework.fio.excel.annotation.DictFormat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 重用注解功能，把字典对应的label字段值，自动填充
 * @author shinyatime
 */
public class DictConvertUtils {
    /**
     * 填充宝典注解和label值，model和excelClass的DictFormat注解字段数不一致时，会忽略不在model中
     * model和excelClass的class可以是一样，也可以是包含关系,
     * model是实体对象不一定有EasyExcel注解
     *
     * @param model      导入数据实体
     * @param excelClass excel数据实体类型
     * @param <T>
     * @throws Exception
     */
    public static <T> void fill(T model, Class<?> excelClass) throws Exception {
        Field[] fieldList = excelClass.getDeclaredFields();
        List<Field> modelFieldList = Arrays.asList(model.getClass().getDeclaredFields());
        for (Field field : fieldList) {
            DictFormat dictFormat = field.getAnnotation(DictFormat.class);
            ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
            Field modelField = modelFieldList.stream().filter(temp -> temp.getName().equalsIgnoreCase(field.getName())).findFirst().orElse(null);

            //实体里边有，且class也有，通常是都有，这里应对某些特殊情况
            if (Objects.nonNull(dictFormat) && Objects.nonNull(modelField)) {
                String filedLabel = modelField.getName() + "Label";
                Field modelLabelField = modelFieldList.stream().filter(temp -> temp.getName().equalsIgnoreCase(filedLabel)).findFirst().orElse(null);
                if (Objects.isNull(modelLabelField)) {
                    continue;
                }
                String dictType = dictFormat.value();
                try {
                    modelField.setAccessible(true);
                    Object value = modelField.get(model);
                    if (Objects.nonNull(value)) {
                        String label = DictHelper.parseDictDataValue(dictType, value.toString());
                        modelLabelField.setAccessible(true);
                        modelLabelField.set(model, label);
                    }
                } catch (Exception e) {
                    throw new Exception(excelProperty.value()[0] + ",该项数据不符合录入规范");
                }
            }
        }
    }

}
