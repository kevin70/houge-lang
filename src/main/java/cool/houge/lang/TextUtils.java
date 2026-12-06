package cool.houge.lang;

import java.security.SecureRandom;
import lombok.experimental.UtilityClass;

/// 文本脱敏与随机字符串工具。
///
/// 脱敏方法仅用于界面展示，不校验姓名、手机号或身份证号的格式，
/// 也不能替代数据匿名化或安全存储。输入为 `null` 时返回 `null`。
@UtilityClass
public class TextUtils {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    /// 遮盖号码中间部分，保留前三位和后四位。
    ///
    /// 例如 `13812345678` 返回 `138****5678`。不检查是否为手机号码，
    /// 按字符长度处理任何字符串；`null` 原样返回。
    ///
    /// @param mobile 原始号码
    /// @return 脱敏号码；输入为 `null` 时返回 `null`，长度不超过 7 时返回 `****`
    public static String maskMobile(String mobile) {
        if (mobile == null) {
            return null;
        }
        return mobile.length() <= 7 ? "****"
                : mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }

    /// 遮盖姓名：保留首字符，三个及以上字符时还保留末字符。
    ///
    /// 按 Unicode 字符而非 UTF-16 单元计数；例如 `张三` 返回 `张*`，
    /// `张小明` 返回 `张*明`。单字符姓名返回 `*`，空字符串原样返回。
    ///
    /// @param name 原始姓名
    /// @return 脱敏姓名；输入为 `null` 时返回 `null`
    public static String maskName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        int length = name.codePointCount(0, name.length());
        if (length == 1) {
            return "*";
        }
        int firstEnd = name.offsetByCodePoints(0, 1);
        if (length == 2) {
            return name.substring(0, firstEnd) + "*";
        }
        int lastStart = name.offsetByCodePoints(0, length - 1);
        return name.substring(0, firstEnd) + "*".repeat(length - 2) + name.substring(lastStart);
    }

    /// 遮盖身份证号中间部分，保留前六位和后四位。
    ///
    /// 长度不超过 10 时全部遮盖；空字符串原样返回。
    /// 此方法只处理字符位置，不校验身份证号或校验位。
    ///
    /// @param idCard 原始身份证号
    /// @return 脱敏身份证号；输入为 `null` 时返回 `null`
    public static String maskIdCard(String idCard) {
        if (idCard == null) {
            return null;
        }
        if (idCard.length() <= 10) {
            return "*".repeat(idCard.length());
        }
        return idCard.substring(0, 6) + "*".repeat(idCard.length() - 10)
                + idCard.substring(idCard.length() - 4);
    }

    /// 生成由数字及大小写英文字母组成的随机字符串。
    ///
    /// 使用 `SecureRandom` 选择字符，结果适合生成需要不可预测性的标识；
    /// 不保证唯一性，使用方应自行处理碰撞。
    ///
    /// @param length 字符数，必须非负
    /// @return 指定长度的随机字符串；长度为零时返回空字符串
    /// @throws IllegalArgumentException 长度为负数
    public static String randomString(int length) {
        if (length < 0) {
            throw new IllegalArgumentException("length must not be negative");
        }
        StringBuilder result = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            result.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return result.toString();
    }
}
