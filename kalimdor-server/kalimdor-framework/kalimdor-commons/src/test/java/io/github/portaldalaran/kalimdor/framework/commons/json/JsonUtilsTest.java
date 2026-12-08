package io.github.portaldalaran.kalimdor.framework.commons.json;

import com.fasterxml.jackson.core.type.TypeReference;
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JsonUtilsTest {

    @Test
    void parseObject_withTypeReference_shouldParseMealPlanList() {
        String value = """
                [{"id":1,"planName":"1号餐","type":1,"dailyPrice":11,"diningPlace":"234","mealRemark":"123","sortNo":1,"status":0}]
                """;

        List<MealPlanItem> result = JsonUtils.parseObject(value, new TypeReference<>() {
        });

        assertNotNull(result);
        assertEquals(1, result.size());

        MealPlanItem item = result.get(0);
        assertEquals(1L, item.getId());
        assertEquals("1号餐", item.getPlanName());
        assertEquals(1, item.getType());
        assertEquals(11, item.getDailyPrice());
        assertEquals("234", item.getDiningPlace());
        assertEquals("123", item.getMealRemark());
        assertEquals(1, item.getSortNo());
        assertEquals(0, item.getStatus());
    }

    @Data
    static class MealPlanItem {
        private Long id;
        private String planName;
        private Integer type;
        private Integer dailyPrice;
        private String diningPlace;
        private String mealRemark;
        private Integer sortNo;
        private Integer status;
    }
}
