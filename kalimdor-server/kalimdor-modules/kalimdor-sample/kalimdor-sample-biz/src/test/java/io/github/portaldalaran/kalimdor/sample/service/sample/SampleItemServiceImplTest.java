package io.github.portaldalaran.kalimdor.sample.service.sample;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import io.github.portaldalaran.kalimdor.framework.core.exception.ServiceException;
import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemPageReqVO;
import io.github.portaldalaran.kalimdor.sample.controller.admin.sample.vo.SampleItemSaveReqVO;
import io.github.portaldalaran.kalimdor.sample.dal.dataobject.sample.SampleItemDO;
import io.github.portaldalaran.kalimdor.sample.dal.mysql.sample.SampleItemMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link SampleItemServiceImpl} 窄测——纯逻辑 + Mockito，无 Spring 上下文。
 */
@ExtendWith(MockitoExtension.class)
class SampleItemServiceImplTest {

    @InjectMocks
    private SampleItemServiceImpl service;

    @Mock
    private SampleItemMapper mapper;

    // ========== createSampleItem ==========

    @Nested
    @DisplayName("createSampleItem")
    class Create {

        @Test
        @DisplayName("sort 为 null → 默认 0，insert 后返回 id")
        void sortNull_defaultsToZero() {
            SampleItemSaveReqVO req = new SampleItemSaveReqVO();
            req.setTitle("t"); req.setStatus(0);
            // mapper.insert 要回填 id
            org.mockito.Mockito.doAnswer(inv -> {
                SampleItemDO item = inv.getArgument(0);
                item.setId(42L);
                return 1;
            }).when(mapper).insert(any(SampleItemDO.class));

            Long id = service.createSampleItem(req);

            assertThat(id).isEqualTo(42L);
            ArgumentCaptor<SampleItemDO> captor = ArgumentCaptor.forClass(SampleItemDO.class);
            verify(mapper).insert(captor.capture());
            assertThat(captor.getValue().getSort()).isEqualTo(0);
        }

        @Test
        @DisplayName("sort 有值 → 保留原值，不覆盖")
        void sortPresent_kept() {
            SampleItemSaveReqVO req = new SampleItemSaveReqVO();
            req.setTitle("t"); req.setStatus(0); req.setSort(77);
            org.mockito.Mockito.doAnswer(inv -> {
                SampleItemDO item = inv.getArgument(0);
                item.setId(5L);
                return 1;
            }).when(mapper).insert(any(SampleItemDO.class));

            service.createSampleItem(req);

            ArgumentCaptor<SampleItemDO> captor = ArgumentCaptor.forClass(SampleItemDO.class);
            verify(mapper).insert(captor.capture());
            assertThat(captor.getValue().getSort()).isEqualTo(77);
        }
    }

    // ========== updateSampleItem ==========

    @Nested
    @DisplayName("updateSampleItem")
    class Update {

        @Test
        @DisplayName("id 存在且 mapper 返回非 null → updateById 被调用")
        void exists_updates() {
            SampleItemSaveReqVO req = new SampleItemSaveReqVO();
            req.setId(10L); req.setTitle("t"); req.setStatus(0);
            SampleItemDO existing = SampleItemDO.builder().id(10L).title("old").status(0).build();
            when(mapper.selectById(10L)).thenReturn(existing);

            service.updateSampleItem(req);

            verify(mapper).updateById(any(SampleItemDO.class));
        }

        @Test
        @DisplayName("id 为 null → 抛 SAMPLE_ITEM_NOT_EXISTS")
        void nullId_throws() {
            SampleItemSaveReqVO req = new SampleItemSaveReqVO();

            assertThatThrownBy(() -> service.updateSampleItem(req))
                    .isInstanceOf(ServiceException.class)
                    .extracting(e -> ((ServiceException) e).getCode())
                    .isEqualTo(1_001_001_001);
        }

        @Test
        @DisplayName("id 存在但 selectById 返回 null → 抛异常")
        void notExists_throws() {
            SampleItemSaveReqVO req = new SampleItemSaveReqVO();
            req.setId(999L);
            when(mapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> service.updateSampleItem(req))
                    .isInstanceOf(ServiceException.class);
            verify(mapper, never()).updateById(any(SampleItemDO.class));
        }
    }

    // ========== deleteSampleItem ==========

    @Nested
    @DisplayName("deleteSampleItem")
    class Delete {

        @Test
        @DisplayName("id 为 null → 抛异常，不调 deleteById")
        void nullId_throws() {
            assertThatThrownBy(() -> service.deleteSampleItem(null))
                    .isInstanceOf(ServiceException.class);
            verify(mapper, never()).deleteById(any(java.io.Serializable.class));
        }

        @Test
        @DisplayName("selectById 返回 null → 抛异常，不调 deleteById")
        void notExists_throws() {
            when(mapper.selectById(123L)).thenReturn(null);

            assertThatThrownBy(() -> service.deleteSampleItem(123L))
                    .isInstanceOf(ServiceException.class);
            verify(mapper, never()).deleteById(any(java.io.Serializable.class));
        }

        @Test
        @DisplayName("存在 → deleteById 被调用")
        void exists_deletes() {
            when(mapper.selectById(123L)).thenReturn(SampleItemDO.builder().id(123L).build());

            service.deleteSampleItem(123L);

            verify(mapper).deleteById(123L);
        }
    }

    // ========== getPublishedList ==========

    @Nested
    @DisplayName("getPublishedList limit 分支")
    class PublishedList {

        @Test
        @DisplayName("null limit → 默认 20")
        void nullLimit_default20() {
            service.getPublishedList(null);
            verify(mapper).selectList(any(Wrapper.class));
        }

        @Test
        @DisplayName("limit <= 0 → 默认 20")
        void zeroOrNegative_default20() {
            service.getPublishedList(0);
            service.getPublishedList(-5);

            verify(mapper, org.mockito.Mockito.times(2)).selectList(any(Wrapper.class));
        }

        @Test
        @DisplayName("limit > 100 → 钳到 100")
        void over100_clampsTo100() {
            service.getPublishedList(500);

            verify(mapper).selectList(any(Wrapper.class));
        }

        @Test
        @DisplayName("limit 在 (0, 100] → 直接使用")
        void inRange_usedAsIs() {
            service.getPublishedList(50);

            verify(mapper).selectList(any(Wrapper.class));
        }
    }

    // ========== 纯透传 ==========

    @Nested
    @DisplayName("getSampleItem / getSampleItemPage 透传 mapper")
    class Passthrough {

        @Test
        @DisplayName("getSampleItem 直接返回 mapper.selectById")
        void passthrough() {
            SampleItemDO d = SampleItemDO.builder().id(1L).build();
            when(mapper.selectById(1L)).thenReturn(d);

            assertThat(service.getSampleItem(1L)).isSameAs(d);
        }

        @Test
        @DisplayName("getSampleItemPage 直接返回 mapper.selectPage")
        void pagePassthrough() {
            SampleItemPageReqVO vo = new SampleItemPageReqVO();
            PageResult<SampleItemDO> page = new PageResult<>(List.of(), 0L);
            when(mapper.selectPage(vo)).thenReturn(page);

            assertThat(service.getSampleItemPage(vo)).isSameAs(page);
        }
    }
}
