package com.shopflow.checkout;

import org.springframework.stereotype.Service;

@Service
public class ProductService {

    /** At or below this many free items, the product page says "Only N left". */
    static final int LOW_STOCK = 5;

    private final StockService stock;

    public ProductService(StockService stock) {
        this.stock = stock;
    }

    public ProductView view(String sku) {
        int available = Math.max(0, stock.available(sku));
        String hint = available > 0 && available <= LOW_STOCK ? "Only " + available + " left" : null;
        return new ProductView(sku, available, hint);
    }
}
