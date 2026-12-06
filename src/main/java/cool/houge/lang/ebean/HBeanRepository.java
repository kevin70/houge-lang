package cool.houge.lang.ebean;

import cool.houge.lang.page.Page;
import cool.houge.lang.page.SortFields;
import io.ebean.BeanRepository;
import io.ebean.Database;
import io.ebean.PagedList;
import io.ebean.Query;
import io.ebean.typequery.IQueryBean;
import java.util.Objects;

/// 支持分页和排序白名单的 Ebean 仓储基类。
///
/// 子类提供实体类型和 `Database`，并按需使用 `findPage` 处理
/// 普通查询或 Ebean QueryBean。排序仅在传入白名单的重载中应用；
/// 子类可使用 `sortFields` 根据 Ebean 查询属性建立白名单；
/// 需要显式指定外部参数名时可使用 `SortFields.Builder`。
/// `Page.includeTotal()` 不控制此类的查询行为，是否获取总数由 Ebean 的
/// `PagedList` 决定。使用此类型时应用需要引入 Ebean API 和 QueryBean。
///
/// @param <I> 实体 ID 类型
/// @param <T> 实体类型
public class HBeanRepository<I, T> extends BeanRepository<I, T> {

    /// 创建实体仓储。
    ///
    /// @param type 实体类型
    /// @param database Ebean 数据库
    protected HBeanRepository(Class<T> type, Database database) {
        super(type, database);
    }

    /// 从 Ebean 查询属性创建排序字段白名单。
    ///
    /// 属性的 `toString()` 结果用作内部属性名，外部参数名按
    /// `SortFields.Builder.item(String)` 的规则转换为蛇形命名。
    /// 空参数列表创建不允许任何排序字段的白名单。
    ///
    /// @param properties 可排序的 Ebean 查询属性
    /// @return 不可变的排序字段白名单
    /// @throws NullPointerException 参数数组或其中的属性为 `null`
    protected static SortFields sortFields(Query.Property<?>... properties) {
        Objects.requireNonNull(properties, "properties");
        SortFields.Builder builder = SortFields.builder();
        for (Query.Property<?> property : properties) {
            builder.item(Objects.requireNonNull(property, "property").toString());
        }
        return builder.build();
    }

    /// 对普通 Ebean 查询设置分页参数并获取分页结果。
    ///
    /// 此重载不根据 `Page.sort()` 设置排序；调用方应先配置查询排序。
    ///
    /// @param query 已配置的 Ebean 查询
    /// @param page 分页请求
    /// @return Ebean 分页结果
    /// @throws IllegalArgumentException 分页偏移量超出 Ebean 的 `int` 范围
    protected PagedList<T> findPage(Query<T> query, Page page) {
        Objects.requireNonNull(query, "query");
        return query.setFirstRow(firstRow(page)).setMaxRows(page.pageSize()).findPagedList();
    }

    /// 对 Ebean QueryBean 设置分页参数并获取分页结果。
    ///
    /// 此重载保留查询已有的排序，不自动读取 `Page.sort()`。
    ///
    /// @param query 已配置的 QueryBean
    /// @param page 分页请求
    /// @return Ebean 分页结果
    /// @throws IllegalArgumentException 分页偏移量超出 Ebean 的 `int` 范围
    protected PagedList<T> findPage(IQueryBean<T, ?> query, Page page) {
        Objects.requireNonNull(query, "query");
        return query.setFirstRow(firstRow(page)).setMaxRows(page.pageSize()).findPagedList();
    }

    /// 按排序字段白名单应用客户端排序并获取分页结果。
    ///
    /// 未列入白名单的字段会被忽略；没有排序项时保留查询已有的排序。
    ///
    /// @param query 已配置的 QueryBean
    /// @param page 分页请求及排序项
    /// @param sortFields 外部字段名到 Ebean 属性名的白名单
    /// @return Ebean 分页结果
    /// @throws IllegalArgumentException 分页偏移量超出 Ebean 的 `int` 范围
    protected PagedList<T> findPage(IQueryBean<T, ?> query, Page page, SortFields sortFields) {
        return findPage(query, page, sortFields, null);
    }

    /// 按白名单应用客户端排序，未指定排序时可运行默认排序操作。
    ///
    /// 只有 `Page.sort()` 为空时才运行 `defaultSort`。已传入排序项但全部
    /// 被白名单过滤时不会运行默认排序。白名单外的属性不会进入 `orderBy`。
    ///
    /// @param query 已配置的 QueryBean
    /// @param page 分页请求及排序项
    /// @param sortFields 外部字段名到 Ebean 属性名的白名单
    /// @param defaultSort 无排序项时运行的默认排序操作，可为 `null`
    /// @return Ebean 分页结果
    /// @throws IllegalArgumentException 分页偏移量超出 Ebean 的 `int` 范围
    protected PagedList<T> findPage(IQueryBean<T, ?> query, Page page, SortFields sortFields, Runnable defaultSort) {
        Objects.requireNonNull(query, "query");
        Objects.requireNonNull(page, "page");
        Objects.requireNonNull(sortFields, "sortFields");
        if (page.sort().isUnsorted()) {
            if (defaultSort != null) {
                defaultSort.run();
            }
        } else {
            for (var order : page.sortOrders()) {
                String property = sortFields.propertyFor(order.property());
                if (property == null) {
                    continue;
                }
                var orderBy = query.query().orderBy();
                if (order.isDesc()) {
                    orderBy.desc(property);
                } else {
                    orderBy.asc(property);
                }
            }
        }
        return findPage(query, page);
    }

    private static int firstRow(Page page) {
        long offset = Objects.requireNonNull(page, "page").offset();
        if (offset > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("page offset exceeds Ebean's int range: " + offset);
        }
        return (int) offset;
    }
}
