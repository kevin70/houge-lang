package cool.houge.lang;

import java.util.Objects;

/// 对象存储引用，可表示键、`bucket|key` 或绝对 URL。
///
/// 可将对象引用存入单个字符串字段，并在读取后恢复存储桶和对象键：
///
/// - `photo.jpg`：使用默认存储桶，`bucket` 为 `null`。
/// - `media|photo.jpg`：存储桶为 `media`，键为 `photo.jpg`。
/// - `https://example.com/photo.jpg` 或 `//example.com/photo.jpg`：绝对 URL，
///   `bucket` 为 `null`，整个 URL 保存在 `key` 中。
///
/// `of` 工厂方法在键缺失时返回 `null`；直接调用 record 构造器时会校验键。
/// `format()` 和 `toString()` 均返回可存储的字符串；访问 URL 生成及
/// 私有对象的权限校验由使用方负责。
///
/// @param bucket 存储桶名；没有指定时为 `null`
/// @param key 非空白的对象键或绝对 URL
public record OssRef(String bucket, String key) {
    /// 校验对象键和存储桶名称。
    ///
    /// @throws IllegalArgumentException 对象键为空白，或存储桶名无效
    public OssRef {
        Objects.requireNonNull(key, "key");
        if (key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
        if (bucket != null && (bucket.isBlank() || bucket.contains("|"))) {
            throw new IllegalArgumentException("bucket must not be blank or contain '|'");
        }
    }

    /// 根据对象键创建引用。
    ///
    /// @param key 对象键
    /// @return 对象引用；键缺失时为 `null`
    public static OssRef of(String key) {
        return of(null, key);
    }

    /// 根据存储桶名和对象键创建引用。
    ///
    /// @param bucket 存储桶名，可为 `null`
    /// @param key 对象键
    /// @return 对象引用；键缺失时为 `null`
    public static OssRef of(String bucket, String key) {
        return key == null || key.isBlank() ? null : new OssRef(bucket, key);
    }

    /// 解析对象键、`bucket|key` 或以 `http://`、`https://`、`//` 开头的 URL。
    ///
    /// 绝对 URL 优先按完整键处理；其余输入按第一个 `|` 分隔，
    /// 只有分隔符前存在桶名时才拆分。拆分后若键为空白，构造器将抛出异常。
    ///
    /// @param value 存储引用字符串
    /// @return 对象引用；输入为空白时为 `null`
    public static OssRef parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        if (isAbsoluteUrl(value)) {
            return new OssRef(null, value);
        }
        int separator = value.indexOf('|');
        return separator > 0 ? new OssRef(value.substring(0, separator), value.substring(separator + 1))
                : new OssRef(null, value);
    }

    /// 判断对象键是否为绝对 URL。
    ///
    /// 仅检查约定的字符串前缀，不验证 URL 的主机、语法或可访问性。
    ///
    /// @return 键以 `http://`、`https://` 或 `//` 开头时为 `true`
    public boolean isAbsolute() {
        return isAbsoluteUrl(key);
    }

    /// 格式化为对象键或 `bucket|key`。
    ///
    /// @return 可保存的引用字符串
    public String format() {
        return bucket == null ? key : bucket + "|" + key;
    }

    /// 返回格式化后的引用字符串。
    ///
    /// @return 对象引用字符串
    @Override
    public String toString() {
        return format();
    }

    private static boolean isAbsoluteUrl(String value) {
        return value.startsWith("https://") || value.startsWith("http://") || value.startsWith("//");
    }
}
