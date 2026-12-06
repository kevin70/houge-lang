package cool.houge.lang;

/// 枚举值的展示元数据。
///
/// 业务枚举可实现此接口，为 UI 提供标签和语义颜色名称；
/// 本接口不规定颜色与 CSS 色值的映射，应用可使用 `SemanticColors`
/// 中的名称并在自身主题中定义具体表现。
public interface DisplayEnum {
    /// 获取展示标签。
    ///
    /// @return 展示标签
    String getLabel();

    /// 获取语义颜色名称。
    ///
    /// @return 颜色名称
    String getColor();
}
