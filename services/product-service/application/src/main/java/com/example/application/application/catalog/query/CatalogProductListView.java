package com.example.application.application.catalog.query;

import java.util.List;

public record CatalogProductListView(
    List<CatalogProductView> data,
    CatalogPaginationView pagination
) {
}
