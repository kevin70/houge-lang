package cool.houge.lang.page;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/// 将外部排序参数映射到内部属性名的不可变白名单。
///
/// 外部传入的参数名只有在白名单中才能转换为内部属性，避免直接使用不受控
/// 的字段名构造排序查询。`builder().item("createdAt")` 会将属性名
/// `createdAt` 映射为外部参数 `created_at`；也可显式指定参数名。
/// 构建完成后映射不可修改，重复使用同一参数名时以后一次添加的属性为准。
///
/// ```java
/// var fields = SortFields.builder().item("createdAt").item("id", "record_id").build();
/// String property = fields.propertyFor("created_at"); // createdAt
/// ```
public final class SortFields {
    private final Map<String, String> items;

    private SortFields(Map<String, String> items) {
        this.items = Map.copyOf(items);
    }

    /// 创建排序字段白名单构建器。
    ///
    /// @return 构建器
    public static Builder builder() {
        return new Builder();
    }

    /// 判断参数名是否在白名单中。
    ///
    /// @param paramName 外部排序参数名
    /// @return 存在对应映射时为 `true`
    public boolean contains(String paramName) {
        return items.containsKey(paramName);
    }

    /// 查询参数名对应的内部属性。
    ///
    /// @param paramName 外部排序参数名
    /// @return 内部属性名；不在白名单中时为 `null`
    public String propertyFor(String paramName) {
        return items.get(paramName);
    }

    /// 排序字段白名单构建器。
    public static final class Builder {
        private final Map<String, String> items = new HashMap<>();

        private Builder() {}

        /// 添加属性，并从驼峰属性名推导蛇形命名的外部参数名。
        ///
        /// 转换时在大写字母前添加下划线并转小写；不按单词解析缩写，
        /// 因而需要特殊参数名时应使用双参数重载。
        ///
        /// @param property 内部属性名
        /// @return 当前构建器
        public Builder item(String property) {
            return item(property, toSnakeCase(property));
        }

        /// 添加外部参数名到内部属性名的映射。
        ///
        /// 不修改传入字符串的大小写或空白；同名参数覆盖此前添加的映射。
        ///
        /// @param property 内部属性名
        /// @param paramName 外部排序参数名
        /// @return 当前构建器
        /// @throws IllegalArgumentException 属性名或参数名为空白
        public Builder item(String property, String paramName) {
            if (Objects.requireNonNull(property, "property").isBlank()) {
                throw new IllegalArgumentException("property must not be blank");
            }
            if (Objects.requireNonNull(paramName, "paramName").isBlank()) {
                throw new IllegalArgumentException("paramName must not be blank");
            }
            items.put(paramName, property);
            return this;
        }

        /// 创建不可变白名单。
        ///
        /// @return 排序字段白名单
        public SortFields build() {
            return new SortFields(items);
        }

        private static String toSnakeCase(String property) {
            Objects.requireNonNull(property, "property");
            StringBuilder name = new StringBuilder();
            for (int i = 0; i < property.length(); i++) {
                char c = property.charAt(i);
                if (Character.isUpperCase(c)) {
                    if (i > 0) {
                        name.append('_');
                    }
                    name.append(Character.toLowerCase(c));
                } else {
                    name.append(c);
                }
            }
            return name.toString();
        }
    }
}
