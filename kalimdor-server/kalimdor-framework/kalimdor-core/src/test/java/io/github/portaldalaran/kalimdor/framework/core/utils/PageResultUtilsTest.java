package io.github.portaldalaran.kalimdor.framework.core.utils;

import io.github.portaldalaran.kalimdor.framework.core.pojo.PageResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link PageResultUtils} 可窄测的两个分支：source 为 null → null；peek 是否被应用。
 * <p>toBean 内部走 Spring BeanUtils.copyProperties，需真实 JavaBean 反射；
 * 这里用简单 POJO 验证转换链路跑通。
 */
class PageResultUtilsTest {

    @Test
    @DisplayName("source 为 null → 返回 null")
    void toBean_nullSource() {
        assertThat(PageResultUtils.toBean(null, Target.class)).isNull();
    }

    @Test
    @DisplayName("无 peek：返回同 total、list 已转换")
    void toBean_noPeek() {
        Source a = new Source(); a.setName("a");
        Source b = new Source(); b.setName("b");
        PageResult<Source> source = new PageResult<>(List.of(a, b), 42L);

        PageResult<Target> result = PageResultUtils.toBean(source, Target.class);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(42L);
        assertThat(result.getList()).extracting(Target::getName).containsExactly("a", "b");
    }

    @Test
    @DisplayName("有 peek：每个元素转换后再被 peek 消费")
    void toBean_withPeek() {
        Source s = new Source(); s.setName("x");
        PageResult<Source> source = new PageResult<>(List.of(s), 1L);
        StringBuilder sb = new StringBuilder();

        PageResult<Target> result = PageResultUtils.toBean(source, Target.class, t -> sb.append(t.getName()));

        assertThat(sb.toString()).isEqualTo("x");
        assertThat(result.getList()).singleElement().extracting(Target::getName).isEqualTo("x");
    }

    public static class Source {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    public static class Target {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
