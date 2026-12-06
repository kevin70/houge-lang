package cool.houge.lang.time;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/// 包含起止日期的本地日期范围；`null` 边界表示无界。
///
/// 适合筛选数据库的 `DATE` 字段，起始与结束日期均包含在范围内。
/// 若字段是时间戳，应使用 `DateRange` 并明确时区。
/// `EMPTY` 表示不限制日期，而不是没有匹配结果。
///
/// ```java
/// var range = LocalDateRange.ofNullable("2026-04-12", null);
/// var bounds = new java.util.ArrayList<java.time.LocalDate>();
/// range.applyFromTo(bounds::add, bounds::add);
/// ```
///
/// @param start 起始日期，包含在范围内
/// @param end 结束日期，包含在范围内
public record LocalDateRange(LocalDate start, LocalDate end) {
    /// 两端均无界的日期范围。
    public static final LocalDateRange EMPTY = new LocalDateRange(null, null);

    /// 校验起始日期不晚于结束日期。
    ///
    /// @throws IllegalArgumentException 起始日期晚于结束日期
    public LocalDateRange {
        if (start != null && end != null && start.isAfter(end)) {
            throw new IllegalArgumentException("start must not be after end");
        }
    }

    /// 解析可为空的 ISO 日期边界；两端均为空时返回 `EMPTY`。
    ///
    /// 格式为 `yyyy-MM-dd`。仅 `null` 和空字符串表示无界；
    /// 空白字符串或日期时间字符串均不是有效日期。
    ///
    /// @param start 起始日期，`null` 或空串表示无界
    /// @param end 结束日期，`null` 或空串表示无界
    /// @return 本地日期范围
    /// @throws IllegalArgumentException 日期格式无效或顺序颠倒
    public static LocalDateRange ofNullable(String start, String end) {
        if ((start == null || start.isEmpty()) && (end == null || end.isEmpty())) {
            return EMPTY;
        }
        return new LocalDateRange(parseDate(start), parseDate(end));
    }

    /// 判断两端是否均无界。
    ///
    /// @return 两端均无界时为 `true`
    public boolean isEmpty() {
        return start == null && end == null;
    }

    /// 获取可选的起始日期。
    ///
    /// @return 起始日期；无界时为空
    public Optional<LocalDate> from() {
        return Optional.ofNullable(start);
    }

    /// 获取可选的结束日期。
    ///
    /// @return 结束日期；无界时为空
    public Optional<LocalDate> to() {
        return Optional.ofNullable(end);
    }

    /// 分别对有界的起止日期调用回调。
    ///
    /// 先调用起始回调，再调用结束回调；无界的一侧不会触发回调。
    ///
    /// @param fromConsumer 起始日期的回调
    /// @param toConsumer 结束日期的回调
    public void applyFromTo(Consumer<LocalDate> fromConsumer, Consumer<LocalDate> toConsumer) {
        Objects.requireNonNull(fromConsumer, "fromConsumer");
        Objects.requireNonNull(toConsumer, "toConsumer");
        if (start != null) {
            fromConsumer.accept(start);
        }
        if (end != null) {
            toConsumer.accept(end);
        }
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date: " + value, e);
        }
    }
}
