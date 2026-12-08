package io.github.portaldalaran.kalimdor.framework.commons.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 字符串格式化工具类
 *
 * @author aohee@163.com
 */
public class StringFormatUtils {

    /**
     * 正则表达式，匹配 {} 中的变量
     */
    private static final Pattern PATTERN_PARAMS = Pattern.compile("\\{(.*?)}");
    /**
     * 正则表达式，匹配 {varName} 格式的占位符
     */
    private static final Pattern PATTERN_PLACEHOLDER = Pattern.compile("\\{([^{}]+)}");

    /**
     * 格式化文本，使用 {varName} 占位<br>
     * map = {a: "aValue", b: "bValue"} format("{a} and {b}", map) ---=》 aValue and bValue
     *
     * @param content 文本模板，被替换的部分用 {key} 表示
     * @param params  参数值对
     * @return 格式化后的文本
     */
    public static String format(String content, Map<?, ?> params) {

        if (content == null || params == null || params.isEmpty()) {
            return content;
        }
        StringBuilder result = new StringBuilder();
        Matcher matcher = PATTERN_PLACEHOLDER.matcher(content);

        while (matcher.find()) {
            String varName = matcher.group(1);
            Object value = params.get(varName);
            String replacement = (value != null) ? value.toString() : matcher.group(0);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);

        return result.toString();
    }

    /**
     * 取得内容中匹配的所有结果
     *
     * @param pattern 编译后的正则模式
     * @param content 被查找的内容
     * @param group   正则的分组
     * @return 结果列表
     * @since 3.0.6
     */
    public static List<String> findAll(Pattern pattern, String content, int group) {
        if (content == null) {
            return new ArrayList<>();
        }

        List<String> results = new ArrayList<>();
        Matcher matcher = pattern.matcher(content);

        while (matcher.find()) {
            if (matcher.groupCount() >= group) {
                results.add(matcher.group(group));
            }
        }

        return results;
    }
}
