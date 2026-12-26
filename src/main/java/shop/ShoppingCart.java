package shop;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {
    private static final Map<String, Integer> PROMO_CODES = Map.of(
            "WELCOME10", 10,
            "SALE25", 25,
            "HALF50", 50
    );

    private final Map<String, Product> catalog = new HashMap<>();
    private final Map<String, Integer> items = new HashMap<>();

    public ShoppingCart(List<Product> products) {
        for (Product product : products) {
            catalog.put(product.getId(), product);
        }
    }

    public Map<String, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public void addItem(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля");
        }
        if (!catalog.containsKey(productId)) {
            throw new IllegalArgumentException("Товар не найден");
        }
        int newQuantity = items.getOrDefault(productId, 0) + quantity;
        if (newQuantity > catalog.get(productId).getStock()) {
            throw new IllegalArgumentException("Недостаточно товара на складе");
        }
        items.put(productId, newQuantity);
    }

    public void removeItem(String productId, Integer quantity) {
        if (!items.containsKey(productId)) {
            throw new IllegalArgumentException("Товара нет в корзине");
        }
        if (quantity != null && quantity <= 0) {
            throw new IllegalArgumentException("Количество для удаления должно быть больше нуля");
        }
        if (quantity == null || quantity >= items.get(productId)) {
            items.remove(productId);
        } else {
            items.put(productId, items.get(productId) - quantity);
        }
    }

    public void removeItem(String productId) {
        removeItem(productId, null);
    }

    public double getTotal(String promoCode) {
        double total = 0.0;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            total += catalog.get(entry.getKey()).getPrice() * entry.getValue();
        }
        if (promoCode != null) {
            if (!PROMO_CODES.containsKey(promoCode)){
                throw new IllegalArgumentException("Недействиетльный промокод");
            }
            int discount = PROMO_CODES.get(promoCode);
            total = total * (100 - discount) / 100.0;
        }
        return Math.round(total * 100.0) / 100.0;
    }

    public double getTotal() {
        return getTotal(null);
    }
}
