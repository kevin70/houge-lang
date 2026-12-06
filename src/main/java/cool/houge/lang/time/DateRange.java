package cool.houge.lang.time;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/// 包含起止日期的日期范围；`null` 边界表示该方向无界。
///
/// 两端都是闭区间，适合构造日期时间查询条件：起始边界对应当天零点（`>=`），
/// 结束边界对应当天最后一个可表示的本地时间（`<=`）。
/// `EMPTY` 表示两端都不限制，而不是不匹配任何日期。
///
/// 本类型存储 `LocalDate`；转换成 `Instant` 时必须选择时区。
/// 指定 `ZoneId` 的重载会根据每个日期在该时区的规则计算时间点，包括夏令时变化；
/// 不带时区的重载使用调用时的系统默认时区。跨机器构造查询时建议显式传入时区。
///
/// ```java
/// var range = DateRange.ofNullable("2026-04-12", "2026-04-13");
/// var zone = java.time.ZoneId.of("Asia/Shanghai");
/// var bounds = new java.util.ArrayList<java.time.Instant>();
/// range.applyFromTo(zone, bounds::add, bounds::add);
/// ```
///
/// @param start 起始日期，包含在范围内
/// @param end 结束日期，包含在范围内
public record DateRange(LocalDate start, LocalDate end) {
    /// 两端均无界的日期范围。
    public static final DateRange EMPTY = new DateRange(null, null);

    /// 校验起始日期不晚于结束日期。
    ///
    /// @throws IllegalArgumentException 起始日期晚于结束日期
    public DateRange {
        if (start != null && end != null && start.isAfter(end)) {
            throw new IllegalArgumentException("start must not be after end");
        }
    }

    /// 使用两个非空日期创建范围。
    ///
    /// @param start 起始日期
    /// @param end 结束日期
    /// @return 包含两端的日期范围
    public static DateRange of(LocalDate start, LocalDate end) {
        return new DateRange(Objects.requireNonNull(start, "start"), Objects.requireNonNull(end, "end"));
    }

    /// 解析两个非空日期字符串并创建范围。
    ///
    /// 接受 `DateTimeUtils` 支持的日期或日期时间格式；若输入包含时间，
    /// 仅保留日期部分。带偏移量的时间先按系统默认时区转换为本地日期。
    ///
    /// @param start 起始日期字符串
    /// @param end 结束日期字符串
    /// @return 包含两端的日期范围
    /// @throws IllegalArgumentException 日期无法解析或顺序颠倒
    public static DateRange of(String start, String end) {
        LocalDate first = parseDate(Objects.requireNonNull(start, "start"));
        LocalDate last = parseDate(Objects.requireNonNull(end, "end"));
        if (first == null || last == null) {
            throw new IllegalArgumentException("Both date boundaries are required");
        }
        return of(first, last);
    }

    /// 解析可为空的日期边界；两端均为空时返回 `EMPTY`。
    ///
    /// 仅 `null` 和空字符串表示无界；空白字符串不表示无界，会按非法日期处理。
    /// 日期或日期时间的解析规则与 `of(String, String)` 相同。
    ///
    /// @param start 起始日期字符串，`null` 或空串表示无界
    /// @param end 结束日期字符串，`null` 或空串表示无界
    /// @return 日期范围
    /// @throws IllegalArgumentException 日期无法解析或顺序颠倒
    public static DateRange ofNullable(String start, String end) {
        if ((start == null || start.isEmpty()) && (end == null || end.isEmpty())) {
            return EMPTY;
        }
        return new DateRange(parseDate(start), parseDate(end));
    }

    /// 判断两端是否均无界。
    ///
    /// @return 两端均无界时为 `true`
    public boolean isEmpty() {
        return start == null && end == null;
    }

    /// 获取起始日期在指定时区的一天起始时间（包含）。
    ///
    /// 结果适合用作时间字段的 `>=` 条件。时区规则可能使当地一天的起始
    /// 不等于简单的 UTC 固定偏移零点。
    ///
    /// @param zone 时区
    /// @return 起始时间；起始日期无界时为空
    public Optional<Instant> from(ZoneId zone) {
        Objects.requireNonNull(zone, "zone");
        return Optional.ofNullable(start).map(date -> date.atStartOfDay(zone).toInstant());
    }

    /// 使用系统默认时区获取起始时间；建议优先使用显式指定时区的重载。
    ///
    /// @return 起始时间；起始日期无界时为空
    public Optional<Instant> from() {
        return from(ZoneId.systemDefault());
    }

    /// 获取结束日期在指定时区的一天最后一刻（包含）。
    ///
    /// 使用 `LocalTime.MAX`（23:59:59.999999999）在该时区的时间点，
    /// 适合用作时间字段的 `<=` 条件。
    ///
    /// @param zone 时区
    /// @return 结束时间；结束日期无界时为空
    public Optional<Instant> to(ZoneId zone) {
        Objects.requireNonNull(zone, "zone");
        return Optional.ofNullable(end).map(date -> date.atTime(LocalTime.MAX).atZone(zone).toInstant());
    }

    /// 使用系统默认时区获取结束时间；建议优先使用显式指定时区的重载。
    ///
    /// @return 结束时间；结束日期无界时为空
    public Optional<Instant> to() {
        return to(ZoneId.systemDefault());
    }

    /// 使用系统默认时区，在起始日期有界时调用回调。
    ///
    /// @param consumer 起始时间的回调
    public void applyFrom(Consumer<Instant> consumer) {
        applyFrom(ZoneId.systemDefault(), consumer);
    }

    /// 在起始日期有界时调用回调。
    ///
    /// 无起始边界时不调用回调，便于只在需要时追加查询条件。
    ///
    /// @param zone 时区
    /// @param consumer 起始时间的回调
    public void applyFrom(ZoneId zone, Consumer<Instant> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        from(zone).ifPresent(consumer);
    }

    /// 使用系统默认时区，在结束日期有界时调用回调。
    ///
    /// @param consumer 结束时间的回调
    public void applyTo(Consumer<Instant> consumer) {
        applyTo(ZoneId.systemDefault(), consumer);
    }

    /// 在结束日期有界时调用回调。
    ///
    /// 无结束边界时不调用回调，便于只在需要时追加查询条件。
    ///
    /// @param zone 时区
    /// @param consumer 结束时间的回调
    public void applyTo(ZoneId zone, Consumer<Instant> consumer) {
        Objects.requireNonNull(consumer, "consumer");
        to(zone).ifPresent(consumer);
    }

    /// 使用系统默认时区，分别对有界的起止日期调用回调。
    ///
    /// @param fromConsumer 起始时间的回调
    /// @param toConsumer 结束时间的回调
    public void applyFromTo(Consumer<Instant> fromConsumer, Consumer<Instant> toConsumer) {
        applyFromTo(ZoneId.systemDefault(), fromConsumer, toConsumer);
    }

    /// 在指定时区分别对有界的起止日期调用回调。
    ///
    /// 先调用起始回调，再调用结束回调；任一边界无界时跳过对应回调。
    ///
    /// @param zone 时区
    /// @param fromConsumer 起始时间的回调
    /// @param toConsumer 结束时间的回调
    public void applyFromTo(ZoneId zone, Consumer<Instant> fromConsumer, Consumer<Instant> toConsumer) {
        Objects.requireNonNull(fromConsumer, "fromConsumer");
        Objects.requireNonNull(toConsumer, "toConsumer");
        applyFrom(zone, fromConsumer);
        applyTo(zone, toConsumer);
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        var parsed = DateTimeUtils.parseLocalDateTime(value, ZoneId.systemDefault());
        if (parsed == null) {
            throw new IllegalArgumentException("Invalid date: " + value);
        }
        return parsed.toLocalDate();
    }
}
