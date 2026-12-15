package ofju.usuarios.dto;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(List<T> data, Pagination pagination) {

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public record Pagination(int page, int pageSize, long totalItems, int totalPages) {
    }

    public static <E, T> PageResponse<T> of(PanacheQuery<E> query, Integer page, Integer pageSize, Function<E, T> mapper) {
        int p = page == null || page < 1 ? 1 : page;
        int size = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);
        query.page(Page.of(p - 1, size));
        List<T> data = query.list().stream().map(mapper).toList();
        long total = query.count();
        int totalPages = (int) Math.ceil(total / (double) size);
        return new PageResponse<>(data, new Pagination(p, size, total, totalPages));
    }
}
