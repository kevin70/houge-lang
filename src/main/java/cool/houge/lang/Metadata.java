package cool.houge.lang;

/// 请求或操作的通用元数据，不依赖 HTTP 框架。
///
/// 应用可从 HTTP 请求、消息或测试环境提供实现。此接口只定义读取契约，
/// 不约定具体的请求头、追踪 ID 格式或 User-Agent 拼接规则。
public interface Metadata {
    /// 获取客户端地址。
    ///
    /// @return 客户端地址；无客户端时由实现方决定返回值
    String clientAddr();

    /// 获取客户端 User-Agent。
    ///
    /// @return User-Agent；无此信息时由实现方决定返回值
    String userAgent();

    /// 获取客户端应用包名。
    ///
    /// @return 应用包名；未提供时为 `null`
    default String appPackage() {
        return null;
    }

    /// 获取客户端应用版本。
    ///
    /// @return 应用版本；未提供时为 `null`
    default String appVersion() {
        return null;
    }

    /// 获取本次操作的追踪 ID。
    ///
    /// @return 追踪 ID；生成和传播由实现方负责
    String traceId();

    /// 获取 API 版本。
    ///
    /// @return API 版本；未指定时默认为 1
    default int apiVersion() {
        return 1;
    }
}
