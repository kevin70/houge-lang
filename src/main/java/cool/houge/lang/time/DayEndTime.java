package cool.houge.lang.time;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;

/// 一天中可表示的最后一个本地时间。
///
/// `toDateTime()` 返回当日 `23:59:59.999999999`，适合描述包含
/// 当天结束时间的闭区间；本类型不包含时区信息。
///
/// @param date 所属日期
public record DayEndTime(LocalDate date) {
    /// 校验日期不为空。
    public DayEndTime {
        Objects.requireNonNull(date, "date");
    }

    /// 从日期或日期时间字符串创建当天结束时间。
    ///
    /// 使用 `DateTimeUtils` 的解析规则，仅保留解析结果的日期部分；
    /// 带偏移量的输入先转换到系统默认时区，再取本地日期。
    ///
    /// @param date 日期或日期时间字符串
    /// @return 当天结束时间
    /// @throws IllegalArgumentException 输入无法解析为日期
    public static DayEndTime of(String date) {
        LocalDateTime parsed = DateTimeUtils.parseLocalDateTime(date, ZoneId.systemDefault());
        if (parsed == null) {
            throw new IllegalArgumentException("Invalid date: " + date);
        }
        return new DayEndTime(parsed.toLocalDate());
    }

    /// 获取当天最后一个可表示的本地日期时间。
    ///
    /// @return 当天的 `LocalTime.MAX`
    public LocalDateTime toDateTime() {
        return date.atTime(LocalTime.MAX);
    }
}
