package io.github.portaldalaran.kalimdor.system.controller.miniapp.dict;

import io.github.portaldalaran.kalimdor.framework.core.enums.CommonStatusEnum;
import io.github.portaldalaran.kalimdor.system.dal.dataobject.dict.DictDataDO;
import io.github.portaldalaran.kalimdor.system.service.dict.DictDataService;
import io.github.portaldalaran.kalimdor.system.support.MockMvcTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link MiniappDictDataController} 切片：按类型只返回启用的字典数据。
 *
 * @author aohee@163.com
 */
@ExtendWith(MockitoExtension.class)
class MiniappDictDataControllerTest extends MockMvcTestSupport {

    @Mock
    private DictDataService dictDataService;

    @InjectMocks
    private MiniappDictDataController controller;

    @BeforeEach
    void setUp() {
        initMockMvc(controller);
    }

    @Test
    @DisplayName("按类型返回启用字典的标签")
    void listByType() throws Exception {
        DictDataDO data = new DictDataDO();
        data.setId(11L);
        data.setLabel("男");
        data.setValue("1");
        data.setDictType("system_user_sex");
        when(dictDataService.getDictDataList(CommonStatusEnum.ENABLE.getCode(), "system_user_sex"))
                .thenReturn(List.of(data));

        mockMvc.perform(get("/system/dict-data/type").param("type", "system_user_sex"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].label").value("男"))
                .andExpect(jsonPath("$.data[0].value").value("1"));

        verify(dictDataService).getDictDataList(eq(CommonStatusEnum.ENABLE.getCode()), eq("system_user_sex"));
    }

    @Test
    @DisplayName("缺少字典类型时返回 400")
    void missingType() throws Exception {
        mockMvc.perform(get("/system/dict-data/type"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
