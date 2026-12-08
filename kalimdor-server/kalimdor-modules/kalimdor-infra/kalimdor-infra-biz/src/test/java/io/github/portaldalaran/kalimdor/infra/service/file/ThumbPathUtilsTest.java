package io.github.portaldalaran.kalimdor.infra.service.file;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link ThumbPathUtils} 与 {@link ThumbSize} 纯函数窄测——路径推导与档位解析。
 */
class ThumbPathUtilsTest {

    @Nested
    @DisplayName("derive 主图 → 缩略图")
    class Derive {

        @Test
        @DisplayName("正常路径保留目录，只改文件名")
        void normal() {
            assertThat(ThumbPathUtils.derive("20260824/photo_123.jpg", ThumbSize.T400))
                    .isEqualTo("20260824/photo_123_t400.jpg");
        }

        @Test
        @DisplayName("反斜杠路径统一为正斜杠")
        void backslash() {
            assertThat(ThumbPathUtils.derive("20260824\\photo_123.png", ThumbSize.T1080))
                    .isEqualTo("20260824/photo_123_t1080.jpg");
        }

        @Test
        @DisplayName("没有目录时直接拼后缀")
        void noDir() {
            assertThat(ThumbPathUtils.derive("photo.jpeg", ThumbSize.T400))
                    .isEqualTo("photo_t400.jpg");
        }

        @Test
        @DisplayName("已是该档位 → 幂等返回")
        void idempotent() {
            assertThat(ThumbPathUtils.derive("20260824/photo_123_t400.jpg", ThumbSize.T400))
                    .isEqualTo("20260824/photo_123_t400.jpg");
        }

        @Test
        @DisplayName("非图片扩展名 → null")
        void notImage() {
            assertThat(ThumbPathUtils.derive("20260824/doc.txt", ThumbSize.T400)).isNull();
        }

        @Test
        @DisplayName("空路径 / null 档位 → null")
        void invalidArgs() {
            assertThat(ThumbPathUtils.derive(null, ThumbSize.T400)).isNull();
            assertThat(ThumbPathUtils.derive("  ", ThumbSize.T400)).isNull();
            assertThat(ThumbPathUtils.derive("a.jpg", null)).isNull();
        }
    }

    @Nested
    @DisplayName("toMainBody 缩略图 → 主图主体名")
    class ToMainBody {

        @Test
        @DisplayName("去掉档位后缀")
        void normal() {
            assertThat(ThumbPathUtils.toMainBody("20260824/photo_123_t400.jpg", ThumbSize.T400))
                    .isEqualTo("20260824/photo_123");
        }

        @Test
        @DisplayName("后缀不匹配 → null")
        void wrongSuffix() {
            assertThat(ThumbPathUtils.toMainBody("20260824/photo_123_t400.jpg", ThumbSize.T1080)).isNull();
        }

        @Test
        @DisplayName("空路径 / null 档位 → null")
        void invalidArgs() {
            assertThat(ThumbPathUtils.toMainBody(null, ThumbSize.T400)).isNull();
            assertThat(ThumbPathUtils.toMainBody("a.jpg", null)).isNull();
        }
    }

    @Nested
    @DisplayName("isImagePath / isThumb")
    class Predicates {

        @Test
        @DisplayName("图片扩展名大小写不敏感")
        void imagePath() {
            assertThat(ThumbPathUtils.isImagePath("a/b.JPG")).isTrue();
            assertThat(ThumbPathUtils.isImagePath("a/b.webp")).isFalse();
            assertThat(ThumbPathUtils.isImagePath("a/b")).isFalse();
            assertThat(ThumbPathUtils.isImagePath(null)).isFalse();
        }

        @Test
        @DisplayName("缩略图按档位后缀识别")
        void thumb() {
            assertThat(ThumbPathUtils.isThumb("a/b_t400.jpg")).isTrue();
            assertThat(ThumbPathUtils.isThumb("a/b_t1080.png")).isTrue();
            assertThat(ThumbPathUtils.isThumb("a/b.jpg")).isFalse();
            assertThat(ThumbPathUtils.isThumb(" ")).isFalse();
        }
    }

    @Nested
    @DisplayName("ThumbSize.fromWidth")
    class FromWidth {

        @Test
        @DisplayName("已知宽度命中档位")
        void known() {
            assertThat(ThumbSize.fromWidth(400)).isEqualTo(ThumbSize.T400);
            assertThat(ThumbSize.fromWidth(1080)).isEqualTo(ThumbSize.T1080);
        }

        @Test
        @DisplayName("null 或未知宽度 → null")
        void unknown() {
            assertThat(ThumbSize.fromWidth(null)).isNull();
            assertThat(ThumbSize.fromWidth(999)).isNull();
        }
    }
}
