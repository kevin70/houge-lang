package cool.houge.lang.error;

import static java.util.Objects.requireNonNull;

/// 业务错误状态定义及使用。
///
/// 错误码采用数字编码，常规错误码为六位数。以 `1` 开头的六位错误码
/// 为系统保留码段，应用定义 `CustomBizCode` 时应避免占用。
///
/// 各错误类别参考 [gRPC 状态码说明](https://github.com/grpc/grpc/blob/master/doc/statuscodes.md)；
/// 数字编码保留已有值，以兼容现有调用方。
public enum BizCodes implements BizCode {
    /// 未知错误，例如来自其他系统且无法映射的状态，或缺少足够信息的错误。
    UNKNOWN(150002, "未知错误"),
    /// 无论系统状态如何都不合法的客户端参数，例如格式错误的文件名。
    ///
    /// 若问题取决于当前系统状态，应考虑 [#FAILED_PRECONDITION]。
    INVALID_ARGUMENT(140003, "指定了无效的参数"),
    /// 操作完成前超过截止时间。
    ///
    /// 对修改状态的操作，响应超时不一定意味着操作失败；重试前应确认结果。
    DEADLINE_EXCEEDED(140004, "截止时间已过期"),
    /// 请求缺少有效的身份验证凭据。
    UNAUTHENTICATED(140116, "没有有效的身份验证凭据"),
    /// 已识别的调用方没有执行指定操作的权限。
    ///
    /// 凭据无效时使用 [#UNAUTHENTICATED]；资源耗尽时使用 [#RESOURCE_EXHAUSTED]。
    /// 此状态不保证请求本身有效或目标资源存在。
    PERMISSION_DENIED(140307, "调用方没有执行指定操作的权限"),
    /// 请求的实体（如文件或目录）不存在。
    ///
    /// 若需要对一整类用户隐藏资源的存在，可返回此状态；
    /// 对特定用户的访问控制拒绝通常使用 [#PERMISSION_DENIED]。
    NOT_FOUND(140405, "找不到某些请求的实体"),
    /// 客户端尝试创建的实体已经存在。
    ALREADY_EXISTS(140906, "尝试创建的实体已存在"),
    /// 操作超出当前有效范围，例如读取超过文件末尾。
    ///
    /// 与 [#INVALID_ARGUMENT] 不同，系统状态改变后同样的参数可能变得有效。
    /// 在迭代读取时可使用此状态表示已到达边界。
    OUT_OF_RANGE(141611, "尝试操作超出了有效范围"),
    /// 用户配额或系统资源（如存储空间）已经耗尽。
    RESOURCE_EXHAUSTED(142908, "资源已耗尽"),
    /// 系统当前状态不满足执行操作的前提，例如删除非空目录。
    ///
    /// 客户端应先修复状态再重试；仅需重试原请求时使用 [#UNAVAILABLE]，
    /// 需要从更高层重新执行整个操作时使用 [#ABORTED]。
    FAILED_PRECONDITION(141209, "前提条件没有被满足"),
    /// 操作因并发冲突、顺序检查失败或事务中止而取消。
    ///
    /// 调用方通常需要重新执行整个读-改-写流程，而非仅重试失败的请求。
    ABORTED(150010, "操作已中止"),
    /// 操作未实现，或当前服务不支持、未启用该操作。
    UNIMPLEMENTED(150112, "操作未被实现或在此服务中不受支持/未启用"),
    /// 内部不变量被破坏，通常表示需要排查的严重服务错误。
    INTERNAL(150013, "内部错误"),
    /// 服务暂时不可用，可在延迟后重试。
    ///
    /// 非幂等操作不能仅凭此状态判断是否适合重试。
    UNAVAILABLE(150314, "服务当前不可用"),
    /// 发生无法恢复的数据丢失或损坏。
    DATA_LOSS(150015, "无法恢复的数据丢失或损坏"),
    /// 账户已锁定，例如因多次输入错误密码。
    ACCOUNT_LOCKED(140423, "账户已锁定"),
    /// 上游服务不可用或认证失败。
    BAD_GATEWAY(140502, "上游服务不可用");

    private final int code;
    private final String message;

    BizCodes(int code, String message) {
        requireNonNull(message, "message");
        this.code = code;
        this.message = message;
    }

    /// 获取数字错误码。
    ///
    /// @return 错误码
    @Override
    public int code() {
        return code;
    }

    /// 获取默认错误消息。
    ///
    /// @return 默认消息
    @Override
    public String message() {
        return message;
    }
}
