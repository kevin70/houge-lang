package cool.houge.lang.page;

import java.util.List;
import java.util.Objects;
import org.sqids.Sqids;

/// 使用 Sqids 编码的分页游标，仅用于可逆编码，不能隐藏敏感数据。
///
/// 可存放一个或多个非负整数，适用于以最后一条记录的 ID、排序值等作为下一页起点的
/// keyset 分页。编码后的字符串适合放入 URL；空游标表示首页，调用 `token()` 得到 `null`。
/// 非法或空的游标字符串由 `fromToken` 转为空游标，而不是用于校验调用者身份。
///
/// ```java
/// String next = PageToken.of(20, 123L).token();
/// PageToken cursor = PageToken.fromToken(next);
/// if (!cursor.isEmpty()) {
///     long pageSize = cursor.first();
///     long lastId = cursor.second();
/// }
/// ```
///
/// Sqids 编码不提供加密、签名或防篡改保护，不能用于保存敏感数据。
///
/// @param values 非负整数列表；空列表表示首页
public record PageToken(List<Long> values) {
    private static final Sqids SQIDS = Sqids.builder().build();
    private static final PageToken EMPTY = new PageToken(List.of());

    /// 复制游标值并校验所有值非负。
    ///
    /// @throws NullPointerException 列表或其中的值为 `null`
    /// @throws IllegalArgumentException 存在负数
    public PageToken {
        values = List.copyOf(Objects.requireNonNull(values, "values"));
        if (values.stream().anyMatch(value -> value < 0)) {
            throw new IllegalArgumentException("cursor values must be non-negative");
        }
    }

    /// 解码分页游标。
    ///
    /// `null`、空字符串或无法解码为非负整数列表的字符串均返回空游标。
    /// 调用方可通过 `isEmpty()` 判断是否需要按首页处理。
    ///
    /// @param token Sqids 编码的游标
    /// @return 解码后的分页游标
    public static PageToken fromToken(String token) {
        if (token == null || token.isEmpty()) {
            return empty();
        }
        List<Long> decoded = SQIDS.decode(token);
        return decoded.isEmpty() ? empty() : new PageToken(decoded);
    }

    /// 创建包含一个值的游标，例如以最后一条记录的 ID 继续翻页。
    ///
    /// @param value 非负游标值
    /// @return 分页游标
    public static PageToken of(long value) {
        return new PageToken(List.of(value));
    }

    /// 创建包含两个值的游标，例如保存排序值及最后一条记录的 ID。
    ///
    /// @param first 第一个非负游标值
    /// @param second 第二个非负游标值
    /// @return 分页游标
    public static PageToken of(long first, long second) {
        return new PageToken(List.of(first, second));
    }

    /// 获取表示首页的空游标。
    ///
    /// @return 空游标
    public static PageToken empty() {
        return EMPTY;
    }

    /// 创建分页游标构建器。
    ///
    /// @return 构建器
    public static Builder builder() {
        return new Builder();
    }

    /// 将游标值编码为 URL 安全的 Sqids 字符串。
    ///
    /// 该字符串可以被解码回原值，不能用于保密或防篡改。
    ///
    /// @return Sqids 游标；空游标时为 `null`
    public String token() {
        return values.isEmpty() ? null : SQIDS.encode(values);
    }

    /// 判断游标是否为空。
    ///
    /// @return 没有游标值时为 `true`
    public boolean isEmpty() {
        return values.isEmpty();
    }

    /// 获取第一个游标值；调用前可使用 `isEmpty()` 判断是否为首页。
    ///
    /// @return 第一个值
    /// @throws IndexOutOfBoundsException 游标为空
    public long first() {
        return values.get(0);
    }

    /// 获取第二个游标值。
    ///
    /// @return 第二个值
    /// @throws IndexOutOfBoundsException 游标不足两个值
    public long second() {
        return values.get(1);
    }

    /// 分页游标构建器。
    public static final class Builder {
        private List<Long> values = List.of();

        private Builder() {}

        /// 设置游标值列表。
        ///
        /// @param values 非负整数列表
        /// @return 当前构建器
        public Builder values(List<Long> values) {
            this.values = values;
            return this;
        }

        /// 创建分页游标。
        ///
        /// @return 分页游标
        public PageToken build() {
            return new PageToken(values);
        }
    }
}
