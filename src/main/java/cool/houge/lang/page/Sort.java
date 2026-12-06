package cool.houge.lang.page;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/// 不依赖 HTTP 或数据库 API 的不可变排序条件。
///
/// 参数按出现顺序排列；同名属性忽略大小写去重，仅保留第一个排序项。
/// 属性会移除首尾空白，方向由 `Direction` 表示。本类型不验证字段是否允许排序，
/// 将外部参数映射为内部字段时可配合 `SortFields` 白名单使用。
///
/// ```java
/// var sort = Sort.of(java.util.List.of("-createdAt", "name", "NAME"));
/// // 结果包含 createdAt 降序和 name 升序两个排序项
/// ```
///
/// @param orders 排序项；同名属性忽略大小写并保留第一项
public record Sort(List<Order> orders) {
    private static final Sort UNSORTED = new Sort(List.of());

    /// 校验排序项，去除重复属性并创建不可变列表。
    ///
    /// @throws NullPointerException 列表或排序项为 `null`
    public Sort {
        Objects.requireNonNull(orders, "orders");
        List<Order> unique = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Order order : orders) {
            Objects.requireNonNull(order, "order");
            if (seen.add(order.property().toUpperCase(Locale.ROOT))) {
                unique.add(order);
            }
        }
        orders = List.copyOf(unique);
    }

    /// 获取空排序条件。
    ///
    /// @return 空排序
    public static Sort unsorted() {
        return UNSORTED;
    }

    /// 解析排序参数：`name` 表示升序，`-createdAt` 表示降序。
    ///
    /// 空列表、`null` 列表和全为空白的条目均得到空排序；空条目会跳过。
    /// 属性名移除首尾空白，只有 `-` 而没有属性名的条目会跳过；
    /// 同一属性重复出现时保留第一项，大小写不影响去重。
    ///
    /// @param values 排序参数列表，可为 `null`
    /// @return 排序条件
    public static Sort of(List<String> values) {
        if (values == null || values.isEmpty()) {
            return unsorted();
        }
        List<Order> parsed = new ArrayList<>();
        for (String raw : values) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String value = raw.strip();
            boolean descending = value.startsWith("-");
            String property = descending ? value.substring(1) : value;
            if (!property.isBlank()) {
                parsed.add(new Order(property, descending ? Direction.DESC : Direction.ASC));
            }
        }
        return new Sort(parsed);
    }

    /// 创建排序构建器。
    ///
    /// @return 构建器
    public static Builder builder() {
        return new Builder();
    }

    /// 判断是否未指定排序项。
    ///
    /// @return 没有排序项时为 `true`
    public boolean isUnsorted() {
        return orders.isEmpty();
    }

    /// 排序方向。
    public enum Direction {
        /// 升序。
        ASC,
        /// 降序。
        DESC
    }

    /// 单个排序项。
    ///
    /// @param property 排序属性，首尾空白会被移除
    /// @param direction 排序方向
    public record Order(String property, Direction direction) {
        /// 校验并规范化排序属性。
        ///
        /// @throws NullPointerException 属性或方向为 `null`
        /// @throws IllegalArgumentException 属性为空白
        public Order {
            property = Objects.requireNonNull(property, "property").strip();
            if (property.isEmpty()) {
                throw new IllegalArgumentException("property must not be blank");
            }
            Objects.requireNonNull(direction, "direction");
        }

        /// 判断是否升序。
        ///
        /// @return 升序时为 `true`
        public boolean isAsc() {
            return direction == Direction.ASC;
        }

        /// 判断是否降序。
        ///
        /// @return 降序时为 `true`
        public boolean isDesc() {
            return direction == Direction.DESC;
        }

        /// 忽略大小写比较排序属性。
        ///
        /// @param value 待比较的属性名
        /// @return 属性名相同时为 `true`
        public boolean equalsIgnoreCase(String value) {
            return property.equalsIgnoreCase(value);
        }
    }

    /// 排序条件构建器。
    public static final class Builder {
        private final List<Order> orders = new ArrayList<>();

        private Builder() {}

    /// 添加升序排序项。
    ///
    /// 属性名不能为 `null` 或空白；若重复添加同名属性，构建时仅保留第一项。
        ///
        /// @param property 排序属性
        /// @return 当前构建器
        public Builder asc(String property) {
            orders.add(new Order(property, Direction.ASC));
            return this;
        }

    /// 添加降序排序项。
    ///
    /// 属性名不能为 `null` 或空白；若重复添加同名属性，构建时仅保留第一项。
        ///
        /// @param property 排序属性
        /// @return 当前构建器
        public Builder desc(String property) {
            orders.add(new Order(property, Direction.DESC));
            return this;
        }

        /// 创建排序条件，重复属性仅保留第一项。
        ///
        /// @return 不可变排序条件
        public Sort build() {
            return new Sort(orders);
        }
    }
}
