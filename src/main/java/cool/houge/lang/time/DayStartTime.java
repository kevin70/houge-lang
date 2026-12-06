package cool.houge.lang.time;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

/// 一天的本地起始时间。
///
/// 仅保存日期；`toDateTime()` 返回当日 `00:00:00` 的本地时间，
/// 不包含时区信息。需要转换为 `Instant` 时应明确选择时区。
///
/// @param date 所属日期
public record DayStartTime(LocalDate date) {
    /// 校验日期不为空。
    public DayStartTime {
        Objects.requireNonNull(date, "date");
    }

    /// 从日期或日期时间字符串创建当天起始时间。
    ///
    /// 使用 `DateTimeUtils` 的解析规则，仅保留解析结果的日期部分；
    /// 带偏移量的输入先转换到系统默认时区，再取本地日期。
    ///
    /// @param date 日期或日期时间字符串
    /// @return 当天起始时间
    /// @throws IllegalArgumentException 输入无法解析为日期
    public static DayStartTime of(String date) {
        LocalDateTime parsed = DateTimeUtils.parseLocalDateTime(date, ZoneId.systemDefault());
        if (parsed == null) {
            throw new IllegalArgumentException("Invalid date: " + date);
        }
        return new DayStartTime(parsed.toLocalDate());
    }

    /// 获取当天零点的本地日期时间。
    ///
    /// @return 当天零点
    public LocalDateTime toDateTime() {
        return date.atStartOfDay();
    }
}
