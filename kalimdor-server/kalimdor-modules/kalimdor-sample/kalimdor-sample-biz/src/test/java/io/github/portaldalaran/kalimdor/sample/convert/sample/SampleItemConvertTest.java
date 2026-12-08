package io.github.portaldalaran.kalimdor.sample.convert.sample;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemRespVO;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemSaveReqVO;
import io.github.portaldalaran.kalimdor.sample.controller.miniapp.sample.vo.SampleItemMiniappRespVO;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link SampleItemConvert} 契约窄测——直接用 MapStruct 生成的实现，不 Mock。
 * <p>
 * 每一个 convert 方法的契约：null 输入 → null；字段映射完整；MiniappRespVO 不拷 sort/status。
 */
class SampleItemConvertTest {

    private final SampleItemConvert convert = SampleItemConvert.INSTANCE;

    @Nested
    @DisplayName("convertDOBySaveReqVO")
    class ConvertDO {

        @Test
        @DisplayName("null → null")
        void nullSource() {
            assertThat(convert.convertDOBySaveReqVO(null)).isNull();
        }

        @Test
        @DisplayName("所有字段完整拷贝")
        void fullCopy() {
            SampleItemSaveReqVO req = new SampleItemSaveReqVO();
            req.setId(7L);
            req.setTitle("title");
            req.setSummary("sum");
            req.setContent("content");
            req.setCoverUrl("http://x.jpg");
            req.setSort(3);
            req.setStatus(0);

            SampleItemDO result = convert.convertDOBySaveReqVO(req);

            assertThat(result.getId()).isEqualTo(7L);
            assertThat(result.getTitle()).isEqualTo("title");
            assertThat(result.getSummary()).isEqualTo("sum");
            assertThat(result.getContent()).isEqualTo("content");
            assertThat(result.getCoverUrl()).isEqualTo("http://x.jpg");
            assertThat(result.getSort()).isEqualTo(3);
            assertThat(result.getStatus()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("convertResp")
    class ConvertResp {

        @Test
        @DisplayName("null → null")
        void nullSource() {
            assertThat(convert.convertResp(null)).isNull();
        }

        @Test
        @DisplayName("DO → RespVO，createTime 也拷贝")
        void copyWithCreateTime() {
            LocalDateTime t = LocalDateTime.of(2026, 11, 25, 10, 30);
            SampleItemDO d = SampleItemDO.builder()
                    .id(1L).title("t").summary("s").content("c")
                    .coverUrl("u").sort(5).status(1).build();
            d.setCreateTime(t); // Lombok @Builder 不继承父类字段，用 setter 补

            SampleItemRespVO r = convert.convertResp(d);

            assertThat(r.getCreateTime()).isEqualTo(t);
            assertThat(r.getSort()).isEqualTo(5);
            assertThat(r.getStatus()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("convertPage / convertMiniapp / convertMiniappList")
    class PageAndMiniapp {

        @Test
        @DisplayName("convertPage null → null")
        void pageNull() {
            assertThat(convert.convertPage(null)).isNull();
        }

        @Test
        @DisplayName("convertPage total 和 list 都对")
        void pageCopy() {
            SampleItemDO d1 = SampleItemDO.builder().id(1L).title("a").build();
            SampleItemDO d2 = SampleItemDO.builder().id(2L).title("b").build();
            PageResult<SampleItemDO> page = new PageResult<>(List.of(d1, d2), 99L);

            PageResult<SampleItemRespVO> out = convert.convertPage(page);

            assertThat(out.getTotal()).isEqualTo(99L);
            assertThat(out.getList()).hasSize(2);
            assertThat(out.getList().get(0).getTitle()).isEqualTo("a");
            assertThat(out.getList().get(1).getTitle()).isEqualTo("b");
        }

        @Test
        @DisplayName("convertMiniapp null → null")
        void miniappNull() {
            assertThat(convert.convertMiniapp(null)).isNull();
        }

        @Test
        @DisplayName("convertMiniapp 不拷 sort/status——MiniappRespVO 无这两个字段")
        void miniappMissingFields() {
            SampleItemDO d = SampleItemDO.builder()
                    .id(9L).title("t").summary("s").content("c")
                    .coverUrl("u").sort(7).status(1).build();

            SampleItemMiniappRespVO r = convert.convertMiniapp(d);

            assertThat(r.getId()).isEqualTo(9L);
            assertThat(r.getTitle()).isEqualTo("t");
            assertThat(r.getSummary()).isEqualTo("s");
            assertThat(r.getContent()).isEqualTo("c");
            assertThat(r.getCoverUrl()).isEqualTo("u");
            // sort/status 根本不在 SampleItemMiniappRespVO 里
        }

        @Test
        @DisplayName("convertMiniappList null → null；空列表 → 空列表")
        void miniappListNullOrEmpty() {
            assertThat(convert.convertMiniappList(null)).isNull();
            assertThat(convert.convertMiniappList(Collections.emptyList())).isEmpty();
        }
    }
}
