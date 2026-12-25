package com.shopflow.checkout;

/** What the product page shows about stock. {@code lowStockHint} is null when stock is not low. */
public record ProductView(String sku, int available, String lowStockHint) {
}
