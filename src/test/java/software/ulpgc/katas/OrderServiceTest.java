package software.ulpgc.katas;

import org.junit.jupiter.api.Test;
import software.ulpgc.katas.application.domain.Order;
import software.ulpgc.katas.application.usecases.OrderService;
import software.ulpgc.katas.infrastructure.adapters.MemoryOrderStore;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderServiceTest {
    private final OrderService service = new OrderService(new MemoryOrderStore());

    @Test
    void addedOrderCanBeFound() {
        Order order = service.add("Leche", 12);
        assertEquals(new Order(1, "Leche", 12), order);
        assertEquals(order, service.find(1));
    }

    @Test
    void missingOrder() {
        assertThrows(NoSuchElementException.class, () -> service.find(99));
    }

    @Test
    void invalidOrdersAreNotSaved() {
        assertThrows(IllegalArgumentException.class, () -> service.add("Leche", 0));
        assertThrows(IllegalArgumentException.class, () -> service.add(" ", 3));
        assertThrows(IllegalArgumentException.class, () -> service.add(null, 3));
        assertEquals(List.of(), service.all());
    }
}