package cool.houge.lang;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import lombok.experimental.UtilityClass;

/// URI 查询参数拼接工具。
///
/// 对参数名和值使用 UTF-8 的表单 URL 编码，保留原有查询串并根据 URI
/// 的结尾选择 `?` 或 `&`。此工具不解析 URI，也不处理片段（fragment）。
@UtilityClass
public class UriUtils {

    /// 向不带片段标识的 URI 追加 UTF-8 表单编码的查询参数。
    ///
    /// 参数集合为空时原样返回 URI；此时不会检查 URI 是否包含片段。
    /// URI 末尾已有 `?` 或 `&` 时不会重复添加分隔符。
    /// 参数名和值遵循 `URLEncoder` 的表单编码规则，例如空格编码为 `+`；
    /// 参数顺序由传入映射的迭代顺序决定。
    ///
    /// ```java
    /// var args = new java.util.LinkedHashMap<String, String>();
    /// args.put("a b", "x&y");
    /// String result = UriUtils.appendQueryParameters("/items?active=1", args);
    /// // /items?active=1&a+b=x%26y
    /// ```
    ///
    /// @param uri 非空白 URI，不得包含 `#` 片段标识
    /// @param parameters 待追加的参数映射，键和值不得为 `null`
    /// @return 追加查询参数后的 URI
    /// @throws IllegalArgumentException URI 为空白或包含片段标识
    public static String appendQueryParameters(String uri, Map<String, String> parameters) {
        Objects.requireNonNull(uri, "uri");
        Objects.requireNonNull(parameters, "parameters");
        if (uri.isBlank()) {
            throw new IllegalArgumentException("URI must not be blank");
        }
        if (parameters.isEmpty()) {
            return uri;
        }
        if (uri.contains("#")) {
            throw new IllegalArgumentException("URI must not contain a fragment");
        }
        StringBuilder result = new StringBuilder(uri);
        char separator = uri.contains("?") ? '&' : '?';
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            if (result.charAt(result.length() - 1) != '?' && result.charAt(result.length() - 1) != '&') {
                result.append(separator);
            }
            result.append(encode(entry.getKey())).append('=').append(encode(entry.getValue()));
            separator = '&';
        }
        return result.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(Objects.requireNonNull(value, "parameter"), StandardCharsets.UTF_8);
    }
}
