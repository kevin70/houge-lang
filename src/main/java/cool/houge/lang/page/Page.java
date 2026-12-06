package cool.houge.lang.page;

import java.util.Objects;
import java.util.List;

/// 从 1 开始计数的分页请求。
///
/// 页码和每页条数必须为正数。未指定排序条件时使用 `Sort.unsorted()`，
/// 未指定 `includeTotal` 时默认查询总记录数。`offset()` 计算从零开始的偏移量，
/// 适合传统的 limit/offset 查询；游标分页可使用 `PageToken`。
///
/// ```java
/// var page = Page.of(2, 50, false, Sort.of(java.util.List.of("-createdAt")));
/// long offset = page.offset(); // 50
/// ```
///
/// @param page 页码，必须为正数
/// @param pageSize 每页条数，必须为正数
/// @param includeTotal 是否查询总记录数
/// @param sort 排序条件；为 `null` 时使用空排序
public record Page(int page, int pageSize, boolean includeTotal, Sort sort) {
    /// 默认页码。
    public static final int DEFAULT_PAGE = 1;
    /// 默认每页条数。
    public static final int DEFAULT_PAGE_SIZE = 20;

    /// 校验分页参数，并将 `null` 排序替换为空排序对象。
    ///
    /// @throws IllegalArgumentException 页码或每页条数不是正数
    public Page {
        if (page < 1 || pageSize < 1) {
            throw new IllegalArgumentException("page and pageSize must be positive");
        }
        sort = Objects.requireNonNullElse(sort, Sort.unsorted());
    }

    /// 用默认值补齐未指定的分页参数。
    ///
    /// @param page 页码，`null` 时为 1
    /// @param pageSize 每页条数，`null` 时为 20
    /// @param includeTotal 是否查询总数，`null` 时为 `true`
    /// @param sort 排序条件，`null` 时使用空排序
    /// @return 分页请求
    public static Page of(Integer page, Integer pageSize, Boolean includeTotal, Sort sort) {
        return new Page(Objects.requireNonNullElse(page, DEFAULT_PAGE),
                Objects.requireNonNullElse(pageSize, DEFAULT_PAGE_SIZE),
                Objects.requireNonNullElse(includeTotal, true), sort);
    }

    /// 创建分页请求构建器。
    ///
    /// @return 构建器
    public static Builder builder() {
        return new Builder();
    }

    /// 计算从零开始的记录偏移量。
    ///
    /// 使用 `long` 乘法，避免在页码与每页条数相乘时发生 `int` 溢出。
    ///
    /// @return 记录偏移量
    public long offset() {
        return (long) (page - 1) * pageSize;
    }

    /// 获取排序项。
    ///
    /// 顺序与传入的 `Sort` 一致；未设置排序时返回空列表。
    ///
    /// @return 不可变的排序项列表
    public List<Sort.Order> sortOrders() {
        return sort.orders();
    }

    /// 分页请求构建器，未设置的参数使用默认值。
    public static final class Builder {
        private int page = DEFAULT_PAGE;
        private int pageSize = DEFAULT_PAGE_SIZE;
        private boolean includeTotal = true;
        private Sort sort = Sort.unsorted();

        private Builder() {}

        /// 设置页码。
        ///
        /// @param value 从 1 开始的页码
        /// @return 当前构建器
        public Builder page(int value) {
            page = value;
            return this;
        }

        /// 设置每页条数。
        ///
        /// @param value 每页条数
        /// @return 当前构建器
        public Builder pageSize(int value) {
            pageSize = value;
            return this;
        }

        /// 设置是否查询总记录数。
        ///
        /// @param value 是否查询总数
        /// @return 当前构建器
        public Builder includeTotal(boolean value) {
            includeTotal = value;
            return this;
        }

        /// 设置排序条件。
        ///
        /// @param value 排序条件，`null` 时使用空排序
        /// @return 当前构建器
        public Builder sort(Sort value) {
            sort = value;
            return this;
        }

        /// 创建分页请求并校验页码和每页条数。
        ///
        /// @return 分页请求
        /// @throws IllegalArgumentException 页码或每页条数不是正数
        public Page build() {
            return new Page(page, pageSize, includeTotal, sort);
        }
    }
}
