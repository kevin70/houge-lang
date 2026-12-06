package cool.houge.lang.error;

import java.io.Serializable;

/// 稳定的数字业务错误码及其默认消息。
///
/// 业务错误可由 `BizCodes` 的公共定义或 `CustomBizCode` 的应用自定义值
/// 提供；异常可通过 `BizCodeException` 携带错误码并附加上下文消息。
/// 调用方应根据数字码识别错误类别，而非解析展示消息。
public interface BizCode extends Serializable {
    /// 获取数字错误码。
    ///
    /// @return 错误码
    int code();

    /// 获取默认错误消息。
    ///
    /// @return 默认消息
    String message();
}
