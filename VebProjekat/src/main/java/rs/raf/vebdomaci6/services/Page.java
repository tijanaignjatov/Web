package rs.raf.vebdomaci6.services;

import java.util.List;

public class Page<T> {
    private final List<T> items;
    private final int page;
    private final int limit;

    public Page(List<T> items, int page, int limit) {
        this.items = items;
        this.page = page;
        this.limit = limit;
    }

    public List<T> getItems() { return items; }
    public int getPage() { return page; }
    public int getLimit() { return limit; }
}
