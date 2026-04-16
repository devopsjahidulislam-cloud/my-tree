package com.mytree.common.api;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Pagination Response Wrapper
 * 
 * Wraps paginated data with pagination metadata:
 * - content: List of items
 * - page: Current page number (0-indexed)
 * - size: Page size
 * - totalElements: Total number of elements
 * - totalPages: Total number of pages
 * - first/last: First/last page indicators
 * 
 * @param <T> Type of the content items
 * @author MyTree Team
 */
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    // Default constructor
    public PageResponse() {}

    // Constructor from Spring Page
    public PageResponse(Page<T> springPage) {
        this.content = springPage.getContent();
        this.page = springPage.getNumber();
        this.size = springPage.getSize();
        this.totalElements = springPage.getTotalElements();
        this.totalPages = springPage.getTotalPages();
        this.first = springPage.isFirst();
        this.last = springPage.isLast();
    }

    // Constructor with all fields
    public PageResponse(List<T> content, int page, int size, long totalElements) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = (int) Math.ceil((double) totalElements / size);
        this.first = page == 0;
        this.last = page >= totalPages - 1;
    }

    /**
     * Factory method - create from Spring Page
     */
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page);
    }

    /**
     * Factory method - create with content and metadata
     */
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        return new PageResponse<>(content, page, size, totalElements);
    }

    // Getters and Setters
    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }
}
