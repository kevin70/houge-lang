package cool.houge.lang.time;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalQuery;
import java.util.List;
import java.util.Objects;
import lombok.experimental.UtilityClass;

/// 解析 Houge 应用使用的日期和时间格式。
///
/// 依次尝试以下格式，无法识别时返回 `null`，不会抛出解析异常：
///
/// - `yyyyMMddHHmmss`、`yyyy-MM-dd HH:mm:ss`、`yyyy/MM/dd HH:mm:ss`；
/// - ISO 本地日期时间，例如 `2026-04-12T09:30:00`；
/// - `yyyyMMdd`、`yyyy-MM-dd`、`yyyy/MM/dd`；
/// - ISO 瞬时时间或带时区偏移量的日期时间。
///
/// 仅提供显式 `ZoneId` 重载：纯日期按该时区当天的起始时间处理；
/// 不带偏移量的日期时间按该时区解释；带偏移量的输入表示已有的时间点。
/// 解析成本地日期时间时，带偏移量的输入转换到指定时区。
@UtilityClass
public class DateTimeUtils {
    /// 紧凑日期格式：`yyyyMMdd`。
    public static final DateTimeFormatter COMPACT_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");
    /// 紧凑日期时间格式：`yyyyMMddHHmmss`。
    public static final DateTimeFormatter COMPACT_DATE_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    /// 标准日期时间格式：`yyyy-MM-dd HH:mm:ss`。
    public static final DateTimeFormatter STANDARD_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    /// 斜杠日期时间格式：`yyyy/MM/dd HH:mm:ss`。
    public static final DateTimeFormatter SLASH_DATE_TIME = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    /// 斜杠日期格式：`yyyy/MM/dd`。
    public static final DateTimeFormatter SLASH_DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    /// 将输入解析为时间点；不带时区的日期时间使用指定时区。
    ///
    /// 对纯日期使用该时区当天的起始时间；对带偏移量的输入保留
    /// 原本所代表的时间点。输入的首尾空白会被移除。
    ///
    /// @param input 日期或日期时间字符串
    /// @param zone 解析无时区输入时使用的时区
    /// @return 解析出的时间点；输入为空或无法解析时为 `null`
    public static Instant parseInstant(String input, ZoneId zone) {
        Objects.requireNonNull(zone, "zone");
        return switch (resolve(input)) {
            case LocalDate date -> date.atStartOfDay(zone).toInstant();
            case LocalDateTime dateTime -> dateTime.atZone(zone).toInstant();
            case Instant instant -> instant;
            case OffsetDateTime offsetDateTime -> offsetDateTime.toInstant();
            case null -> null;
            default -> throw new IllegalStateException("Unexpected temporal type");
        };
    }

    /// 将输入解析为本地日期时间；带时区的输入转换到指定时区。
    ///
    /// 纯日期对应当天零点；没有偏移量的日期时间不发生时区转换。
    /// 输入的首尾空白会被移除。
    ///
    /// @param input 日期或日期时间字符串
    /// @param zone 转换带时区输入时使用的时区
    /// @return 本地日期时间；输入为空或无法解析时为 `null`
    public static LocalDateTime parseLocalDateTime(String input, ZoneId zone) {
        Objects.requireNonNull(zone, "zone");
        return switch (resolve(input)) {
            case LocalDate date -> date.atStartOfDay();
            case LocalDateTime dateTime -> dateTime;
            case Instant instant -> LocalDateTime.ofInstant(instant, zone);
            case OffsetDateTime offsetDateTime -> offsetDateTime.atZoneSameInstant(zone).toLocalDateTime();
            case null -> null;
            default -> throw new IllegalStateException("Unexpected temporal type");
        };
    }

    private static Temporal resolve(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String text = input.strip();
        for (DateTimeFormatter formatter : List.of(COMPACT_DATE_TIME, STANDARD_DATE_TIME, SLASH_DATE_TIME,
                DateTimeFormatter.ISO_LOCAL_DATE_TIME)) {
            LocalDateTime dateTime = tryParse(text, formatter, LocalDateTime::from);
            if (dateTime != null) {
                return dateTime;
            }
        }
        for (DateTimeFormatter formatter : List.of(COMPACT_DATE, DateTimeFormatter.ISO_LOCAL_DATE, SLASH_DATE)) {
            LocalDate date = tryParse(text, formatter, LocalDate::from);
            if (date != null) {
                return date;
            }
        }
        Temporal instant = tryParse(text, DateTimeFormatter.ISO_INSTANT, Instant::from);
        return instant != null ? instant : tryParse(text, DateTimeFormatter.ISO_OFFSET_DATE_TIME, OffsetDateTime::from);
    }

    private static <T> T tryParse(String input, DateTimeFormatter formatter, TemporalQuery<T> query) {
        try {
            return formatter.parse(input, query);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }
}
