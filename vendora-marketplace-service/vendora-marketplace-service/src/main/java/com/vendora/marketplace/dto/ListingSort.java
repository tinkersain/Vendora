package com.vendora.marketplace.dto;

import org.springframework.data.domain.Sort;

/**
 * The orders a buyer can choose while browsing. Equal prices show the newest listing first.
 */
public enum ListingSort {

    NEWEST(Sort.by("id").descending()),
    PRICE_LOW(Sort.by("price").ascending().and(Sort.by("id").descending())),
    PRICE_HIGH(Sort.by("price").descending().and(Sort.by("id").descending()));

    private final Sort sort;

    ListingSort(Sort sort) {
        this.sort = sort;
    }

    public Sort toSort() {
        return sort;
    }
}
