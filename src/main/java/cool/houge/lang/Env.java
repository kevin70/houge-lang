package cool.houge.lang;

import java.util.Locale;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/// 应用环境枚举，不依赖具体配置框架。
///
/// 定义开发、测试和生产级环境，提供短名称解析、环境分组判断及当前环境识别。
/// `current()` 首次调用时依次读取：
///
/// 1. 环境变量 `HOUGE_ENV`；
/// 2. 系统属性 `houge.env`；
/// 3. 均未配置时默认使用 `DEV`。
///
/// 第一个非空白配置值决定结果，未知名称会抛出异常，不再尝试后续来源。
/// 解析结果由 `CurrentEnvHolder` 缓存，后续配置变更不会影响 `current()`。
/// 只读取上述配置键，不依赖其他框架的配置。
///
/// `getShortName()` 返回用于配置的环境简写（如 `dev`），
/// `getFullName()` 返回完整英文名称（如 `Development Environment`）。
@RequiredArgsConstructor
public enum Env {
    /// 开发环境，通常用于本地开发和调试。
    DEV("dev", "Development Environment"),
    /// 系统集成测试环境，通常用于多模块或多服务的接口验证。
    SIT("sit", "System Integration Testing"),
    /// 用户验收测试环境，通常用于业务功能验证。
    UAT("uat", "User Acceptance Testing"),
    /// 预发布环境，通常用于上线前验证。
    STG("stg", "Staging Environment"),
    /// 生产环境，用于正式业务运行。
    PROD("prod", "Production Environment");

    /// Houge 环境配置的系统属性名。
    public static final String ENV_PROPERTY = "houge.env";
    /// Houge 环境配置的环境变量名。
    public static final String ENV_VARIABLE = "HOUGE_ENV";

    /// 环境短名称，例如 `dev` 或 `prod`；由 `getShortName()` 返回。
    @Getter
    private final String shortName;
    /// 环境完整英文名称，例如 `Development Environment`；由 `getFullName()` 返回。
    @Getter
    private final String fullName;

    /// 判断是否为开发环境。
    ///
    /// @return 为 `DEV` 时返回 `true`
    public boolean isDev() {
        return this == DEV;
    }

    /// 判断是否为开发或测试环境。
    ///
    /// 包括本地开发环境 `DEV`、系统集成测试环境 `SIT` 和
    /// 用户验收测试环境 `UAT`；预发布和生产环境不属于此组。
    ///
    /// @return 为 `DEV`、`SIT` 或 `UAT` 时返回 `true`
    public boolean isTest() {
        return this == DEV || this == SIT || this == UAT;
    }

    /// 判断是否为预发布或生产环境。
    ///
    /// 注意 `STG` 也归入此组，并非仅 `PROD` 返回 `true`。
    ///
    /// @return 为 `STG` 或 `PROD` 时返回 `true`
    public boolean isProd() {
        return this == STG || this == PROD;
    }

    /// 按短名称解析环境，忽略首尾空白和大小写。
    ///
    /// 例如 `Dev` 和 ` PROD ` 分别对应 `DEV` 和 `PROD`；
    /// 不接受环境的完整英文名称。
    ///
    /// @param value 环境短名称
    /// @return 对应环境
    /// @throws IllegalArgumentException 名称为空或未知
    public static Env of(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("env cannot be null or empty");
        }
        String normalized = value.strip().toLowerCase(Locale.ROOT);
        for (Env env : values()) {
            if (env.shortName.equals(normalized)) {
                return env;
            }
        }
        throw new IllegalArgumentException("unknown env: " + value);
    }

    /// 获取首次调用时解析出的当前环境。
    ///
    /// 按 `HOUGE_ENV`、`houge.env` 的顺序
    /// 选择首个非空白配置；都未配置时返回 `DEV`。
    /// `CurrentEnvHolder` 在首次调用时初始化并缓存结果，之后不再重新读取配置。
    ///
    /// @return 当前环境
    /// @throws IllegalArgumentException 首个非空白配置值未知
    public static Env current() {
        return CurrentEnvHolder.CURRENT;
    }

    /// 按传入顺序解析首个非空白配置值；没有有效候选值时返回开发环境。
    static Env resolveCurrent(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null && !candidate.isBlank()) {
                return of(candidate);
            }
        }
        return DEV;
    }

    /// 返回包含完整名称和短名称的字符串。
    ///
    /// @return 环境描述
    @Override
    public String toString() {
        return fullName + "(" + shortName + ")";
    }

    private static final class CurrentEnvHolder {
        private static final Env CURRENT = resolveCurrent(
                System.getenv(ENV_VARIABLE),
                System.getProperty(ENV_PROPERTY));

        private CurrentEnvHolder() {}
    }
}
