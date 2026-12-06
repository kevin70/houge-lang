package cool.houge.lang;

import java.util.Objects;

/// 附加到权限主体编码后的操作类型。
///
/// 操作仅包含读、写、删三个通用动作，不内置应用的权限主体目录。
/// 调用方负责定义主体编码，例如 `user`；将 `READ` 附加后得到
/// `user:R`。本类型不执行权限校验。
public enum PermissionAction {
    /// 读取操作。
    READ("R"),
    /// 写入操作。
    WRITE("W"),
    /// 删除操作。
    DELETE("D");

    private final String code;

    PermissionAction(String code) {
        this.code = code;
    }

    /// 获取操作的单字母编码。
    ///
    /// @return 操作编码
    public String code() {
        return code;
    }

    /// 将主体编码与操作编码组合为权限编码。
    ///
    /// 仅检查主体编码不为 `null` 且不为空白，不修剪首尾空白或转义冒号。
    ///
    /// @param subjectCode 非空白的权限主体编码
    /// @return 格式为 `主体:操作` 的权限编码
    /// @throws IllegalArgumentException 主体编码为空白
    public String permissionCode(String subjectCode) {
        if (Objects.requireNonNull(subjectCode, "subjectCode").isBlank()) {
            throw new IllegalArgumentException("subjectCode must not be blank");
        }
        return subjectCode + ":" + code;
    }
}
