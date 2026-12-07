package cool.houge.lang.helidon;

import cool.houge.lang.error.BizCodeException;
import cool.houge.lang.error.BizCodes;
import cool.houge.lang.page.Page;
import cool.houge.lang.page.Sort;
import cool.houge.lang.time.DateRange;
import cool.houge.lang.time.LocalDateRange;
import io.helidon.common.mapper.MapperException;
import io.helidon.common.mapper.Value;
import io.helidon.webserver.http.ServerRequest;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/// Helidon 请求参数的通用读取接口。
///
/// 控制器可以实现本接口，直接读取分页、日期范围、路径参数及查询参数。
/// 空白的单值参数视为缺失；无效的查询参数转换为
/// `BizCodeException(BizCodes.INVALID_ARGUMENT)`。本接口只负责参数读取，
/// 不处理认证、全局上下文或对象校验。
public interface WebSupport {

    /// 从 `page`、`page_size`、`include_total` 和 `sort` 解析分页请求。
    ///
    /// 缺失时使用 `Page` 默认值；`include_total` 使用 `queryBoolean` 的解析规则。
    /// 数字格式错误时抛出 `INVALID_ARGUMENT`，页码或条数非正时由 `Page` 拒绝。
    ///
    /// @param request Helidon 请求
    /// @return 分页请求
    default Page page(ServerRequest request) {
        return Page.of(
                queryInt(request, "page"),
                queryInt(request, "page_size"),
                queryBoolean(request, "include_total"),
                sort(request));
    }

    /// 解析重复的 `sort` 参数，未提供时返回空排序。
    ///
    /// @param request Helidon 请求
    /// @return 排序条件
    default Sort sort(ServerRequest request) {
        var query = request.query();
        return query.contains("sort") ? Sort.of(query.all("sort")) : Sort.unsorted();
    }

    /// 从请求中提取基准 URL（scheme、host 及非默认端口）。
    ///
    /// HTTP 的 80 端口与 HTTPS 的 443 端口不追加到 URL；
    /// 返回值不包含路径、查询参数或片段。
    ///
    /// @param request Helidon 请求
    /// @return 请求的基准 URL
    default String requestBaseUrl(ServerRequest request) {
        var uri = request.requestedUri();
        var builder = new StringBuilder(64).append(uri.scheme()).append("://").append(uri.host());
        var port = uri.port();
        if (request.isSecure() ? port != 443 : port != 80) {
            builder.append(':').append(port);
        }
        return builder.toString();
    }

    /// 使用默认参数名 `start_date` 和 `end_date` 解析日期范围。
    ///
    /// @param request Helidon 请求
    /// @return 包含两端的日期范围，缺失时为 `DateRange.EMPTY`
    default DateRange dateRange(ServerRequest request) {
        return dateRange(request, "start_date", "end_date");
    }

    /// 解析可缺失一端的日期范围；格式错误时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param startParam 起始日期参数名
    /// @param endParam 结束日期参数名
    /// @return 日期范围
    default DateRange dateRange(ServerRequest request, String startParam, String endParam) {
        String start = queryString(request, startParam);
        String end = queryString(request, endParam);
        try {
            return DateRange.ofNullable(start, end);
        } catch (IllegalArgumentException e) {
            throw invalidQuery(startParam + "/" + endParam, e);
        }
    }

    /// 使用默认参数名 `start_date` 和 `end_date` 解析本地日期范围。
    ///
    /// @param request Helidon 请求
    /// @return 本地日期范围，缺失时为 `LocalDateRange.EMPTY`
    default LocalDateRange localDateRange(ServerRequest request) {
        return localDateRange(request, "start_date", "end_date");
    }

    /// 解析可缺失一端的 ISO 本地日期范围；格式错误时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param startParam 起始日期参数名
    /// @param endParam 结束日期参数名
    /// @return 本地日期范围
    default LocalDateRange localDateRange(ServerRequest request, String startParam, String endParam) {
        String start = queryString(request, startParam);
        String end = queryString(request, endParam);
        try {
            return LocalDateRange.ofNullable(start, end);
        } catch (IllegalArgumentException e) {
            throw invalidQuery(startParam + "/" + endParam, e);
        }
    }

    /// 读取布尔路径参数，使用 Helidon 的布尔值转换规则。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 布尔值
    default boolean pathBoolean(ServerRequest request, String name) {
        try {
            return pathArg(request, name).asBoolean().get();
        } catch (MapperException e) {
            throw invalidQuery(name, e);
        }
    }

    /// 读取整数路径参数，转换失败时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 整数值
    default int pathInt(ServerRequest request, String name) {
        try {
            return pathArg(request, name).asInt().get();
        } catch (MapperException e) {
            throw invalidQuery(name, e);
        }
    }

    /// 读取长整数路径参数，转换失败时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 长整数值
    default long pathLong(ServerRequest request, String name) {
        try {
            return pathArg(request, name).asLong().get();
        } catch (MapperException e) {
            throw invalidQuery(name, e);
        }
    }

    /// 读取字符串路径参数。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 参数值
    default String pathString(ServerRequest request, String name) {
        return pathArg(request, name).get();
    }

    /// 获取 Helidon 路径参数值，以便使用其他内置类型转换。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 路径参数
    default Value<String> pathArg(ServerRequest request, String name) {
        return request.path().pathParameters().first(name);
    }

    /// 读取并去除首尾空白；缺失或空白时返回 `null`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 参数值，缺失时为 `null`
    default String queryString(ServerRequest request, String name) {
        String value = request.query().first(name).orElse(null);
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /// 读取字符串查询参数，缺失时返回默认值。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param defaultValue 默认值
    /// @return 参数值或默认值
    default String queryString(ServerRequest request, String name, String defaultValue) {
        String value = queryString(request, name);
        return value == null ? defaultValue : value;
    }

    /// 读取并映射字符串查询参数，转换错误时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param mapper 转换函数
    /// @param <T> 结果类型
    /// @return 转换后的值，缺失时为 `null`
    default <T> T queryString(ServerRequest request, String name, Function<String, T> mapper) {
        return mapQuery(name, queryString(request, name), mapper);
    }

    /// 解析布尔查询参数：忽略大小写的 `true`、`yes`、`y` 和 `1`
    /// 返回 `true`，其他非空白值一律返回 `false`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 布尔值，缺失时为 `null`
    default Boolean queryBoolean(ServerRequest request, String name) {
        return queryString(request, name, value -> switch (value.toLowerCase(Locale.ROOT)) {
            case "true", "yes", "y", "1" -> true;
            default -> false;
        });
    }

    /// 读取布尔查询参数，缺失时使用默认值。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param defaultValue 默认值
    /// @return 布尔值或默认值
    default boolean queryBoolean(ServerRequest request, String name, boolean defaultValue) {
        Boolean value = queryBoolean(request, name);
        return value == null ? defaultValue : value;
    }

    /// 读取并映射布尔查询参数。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param mapper 转换函数
    /// @param <T> 结果类型
    /// @return 映射结果，缺失时为 `null`
    default <T> T queryBoolean(ServerRequest request, String name, Function<Boolean, T> mapper) {
        return mapQuery(name, queryBoolean(request, name), mapper);
    }

    /// 解析整数查询参数，格式错误时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 整数值，缺失时为 `null`
    default Integer queryInt(ServerRequest request, String name) {
        return queryString(request, name, Integer::valueOf);
    }

    /// 读取整数查询参数，缺失时返回默认值。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param defaultValue 默认值
    /// @return 整数值或默认值
    default int queryInt(ServerRequest request, String name, int defaultValue) {
        Integer value = queryInt(request, name);
        return value == null ? defaultValue : value;
    }

    /// 读取并映射整数查询参数。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param mapper 转换函数
    /// @param <T> 结果类型
    /// @return 映射结果，缺失时为 `null`
    default <T> T queryInt(ServerRequest request, String name, Function<Integer, T> mapper) {
        return mapQuery(name, queryInt(request, name), mapper);
    }

    /// 解析长整数查询参数，格式错误时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 长整数值，缺失时为 `null`
    default Long queryLong(ServerRequest request, String name) {
        return queryString(request, name, Long::valueOf);
    }

    /// 读取长整数查询参数，缺失时返回默认值。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param defaultValue 默认值
    /// @return 长整数值或默认值
    default long queryLong(ServerRequest request, String name, long defaultValue) {
        Long value = queryLong(request, name);
        return value == null ? defaultValue : value;
    }

    /// 读取并映射长整数查询参数。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param mapper 转换函数
    /// @param <T> 结果类型
    /// @return 映射结果，缺失时为 `null`
    default <T> T queryLong(ServerRequest request, String name, Function<Long, T> mapper) {
        return mapQuery(name, queryLong(request, name), mapper);
    }

    /// 获取必填字符串参数，缺失时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 参数值
    default String requireQueryString(ServerRequest request, String name) {
        return requireQuery(name, queryString(request, name));
    }

    /// 获取并映射必填字符串参数。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param mapper 转换函数
    /// @param <T> 结果类型
    /// @return 映射结果
    default <T> T requireQueryString(ServerRequest request, String name, Function<String, T> mapper) {
        return requireQuery(name, queryString(request, name, mapper));
    }

    /// 获取必填布尔参数，缺失时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 布尔值
    default boolean requireQueryBoolean(ServerRequest request, String name) {
        return requireQuery(name, queryBoolean(request, name));
    }

    /// 获取并映射必填布尔参数。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param mapper 转换函数
    /// @param <T> 结果类型
    /// @return 映射结果
    default <T> T requireQueryBoolean(ServerRequest request, String name, Function<Boolean, T> mapper) {
        return requireQuery(name, queryBoolean(request, name, mapper));
    }

    /// 获取必填整数参数，缺失时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 整数值
    default int requireQueryInt(ServerRequest request, String name) {
        return requireQuery(name, queryInt(request, name));
    }

    /// 获取并映射必填整数参数。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param mapper 转换函数
    /// @param <T> 结果类型
    /// @return 映射结果
    default <T> T requireQueryInt(ServerRequest request, String name, Function<Integer, T> mapper) {
        return requireQuery(name, queryInt(request, name, mapper));
    }

    /// 获取必填长整数参数，缺失时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 长整数值
    default long requireQueryLong(ServerRequest request, String name) {
        return requireQuery(name, queryLong(request, name));
    }

    /// 获取并映射必填长整数参数。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param mapper 转换函数
    /// @param <T> 结果类型
    /// @return 映射结果
    default <T> T requireQueryLong(ServerRequest request, String name, Function<Long, T> mapper) {
        return requireQuery(name, queryLong(request, name, mapper));
    }

    /// 解析同名整数查询参数，过滤空白项；非法项抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 整数列表；未提供时为 `null`
    default List<Integer> queryIntList(ServerRequest request, String name) {
        List<String> values = queryStringList(request, name);
        return values == null ? null : values.stream().map(value -> mapQuery(name, value, Integer::valueOf)).toList();
    }

    /// 解析同名长整数查询参数，过滤空白项；非法项抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 长整数列表；未提供时为 `null`
    default List<Long> queryLongList(ServerRequest request, String name) {
        List<String> values = queryStringList(request, name);
        return values == null ? null : values.stream().map(value -> mapQuery(name, value, Long::valueOf)).toList();
    }

    /// 读取同名字符串查询参数，去除空白并过滤空项。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @return 不可变列表；未提供时为 `null`，仅包含空项时为空列表
    default List<String> queryStringList(ServerRequest request, String name) {
        var query = request.query();
        if (!query.contains(name)) {
            return null;
        }
        return query.all(name).stream().map(String::trim).filter(value -> !value.isEmpty()).toList();
    }

    /// 解析同名枚举查询参数，名称不匹配时抛出 `INVALID_ARGUMENT`。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param type 枚举类型
    /// @param <E> 枚举类型
    /// @return 枚举列表；未提供时为 `null`
    default <E extends Enum<E>> List<E> queryEnumList(ServerRequest request, String name, Class<E> type) {
        List<String> values = queryStringList(request, name);
        return values == null
                ? null
                : values.stream().map(value -> mapQuery(name, value, text -> Enum.valueOf(type, text))).toList();
    }

    /// 读取同名字符串查询参数，缺失时返回默认列表。
    ///
    /// @param request Helidon 请求
    /// @param name 参数名
    /// @param defaultValue 默认列表
    /// @return 参数列表或默认列表
    default List<String> queryStringList(ServerRequest request, String name, List<String> defaultValue) {
        List<String> values = queryStringList(request, name);
        return values == null ? defaultValue : values;
    }

    private static <S, T> T mapQuery(String name, S value, Function<S, T> mapper) {
        if (value == null) {
            return null;
        }
        try {
            return mapper.apply(value);
        } catch (RuntimeException e) {
            throw invalidQuery(name, e);
        }
    }

    private static <T> T requireQuery(String name, T value) {
        if (value == null) {
            throw new BizCodeException(BizCodes.INVALID_ARGUMENT, "缺少查询参数: " + name);
        }
        return value;
    }

    private static BizCodeException invalidQuery(String name, RuntimeException cause) {
        return new BizCodeException(BizCodes.INVALID_ARGUMENT, "查询参数 " + name + " 格式错误", cause);
    }
}
