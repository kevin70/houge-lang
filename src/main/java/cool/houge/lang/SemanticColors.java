package cool.houge.lang;

import lombok.experimental.UtilityClass;

/// 常用的语义展示颜色名称。
///
/// 常量是展示层使用的语义名称，而非实际的十六进制颜色值。
/// 可由实现 `DisplayEnum` 的枚举返回，具体色值由使用方的 UI 主题决定。
@UtilityClass
public class SemanticColors {
    /// 主色。
    public static final String PRIMARY = "primary";
    /// 次要色。
    public static final String SECONDARY = "secondary";
    /// 成功色。
    public static final String SUCCESS = "success";
    /// 信息色。
    public static final String INFO = "info";
    /// 警告色。
    public static final String WARNING = "warning";
    /// 错误色。
    public static final String ERROR = "error";
    /// 中性色。
    public static final String NEUTRAL = "neutral";

}
