package io.github.portaldalaran.kalimdor.framework.commons.utils;

import lombok.Data;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BeanUtilsToBeanTest {
    @Test
    void toBean_shouldCopyProperties() {
        Source source = new Source();
        source.setId(1L);
        source.setName("foo");

        Target target = BeanUtils.toBean(source, Target.class);
        assertNotNull(target);
        assertEquals(source.getId(), target.getId());
        assertEquals(source.getName(), target.getName());
    }

    @Test
    void toBean_whenSourceIsNull_shouldReturnNull() {
        Target nullTarget = BeanUtils.toBean((Object) null, Target.class);
        assertNull(nullTarget);
    }

    @Data
    public static class Source {
        private Long id;
        private String name;


    }

    @Data
    public static class Target {
        private Long id;
        private String name;


    }
}
