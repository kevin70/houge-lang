package cool.houge.lang.error;

import java.util.Objects;

/// 携带结构化业务错误码的运行时异常。
///
/// `getCode()` 返回原始的 `BizCode`；`getRawMessage()` 返回传入的
/// 自定义消息或错误码的默认消息；`getMessage()` 则添加
/// `数字错误码: ` 前缀，便于日志阅读。格式化构造器采用
/// `String.formatted` 的占位符规则。
///
/// ```java
/// throw new BizCodeException(BizCodes.NOT_FOUND, "找不到用户 %s", 123L);
/// ```
public final class BizCodeException extends RuntimeException {
    private final BizCode code;

    /// 使用错误码的默认消息创建异常。
    ///
    /// @param code 业务错误码
    public BizCodeException(BizCode code) {
        this(code, Objects.requireNonNull(code, "code").message());
    }

    /// 使用自定义消息创建异常。
    ///
    /// @param code 业务错误码
    /// @param message 自定义消息
    public BizCodeException(BizCode code, String message) {
        super(message);
        this.code = Objects.requireNonNull(code, "code");
    }

    /// 使用自定义消息和原因创建异常。
    ///
    /// 原因会保留在异常链中，消息仍由 `getMessage()` 加上错误码前缀。
    ///
    /// @param code 业务错误码
    /// @param message 自定义消息
    /// @param cause 异常原因
    public BizCodeException(BizCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = Objects.requireNonNull(code, "code");
    }

    /// 格式化消息模板并创建异常。
    ///
    /// @param code 业务错误码
    /// @param template 使用 `String.formatted` 的消息模板
    /// @param args 模板参数
    public BizCodeException(BizCode code, String template, Object... args) {
        this(code, template.formatted(args));
    }

    /// 获取业务错误码对象。
    ///
    /// @return 业务错误码
    public BizCode getCode() {
        return code;
    }

    /// 获取未添加数字错误码前缀的消息。
    ///
    /// @return 原始消息
    public String getRawMessage() {
        return super.getMessage();
    }

    /// 获取带数字错误码前缀的消息。
    ///
    /// @return 格式为 `错误码: 消息` 的文本
    @Override
    public String getMessage() {
        return code.code() + ": " + super.getMessage();
    }

    /// 获取带数字错误码前缀的消息。
    ///
    /// @return 异常描述
    @Override
    public String toString() {
        return getMessage();
    }
}
