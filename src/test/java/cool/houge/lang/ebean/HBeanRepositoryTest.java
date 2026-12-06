package cool.houge.lang.ebean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import cool.houge.lang.page.Page;
import cool.houge.lang.page.Sort;
import cool.houge.lang.page.SortFields;
import io.ebean.Database;
import io.ebean.OrderBy;
import io.ebean.PagedList;
import io.ebean.Query;
import io.ebean.typequery.IQueryBean;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class HBeanRepositoryTest {
    private final HBeanRepository<Long, Object> repository =
            new HBeanRepository<>(Object.class, mock(Database.class));

    @Test
    void createsAllowlistFromEbeanProperties() {
        Query.Property<?> createdAt = mock(Query.Property.class);
        when(createdAt.toString()).thenReturn("createdAt");

        SortFields fields = HBeanRepository.sortFields(createdAt);
        assertEquals("createdAt", fields.propertyFor("created_at"));
        assertNull(fields.propertyFor("other"));
        assertThrows(NullPointerException.class,
                () -> HBeanRepository.sortFields((Query.Property<?>) null));

        SortFields aliased = SortFields.builder().item(createdAt.toString(), "created").build();
        assertEquals("createdAt", aliased.propertyFor("created"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void paginatesPlainQueryWithoutChangingItsOrdering() {
        Query<Object> query = mock(Query.class, RETURNS_SELF);
        PagedList<Object> result = mock(PagedList.class);
        when(query.findPagedList()).thenReturn(result);

        assertSame(result, repository.findPage(query, Page.of(2, 25, false, Sort.unsorted())));
        verify(query).setFirstRow(25);
        verify(query).setMaxRows(25);
        verify(query, never()).orderBy();
    }

    @Test
    @SuppressWarnings("unchecked")
    void queryBeanAppliesOnlyAllowedSortNames() {
        IQueryBean<Object, ?> bean = mock(IQueryBean.class, RETURNS_SELF);
        Query<Object> query = mock(Query.class);
        OrderBy<Object> orderBy = mock(OrderBy.class);
        when(bean.query()).thenReturn(query);
        when(query.orderBy()).thenReturn(orderBy);

        Page page = Page.of(3, 10, true, Sort.of(List.of("-created_at", "password", "name")));
        SortFields fields = SortFields.builder().item("createdAt").item("name").build();
        repository.findPage(bean, page, fields);

        verify(orderBy).desc("createdAt");
        verify(orderBy).asc("name");
        verify(orderBy, never()).asc("password");
        verify(bean).setFirstRow(20);
        verify(bean).setMaxRows(10);
    }

    @Test
    @SuppressWarnings("unchecked")
    void runsDefaultSortOnlyWhenNoSortWasRequested() {
        IQueryBean<Object, ?> bean = mock(IQueryBean.class, RETURNS_SELF);
        AtomicBoolean invoked = new AtomicBoolean();
        SortFields fields = SortFields.builder().item("createdAt").build();

        repository.findPage(bean, Page.of(1, 20, true, Sort.unsorted()), fields, () -> invoked.set(true));
        assertTrue(invoked.get());

        invoked.set(false);
        repository.findPage(bean, Page.of(1, 20, true, Sort.of(List.of("unlisted"))),
                fields, () -> invoked.set(true));
        assertFalse(invoked.get());
        verify(bean, never()).query();
    }

    @Test
    @SuppressWarnings("unchecked")
    void rejectsOffsetOutsideEbeansIntRange() {
        Query<Object> query = mock(Query.class);
        Page page = Page.of(Integer.MAX_VALUE, Integer.MAX_VALUE, true, Sort.unsorted());

        assertThrows(IllegalArgumentException.class, () -> repository.findPage(query, page));
        verify(query, never()).setFirstRow(anyInt());
    }
}
