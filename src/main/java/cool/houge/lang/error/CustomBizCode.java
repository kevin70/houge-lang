package cool.houge.lang.error;

import java.util.Objects;

/// 由应用自行分配数字码段的业务错误码。
///
/// @param code 数字错误码
/// @param message 默认错误消息，不得为 `null`
public record CustomBizCode(int code, String message) implements BizCode {
    /// 校验默认错误消息。
    ///
    /// @throws NullPointerException 消息为 `null`
    public CustomBizCode {
        Objects.requireNonNull(message, "message");
    }
}
