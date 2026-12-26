package shop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ShopTest {
    private ShoppingCart cart;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart(List.of(
                new Product("prod_1", "Смартфон", 30000.0, 5),
                new Product("prod_2", "Наушники", 2500.0, 10)
        ));
    }

    @Test
    void testProductCreationAndValidation() {
        Product p = new Product("prod_102", "Ноутбук", 50000.0, 3);
        assertEquals("prod_102", p.getId());
        assertEquals("Ноутбук", p.getName());
        assertEquals(50000.0, p.getPrice());
        assertEquals(3, p.getStock());

        assertThrows(IllegalArgumentException.class, () -> new Product("p1", "Err", -10, 5));
        assertThrows(IllegalArgumentException.class, () -> new Product("p2", "Err", 10, -1));
    }

    @Test
    void testAddItem() {
        cart.addItem("prod_1", 2);
        cart.addItem("prod_1", 1);
        assertEquals(Map.of("prod_1", 3), cart.getItems());

        assertThrows(IllegalArgumentException.class, () -> cart.addItem("prod_1", 0));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem("prod_1", -2));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem("unknown", 1));
        assertThrows(IllegalArgumentException.class, () -> cart.addItem("prod_1", 6));
    }

    @Test
    void testRemoveItem() {
        cart.addItem("prod_2", 5);
        cart.removeItem("prod_2", 2);
        assertEquals(Map.of("prod_2", 3), cart.getItems());

        cart.removeItem("prod_2", 10);
        assertTrue(cart.getItems().isEmpty());

        cart.addItem("prod_1", 2);
        cart.removeItem("prod_1");
        assertTrue(cart.getItems().isEmpty());

        assertThrows(IllegalArgumentException.class, () -> cart.removeItem("prod_1"));
        cart.addItem("prod_1", 2);
        assertThrows(IllegalArgumentException.class, () -> cart.removeItem("prod_1", 0));
    }

    @Test
    void testGetTotalAndPromoCodes() {
        assertEquals(0.0, cart.getTotal());

        cart.addItem("prod_1", 1);
        cart.addItem("prod_2", 2);
        assertEquals(35000.0, cart.getTotal());

        assertEquals(31500.0, cart.getTotal("WELCOME10"));
        assertEquals(17500.0, cart.getTotal("HALF50"));
        assertThrows(IllegalArgumentException.class, () -> cart.getTotal("FAKE"));
    }

}
